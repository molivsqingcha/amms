package com.amms.module.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.amms.common.exception.BizException;
import com.amms.module.system.dto.LoginRequest;
import com.amms.module.system.dto.LoginResponse;
import com.amms.module.system.dto.RegisterRequest;
import com.amms.module.system.entity.SysRole;
import com.amms.module.system.entity.SysUser;
import com.amms.module.system.entity.SysUserRole;
import com.amms.module.system.mapper.SysRoleMapper;
import com.amms.module.system.mapper.SysUserMapper;
import com.amms.module.system.mapper.SysUserRoleMapper;
import com.amms.module.system.service.AuthService;
import com.amms.security.StpInterfaceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final StpInterfaceImpl stpInterfaceImpl;

    @Override
    public LoginResponse login(LoginRequest request) {
        // 1. 查询用户
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
                        .eq(SysUser::getDeleted, 0)
        );

        if (user == null) {
            throw new BizException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BizException("账户已被禁用，请联系管理员");
        }

        // 2. 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BizException("用户名或密码错误");
        }

        // 3. 获取用户角色（支持多角色）
        String roleCode = "OPERATOR";
        List<SysRole> roles = sysRoleMapper.selectRolesByUserId(user.getId());
        if (!roles.isEmpty()) {
            roleCode = roles.get(0).getRoleCode(); // 第一个角色作为主要角色（向后兼容）
        }

        // 4. Sa-Token 登录，userId 作为 loginId
        StpUtil.login(user.getId());
        StpUtil.getSession().set("roleCode", roleCode); // 兼容旧代码
        StpUtil.getSession().set("username", user.getUsername());

        // 5. 加载用户角色和权限到Session
        stpInterfaceImpl.loadUserPermission(user.getId());

        String token = StpUtil.getTokenValue();

        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRealName(), roleCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        // 1. 检查用户名是否已存在
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );
        if (count > 0) {
            throw new BizException("用户名已存在");
        }

        // 2. 创建用户
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setStatus(1);
        user.setDeleted(0);
        sysUserMapper.insert(user);

        // 3. 分配角色
        String roleCode = StringUtils.hasText(request.getRoleCode()) ? request.getRoleCode() : "OPERATOR";
        SysRole role = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, roleCode)
        );
        if (role == null) {
            throw new BizException("角色不存在: " + roleCode);
        }

        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(role.getId());
        sysUserRoleMapper.insert(userRole);
    }
}
