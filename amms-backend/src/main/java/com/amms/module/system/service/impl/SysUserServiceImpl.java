package com.amms.module.system.service.impl;

import com.amms.common.exception.BizException;
import com.amms.utils.MinioUtil;
import com.amms.module.system.dto.RegisterRequest;
import com.amms.module.system.dto.UpdateUserRequest;
import com.amms.module.system.dto.UserVO;
import com.amms.module.system.entity.SysRole;
import com.amms.module.system.entity.SysUser;
import com.amms.module.system.entity.SysUserRole;
import com.amms.module.system.mapper.SysRoleMapper;
import com.amms.module.system.mapper.SysUserMapper;
import com.amms.module.system.mapper.SysUserRoleMapper;
import com.amms.module.system.service.SysRoleService;
import com.amms.module.system.service.SysUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final MinioUtil minioUtil;
    private final SysRoleService sysRoleService;

    @Override
    public IPage<UserVO> getUserList(Integer page, Integer size, String username) {
        Page<UserVO> pageObj = new Page<>(page, size);
        return sysUserMapper.selectPageWithRole(pageObj, username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(RegisterRequest request) {
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername())
        );
        if (count > 0) {
            throw new BizException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setPhone(request.getPhone());
        user.setAvatar(request.getAvatar());
        user.setStatus(1);
        user.setDeleted(0);
        sysUserMapper.insert(user);

        String roleCode = StringUtils.hasText(request.getRoleCode()) ? request.getRoleCode() : "OPERATOR";
        assignRole(user.getId(), roleCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, UpdateUserRequest request) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        SysUser update = new SysUser();
        update.setId(id);
        update.setRealName(request.getRealName());
        update.setPhone(request.getPhone());
        sysUserMapper.updateById(update);

        // 重新分配角色
        sysUserRoleMapper.delete(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id)
        );
        assignRole(id, request.getRoleCode());
    }

    @Override
    public void updateUserStatus(Long id, Integer status) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setStatus(status);
        sysUserMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setDeleted(1);
        sysUserMapper.updateById(update);
        // 清理角色关联
        sysUserRoleMapper.delete(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, id)
        );
    }

    @Override
    public SysUser getUserInfo(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user;
    }

    @Override
    public List<SysRole> getRoleList() {
        return sysRoleService.getAllRoles();
    }

    @Override
    public List<SysUser> getOperators() {
        return sysUserMapper.selectOperators();
    }

    @Override
    public String uploadAvatarImage(MultipartFile file) {
        if (file.isEmpty()) throw new BizException("上传文件不能为空");
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) throw new BizException("只支持上传图片文件");
        return minioUtil.uploadFile(file, "avatars");
    }

    @Override
    public String updateAvatar(Long userId, MultipartFile file) {
        if (file.isEmpty()) {
            throw new BizException("上传文件不能为空");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BizException("只支持上传图片文件");
        }
        String avatarUrl = minioUtil.uploadFile(file, "avatars");
        SysUser update = new SysUser();
        update.setId(userId);
        update.setAvatar(avatarUrl);
        sysUserMapper.updateById(update);
        return avatarUrl;
    }

    private void assignRole(Long userId, String roleCode) {
        SysRole role = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, roleCode)
        );
        if (role == null) {
            throw new BizException("角色不存在: " + roleCode);
        }
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(role.getId());
        sysUserRoleMapper.insert(userRole);
    }
}
