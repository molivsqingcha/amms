package com.amms.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.amms.common.result.R;
import com.amms.module.system.service.SysResourceService;
import com.amms.module.system.service.SysRoleResourceService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色资源关联控制器
 */
@RestController
@RequestMapping("/api/system/roles")
@RequiredArgsConstructor
public class SysRoleResourceController {

    private final SysRoleResourceService sysRoleResourceService;
    private final SysResourceService sysResourceService;

    /**
     * 获取角色拥有的资源ID列表
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/{roleId}/resources")
    public R<List<Long>> getRoleResources(@PathVariable Long roleId) {
        List<Long> result = sysRoleResourceService.getResourceIdsByRoleId(roleId);
        return R.ok(result);
    }

    /**
     * 为角色分配资源
     */
    @SaCheckRole("ADMIN")
    @PostMapping("/{roleId}/resources")
    public R<Void> assignResourcesToRole(@PathVariable Long roleId, @RequestBody AssignResourcesRequest request) {
        sysRoleResourceService.assignResourcesToRole(roleId, request.getResourceIds());
        return R.ok();
    }

    /**
     * 取消角色资源分配
     */
    @SaCheckRole("ADMIN")
    @DeleteMapping("/{roleId}/resources")
    public R<Void> removeResourcesFromRole(@PathVariable Long roleId, @RequestBody RemoveResourcesRequest request) {
        sysRoleResourceService.removeResourcesFromRole(roleId, request.getResourceIds());
        return R.ok();
    }

    /**
     * 清空角色的所有资源
     */
    @SaCheckRole("ADMIN")
    @DeleteMapping("/{roleId}/resources/all")
    public R<Void> clearRoleResources(@PathVariable Long roleId) {
        sysRoleResourceService.clearResourcesByRoleId(roleId);
        return R.ok();
    }

    /**
     * 获取用户的所有资源权限
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/users/{userId}/resources")
    public R<List<Long>> getUserResources(@PathVariable Long userId) {
        // 通过用户ID查询资源列表
        List<com.amms.module.system.entity.SysResource> resources = sysResourceService.getResourcesByUserId(userId);
        List<Long> resourceIds = resources.stream()
                .map(com.amms.module.system.entity.SysResource::getId)
                .toList();
        return R.ok(resourceIds);
    }

    /**
     * 分配资源请求体
     */
    @Data
    static class AssignResourcesRequest {
        private List<Long> resourceIds;
    }

    /**
     * 移除资源请求体
     */
    @Data
    static class RemoveResourcesRequest {
        private List<Long> resourceIds;
    }
}