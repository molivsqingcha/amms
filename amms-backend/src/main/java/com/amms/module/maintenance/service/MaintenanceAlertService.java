package com.amms.module.maintenance.service;

import com.amms.module.maintenance.entity.MaintenanceAlert;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.Map;

public interface MaintenanceAlertService {

    IPage<MaintenanceAlert> getPage(Integer page, Integer size, String status);

    void handle(Long id, Map<String, Object> params);
}
