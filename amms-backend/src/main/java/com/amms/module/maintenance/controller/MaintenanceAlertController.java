package com.amms.module.maintenance.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.amms.common.result.R;
import com.amms.module.maintenance.entity.MaintenanceAlert;
import com.amms.module.maintenance.service.MaintenanceAlertService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/maintenance/alerts")
@RequiredArgsConstructor
public class MaintenanceAlertController {

    private final MaintenanceAlertService maintenanceAlertService;

    @GetMapping
    public R<IPage<MaintenanceAlert>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        IPage<MaintenanceAlert> result = maintenanceAlertService.getPage(page, size, status);
        return R.ok(result);
    }

    // 处理预警：农机管理员操作
    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @PutMapping("/{id}/handle")
    public R<Void> handle(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        maintenanceAlertService.handle(id, params);
        return R.ok();
    }
}
