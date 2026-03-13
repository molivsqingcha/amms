package com.amms.module.workrecord.controller;

import com.amms.common.result.R;
import com.amms.module.workrecord.entity.WorkRecord;
import com.amms.module.workrecord.service.WorkRecordService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/work-records")
@RequiredArgsConstructor
public class WorkRecordController {

    private final WorkRecordService workRecordService;

    @PostMapping
    public R<Void> create(@RequestBody WorkRecord workRecord) {
        workRecordService.create(workRecord);
        return R.ok();
    }

    @GetMapping
    public R<IPage<WorkRecord>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long machineId) {
        IPage<WorkRecord> result = workRecordService.getPage(page, size, machineId);
        return R.ok(result);
    }

    @GetMapping("/statistics")
    public R<Map<String, Object>> getStatistics() {
        Map<String, Object> result = workRecordService.getStatistics();
        return R.ok(result);
    }
}
