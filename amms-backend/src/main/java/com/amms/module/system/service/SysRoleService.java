package com.amms.module.system.service;

import com.amms.module.system.entity.SysRole;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 角色服务接口
 */
public interface SysRoleService {

    /**
     * 分页查询角色列表
     */
    IPage<SysRole> getRolePage(Integer page, Integer size, String roleName, Integer status, Integer isSystem);

    /**
     * 查询所有角色（用于下拉选择）
     */
    List<SysRole> getAllRoles();

    /**
     * 查询非系统角色（可编辑的角色）
     */
    List<SysRole> getNonSystemRoles();

    /**
     * 根据ID查询角色
     */
    SysRole getRoleById(Long id);

    /**
     * 创建角色
     */
    void createRole(SysRole role);

    /**
     * 更新角色
     */
    void updateRole(SysRole role);

    /**
     * 更新角色状态
     */
    void updateRoleStatus(Long id, Integer status);

    /**
     * 删除角色
     */
    void deleteRole(Long id);

    /**
     * 检查是否为系统角色
     */
    boolean isSystemRole(Long id);

    /**
     * 根据用户ID查询用户拥有的角色列表
     */
    List<SysRole> getRolesByUserId(Long userId);
}