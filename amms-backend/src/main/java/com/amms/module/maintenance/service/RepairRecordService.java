package com.amms.module.maintenance.service;

import com.amms.module.maintenance.entity.RepairRecord;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface RepairRecordService {

    IPage<RepairRecord> getPage(Integer page, Integer size, Long machineId);

    void create(RepairRecord repairRecord);

    RepairRecord getById(Long id);
}
