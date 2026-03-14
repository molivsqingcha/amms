package com.amms.module.maintenance.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.amms.common.result.R;
import com.amms.module.maintenance.entity.RepairRecord;
import com.amms.module.maintenance.service.RepairRecordService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maintenance/repairs")
@RequiredArgsConstructor
public class RepairRecordController {

    private final RepairRecordService repairRecordService;

    @GetMapping
    public R<IPage<RepairRecord>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long machineId) {
        IPage<RepairRecord> result = repairRecordService.getPage(page, size, machineId);
        return R.ok(result);
    }

    @SaCheckRole(value = {"ADMIN", "ASSET_MANAGER"}, mode = SaMode.OR)
    @PostMapping
    public R<Void> create(@RequestBody RepairRecord repairRecord) {
        repairRecordService.create(repairRecord);
        return R.ok();
    }

    @GetMapping("/{id}")
    public R<RepairRecord> getById(@PathVariable Long id) {
        RepairRecord record = repairRecordService.getById(id);
        return R.ok(record);
    }
}
