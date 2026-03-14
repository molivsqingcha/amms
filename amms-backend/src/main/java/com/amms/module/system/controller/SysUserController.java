package com.amms.module.system.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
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

    @SaCheckRole("ADMIN")
    @GetMapping
    public R<IPage<UserVO>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username) {
        IPage<UserVO> result = sysUserService.getUserList(page, size, username);
        return R.ok(result);
    }

    @SaCheckRole("ADMIN")
    @PostMapping
    public R<Void> createUser(@Valid @RequestBody RegisterRequest request) {
        sysUserService.createUser(request);
        return R.ok();
    }

    @SaCheckRole("ADMIN")
    @PutMapping("/{id}")
    public R<Void> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        sysUserService.updateUser(id, request);
        return R.ok();
    }

    @SaCheckRole("ADMIN")
    @PutMapping("/{id}/status")
    public R<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        sysUserService.updateUserStatus(id, status);
        return R.ok();
    }

    @SaCheckRole("ADMIN")
    @DeleteMapping("/{id}")
    public R<Void> deleteUser(@PathVariable Long id) {
        sysUserService.deleteUser(id);
        return R.ok();
    }

    @GetMapping("/info")
    public R<SysUser> getUserInfo() {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        SysUser userInfo = sysUserService.getUserInfo(currentUserId);
        return R.ok(userInfo);
    }

    @SaCheckRole("ADMIN")
    @GetMapping("/roles")
    public R<List<SysRole>> getRoleList() {
        return R.ok(sysUserService.getRoleList());
    }

    /**
     * Returns active operator accounts for machine assignment.
     *
     * @return active operators
     */
    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @GetMapping("/operators")
    public R<List<SysUser>> getOperators() {
        return R.ok(sysUserService.getOperators());
    }

    @SaCheckRole("ADMIN")
    @PostMapping("/avatar/upload")
    public R<String> uploadAvatarImage(@RequestParam("file") MultipartFile file) {
        return R.ok(sysUserService.uploadAvatarImage(file));
    }

    @PostMapping("/avatar")
    public R<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = SecurityUtil.getCurrentUserId();
        String avatarUrl = sysUserService.updateAvatar(userId, file);
        return R.ok(avatarUrl);
    }

    @SaCheckRole("ADMIN")
    @PostMapping("/{id}/avatar")
    public R<String> uploadAvatarForUser(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        String avatarUrl = sysUserService.updateAvatar(id, file);
        return R.ok(avatarUrl);
    }
}
