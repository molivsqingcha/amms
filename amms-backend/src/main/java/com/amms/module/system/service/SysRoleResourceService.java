package com.amms.module.system.service;

import java.util.List;

/**
 * 角色资源关联服务接口
 */
public interface SysRoleResourceService {

    /**
     * 为角色分配资源
     */
    void assignResourcesToRole(Long roleId, List<Long> resourceIds);

    /**
     * 取消角色资源分配
     */
    void removeResourcesFromRole(Long roleId, List<Long> resourceIds);

    /**
     * 获取角色拥有的资源ID列表
     */
    List<Long> getResourceIdsByRoleId(Long roleId);

    /**
     * 获取资源被哪些角色拥有
     */
    List<Long> getRoleIdsByResourceId(Long resourceId);

    /**
     * 清空角色的所有资源
     */
    void clearResourcesByRoleId(Long roleId);

    /**
     * 检查角色是否拥有某个资源
     */
    boolean hasResource(Long roleId, Long resourceId);
}