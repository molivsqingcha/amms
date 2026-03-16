package com.amms.module.system.service;

import com.amms.module.system.entity.SysResource;

import java.util.List;

/**
 * 资源服务接口
 */
public interface SysResourceService {

    /**
     * 查询资源树
     */
    List<SysResource> getResourceTree();

    /**
     * 查询子资源列表
     */
    List<SysResource> getChildrenByParentId(Long parentId);

    /**
     * 根据ID查询资源
     */
    SysResource getResourceById(Long id);

    /**
     * 创建资源
     */
    void createResource(SysResource resource);

    /**
     * 更新资源
     */
    void updateResource(SysResource resource);

    /**
     * 删除资源
     */
    void deleteResource(Long id);

    /**
     * 根据用户ID查询用户拥有的资源列表
     */
    List<SysResource> getResourcesByUserId(Long userId);

    /**
     * 根据角色ID查询角色拥有的资源列表
     */
    List<SysResource> getResourcesByRoleId(Long roleId);

    /**
     * 根据资源编码查询资源
     */
    SysResource getResourceByCode(String code);

    /**
     * 获取当前用户的菜单资源树（仅含 MENU 类型，按角色授权过滤）
     */
    List<SysResource> getMyMenuTree(Long userId);
}