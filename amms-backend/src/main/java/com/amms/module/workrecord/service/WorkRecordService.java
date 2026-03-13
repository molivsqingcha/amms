package com.amms.module.workrecord.service;

import com.amms.module.workrecord.entity.WorkRecord;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.Map;

public interface WorkRecordService {

    void create(WorkRecord workRecord);

    IPage<WorkRecord> getPage(Integer page, Integer size, Long machineId);

    Map<String, Object> getStatistics();
}
