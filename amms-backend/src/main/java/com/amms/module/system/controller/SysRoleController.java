package com.amms.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.amms.common.result.R;
import com.amms.module.system.entity.SysRole;
import com.amms.module.system.service.SysRoleService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/system/roles")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService sysRoleService;

    /**
     * 分页查询角色列表
     */
    @SaCheckRole("ADMIN")
    @GetMapping
    public R<IPage<SysRole>> getRolePage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer isSystem) {
        IPage<SysRole> result = sysRoleService.getRolePage(page, size, roleName, status, isSystem);
        return R.ok(result);
    }

    /**
     * 查询所有角色（用于下拉选择）
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/all")
    public R<List<SysRole>> getAllRoles() {
        List<SysRole> result = sysRoleService.getAllRoles();
        return R.ok(result);
    }

    /**
     * 查询非系统角色（可编辑的角色）
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/non-system")
    public R<List<SysRole>> getNonSystemRoles() {
        List<SysRole> result = sysRoleService.getNonSystemRoles();
        return R.ok(result);
    }

    /**
     * 根据ID查询角色详情
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/{id}")
    public R<SysRole> getRoleById(@PathVariable Long id) {
        SysRole result = sysRoleService.getRoleById(id);
        return R.ok(result);
    }

    /**
     * 创建角色
     */
    @SaCheckRole("ADMIN")
    @PostMapping
    public R<Void> createRole(@RequestBody SysRole role) {
        sysRoleService.createRole(role);
        return R.ok();
    }

    /**
     * 更新角色
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}")
    public R<Void> updateRole(@PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        sysRoleService.updateRole(role);
        return R.ok();
    }

    /**
     * 更新角色状态
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/status")
    public R<Void> updateRoleStatus(@PathVariable Long id, @RequestBody UpdateStatusRequest request) {
        sysRoleService.updateRoleStatus(id, request.getStatus());
        return R.ok();
    }

    /**
     * 删除角色
     */
    @SaCheckRole("ADMIN")
    @DeleteMapping("/{id}")
    public R<Void> deleteRole(@PathVariable Long id) {
        sysRoleService.deleteRole(id);
        return R.ok();
    }

    /**
     * 更新状态请求体
     */
    @Data
    static class UpdateStatusRequest {
        private Integer status;
    }
}