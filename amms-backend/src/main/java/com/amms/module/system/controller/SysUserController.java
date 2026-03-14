package com.amms.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.amms.common.result.R;
import com.amms.module.system.dto.RegisterRequest;
import com.amms.module.system.dto.UpdateUserRequest;
import com.amms.module.system.dto.UserVO;
import com.amms.module.system.entity.SysRole;
import com.amms.module.system.entity.SysUser;
import com.amms.module.system.service.SysUserService;
import com.amms.utils.SecurityUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    // 用户列表（含角色）：仅系统管理员
    @SaCheckRole("ADMIN")
    @GetMapping
    public R<IPage<UserVO>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username) {
        IPage<UserVO> result = sysUserService.getUserList(page, size, username);
        return R.ok(result);
    }

    // 新增用户（管理员操作）
    @SaCheckRole("ADMIN")
    @PostMapping
    public R<Void> createUser(@Valid @RequestBody RegisterRequest request) {
        sysUserService.createUser(request);
        return R.ok();
    }

    // 编辑用户（修改信息+角色）
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}")
    public R<Void> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        sysUserService.updateUser(id, request);
        return R.ok();
    }

    // 启用/禁用用户
    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/status")
    public R<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        sysUserService.updateUserStatus(id, status);
        return R.ok();
    }

    // 删除用户（逻辑删除）
    @SaCheckRole("ADMIN")
    @DeleteMapping("/{id}")
    public R<Void> deleteUser(@PathVariable Long id) {
        sysUserService.deleteUser(id);
        return R.ok();
    }

    // 获取当前登录用户信息：所有角色可访问
    @GetMapping("/info")
    public R<SysUser> getUserInfo() {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        SysUser userInfo = sysUserService.getUserInfo(currentUserId);
        return R.ok(userInfo);
    }

    // 获取角色列表（用于下拉选择）：仅管理员
    @SaCheckRole("ADMIN")
    @GetMapping("/roles")
    public R<List<SysRole>> getRoleList() {
        return R.ok(sysUserService.getRoleList());
    }

    // 仅上传头像图片，返回URL（用于新增用户时预上传，不绑定任何用户）
    @SaCheckRole("ADMIN")
    @PostMapping("/avatar/upload")
    public R<String> uploadAvatarImage(@RequestParam("file") MultipartFile file) {
        return R.ok(sysUserService.uploadAvatarImage(file));
    }

    // 上传自己的头像：所有登录用户均可
    @PostMapping("/avatar")
    public R<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = SecurityUtil.getCurrentUserId();
        String avatarUrl = sysUserService.updateAvatar(userId, file);
        return R.ok(avatarUrl);
    }

    // 管理员为指定用户上传头像
    @SaCheckRole("ADMIN")
    @PostMapping("/{id}/avatar")
    public R<String> uploadAvatarForUser(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        String avatarUrl = sysUserService.updateAvatar(id, file);
        return R.ok(avatarUrl);
    }
}
