package com.amms.module.system.controller;

import com.amms.common.result.R;
import com.amms.module.system.entity.SysUser;
import com.amms.module.system.service.SysUserService;
import com.amms.utils.SecurityUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/system/users")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService sysUserService;

    @GetMapping
    public R<IPage<SysUser>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username) {
        IPage<SysUser> result = sysUserService.getUserList(page, size, username);
        return R.ok(result);
    }

    @PutMapping("/{id}/status")
    public R<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        sysUserService.updateUserStatus(id, status);
        return R.ok();
    }

    @GetMapping("/info")
    public R<SysUser> getUserInfo() {
        Long currentUserId = SecurityUtil.getCurrentUserId();
        SysUser userInfo = sysUserService.getUserInfo(currentUserId);
        return R.ok(userInfo);
    }
}
