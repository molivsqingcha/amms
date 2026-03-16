package com.amms.module.system.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.system.entity.SysRole;
import com.amms.module.system.mapper.SysRoleMapper;
import com.amms.module.system.service.SysRoleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleMapper sysRoleMapper;

    @Override
    public IPage<SysRole> getRolePage(Integer page, Integer size, String roleName, Integer status, Integer isSystem) {
        Page<SysRole> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getDeleted, 0);

        if (StringUtils.hasText(roleName)) {
            wrapper.like(SysRole::getRoleName, roleName);
        }
        if (status != null) {
            wrapper.eq(SysRole::getStatus, status);
        }
        if (isSystem != null) {
            wrapper.eq(SysRole::getIsSystem, isSystem);
        }

        wrapper.orderByDesc(SysRole::getCreateTime);
        return sysRoleMapper.selectPage(pageObj, wrapper);
    }

    @Override
    public List<SysRole> getAllRoles() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getDeleted, 0)
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getCreateTime);
        return sysRoleMapper.selectList(wrapper);
    }

    @Override
    public List<SysRole> getNonSystemRoles() {
        return sysRoleMapper.selectNonSystemRoles();
    }

    @Override
    public SysRole getRoleById(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null || role.getDeleted() == 1) {
            throw new BizException("角色不存在");
        }
        return role;
    }

    @Override
    public void createRole(SysRole role) {
        // 检查角色编码是否重复
        Long count = sysRoleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, role.getRoleCode())
                        .eq(SysRole::getDeleted, 0)
        );
        if (count > 0) {
            throw new BizException("角色编码已存在");
        }

        // 设置默认值
        role.setStatus(1);
        role.setIsSystem(0); // 自定义角色
        role.setDeleted(0);
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());

        sysRoleMapper.insert(role);
    }

    @Override
    public void updateRole(SysRole role) {
        SysRole existing = getRoleById(role.getId());
        if (existing.getIsSystem() == 1) {
            throw new BizException("系统内置角色不允许修改");
        }

        // 检查角色编码是否重复（排除自身）
        Long count = sysRoleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>()
                        .eq(SysRole::getRoleCode, role.getRoleCode())
                        .eq(SysRole::getDeleted, 0)
                        .ne(SysRole::getId, role.getId())
        );
        if (count > 0) {
            throw new BizException("角色编码已存在");
        }

        // 更新部分字段
        SysRole update = new SysRole();
        update.setId(role.getId());
        update.setRoleCode(role.getRoleCode());
        update.setRoleName(role.getRoleName());
        update.setRemark(role.getRemark());
        update.setUpdateTime(LocalDateTime.now());

        sysRoleMapper.updateById(update);
    }

    @Override
    public void updateRoleStatus(Long id, Integer status) {
        SysRole role = getRoleById(id);
        if (role.getIsSystem() == 1) {
            throw new BizException("系统内置角色不允许修改状态");
        }
        if (status != 0 && status != 1) {
            throw new BizException("状态值无效");
        }

        SysRole update = new SysRole();
        update.setId(id);
        update.setStatus(status);
        update.setUpdateTime(LocalDateTime.now());

        sysRoleMapper.updateById(update);
    }

    @Override
    public void deleteRole(Long id) {
        SysRole role = getRoleById(id);
        if (role.getIsSystem() == 1) {
            throw new BizException("系统内置角色不允许删除");
        }

        SysRole update = new SysRole();
        update.setId(id);
        update.setDeleted(1);
        update.setUpdateTime(LocalDateTime.now());

        sysRoleMapper.updateById(update);
    }

    @Override
    public boolean isSystemRole(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        return role != null && role.getIsSystem() == 1;
    }

    @Override
    public List<SysRole> getRolesByUserId(Long userId) {
        return sysRoleMapper.selectRolesByUserId(userId);
    }
}