package com.amms.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.amms.common.result.R;
import com.amms.module.system.entity.SysResource;
import com.amms.module.system.service.SysResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资源管理控制器
 */
@RestController
@RequestMapping("/api/system/resources")
@RequiredArgsConstructor
public class SysResourceController {

    private final SysResourceService sysResourceService;

    /**
     * 获取当前登录用户的菜单树（任意已登录用户可调用）
     */
    @SaCheckLogin
    @GetMapping("/my")
    public R<List<SysResource>> getMyMenus() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<SysResource> result = sysResourceService.getMyMenuTree(userId);
        return R.ok(result);
    }

    /**
     * 查询资源树
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/tree")
    public R<List<SysResource>> getResourceTree() {
        List<SysResource> result = sysResourceService.getResourceTree();
        return R.ok(result);
    }

    /**
     * 根据父级ID查询子资源列表
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/children")
    public R<List<SysResource>> getChildrenByParentId(@RequestParam Long parentId) {
        List<SysResource> result = sysResourceService.getChildrenByParentId(parentId);
        return R.ok(result);
    }

    /**
     * 根据ID查询资源详情
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/{id}")
    public R<SysResource> getResourceById(@PathVariable Long id) {
        SysResource result = sysResourceService.getResourceById(id);
        return R.ok(result);
    }

    /**
     * 根据编码查询资源
     */
    @SaCheckRole("ADMIN")
    @GetMapping("/code/{code}")
    public R<SysResource> getResourceByCode(@PathVariable String code) {
        SysResource result = sysResourceService.getResourceByCode(code);
        return R.ok(result);
    }

    /**
     * 创建资源
     */
    @SaCheckRole("ADMIN")
    @PostMapping
    public R<Void> createResource(@RequestBody SysResource resource) {
        sysResourceService.createResource(resource);
        return R.ok();
    }

    /**
     * 更新资源
     */
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}")
    public R<Void> updateResource(@PathVariable Long id, @RequestBody SysResource resource) {
        resource.setId(id);
        sysResourceService.updateResource(resource);
        return R.ok();
    }

    /**
     * 删除资源
     */
    @SaCheckRole("ADMIN")
    @DeleteMapping("/{id}")
    public R<Void> deleteResource(@PathVariable Long id) {
        sysResourceService.deleteResource(id);
        return R.ok();
    }
}