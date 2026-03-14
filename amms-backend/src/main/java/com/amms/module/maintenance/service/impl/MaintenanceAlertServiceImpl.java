package com.amms.module.maintenance.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.machine.entity.Machine;
import com.amms.module.machine.mapper.MachineMapper;
import com.amms.module.maintenance.entity.MaintenanceAlert;
import com.amms.module.maintenance.entity.RepairRecord;
import com.amms.module.maintenance.mapper.MaintenanceAlertMapper;
import com.amms.module.maintenance.mapper.RepairRecordMapper;
import com.amms.module.maintenance.service.MaintenanceAlertService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MaintenanceAlertServiceImpl implements MaintenanceAlertService {

    private final MaintenanceAlertMapper maintenanceAlertMapper;
    private final RepairRecordMapper repairRecordMapper;
    private final MachineMapper machineMapper;

    @Override
    public IPage<MaintenanceAlert> getPage(Integer page, Integer size, String status) {
        Page<MaintenanceAlert> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<MaintenanceAlert> wrapper = new LambdaQueryWrapper<MaintenanceAlert>()
                .eq(StringUtils.hasText(status), MaintenanceAlert::getStatus, status)
                .orderByDesc(MaintenanceAlert::getCreateTime);
        IPage<MaintenanceAlert> result = maintenanceAlertMapper.selectPage(pageObj, wrapper);
        result.getRecords().forEach(a -> {
            if (a.getMachineId() != null) {
                Machine machine = machineMapper.selectById(a.getMachineId());
                if (machine != null) {
                    a.setMachineName(machine.getMachineName());
                }
            }
        });
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(Long id, Map<String, Object> params) {
        MaintenanceAlert alert = maintenanceAlertMapper.selectById(id);
        if (alert == null) {
            throw new BizException("Maintenance alert does not exist");
        }
        if ("HANDLED".equals(alert.getStatus())) {
            throw new BizException("This maintenance alert has already been handled");
        }

        MaintenanceAlert update = new MaintenanceAlert();
        update.setId(id);
        update.setStatus("HANDLED");
        update.setHandleTime(LocalDateTime.now());
        if (params.containsKey("remark")) {
            update.setRemark((String) params.get("remark"));
        }
        maintenanceAlertMapper.updateById(update);

        if (params.containsKey("createRepair") && Boolean.TRUE.equals(params.get("createRepair"))) {
            RepairRecord repairRecord = new RepairRecord();
            repairRecord.setMachineId(alert.getMachineId());
            repairRecord.setAlertId(alert.getId());
            repairRecord.setRepairTime(LocalDateTime.now());
            if (params.containsKey("repairContent")) {
                repairRecord.setRepairContent((String) params.get("repairContent"));
            }
            if (params.containsKey("repairCost")) {
                Object cost = params.get("repairCost");
                if (cost instanceof Number) {
                    repairRecord.setRepairCost(new BigDecimal(cost.toString()));
                }
            }
            if (params.containsKey("repairer")) {
                repairRecord.setRepairer((String) params.get("repairer"));
            }
            if (params.containsKey("remark")) {
                repairRecord.setRemark((String) params.get("remark"));
            }
            repairRecordMapper.insert(repairRecord);
        }
    }
}
