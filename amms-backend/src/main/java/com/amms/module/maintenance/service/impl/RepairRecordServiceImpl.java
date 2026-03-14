package com.amms.module.maintenance.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.machine.entity.Machine;
import com.amms.module.machine.mapper.MachineMapper;
import com.amms.module.maintenance.entity.RepairRecord;
import com.amms.module.maintenance.mapper.RepairRecordMapper;
import com.amms.module.maintenance.service.RepairRecordService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RepairRecordServiceImpl implements RepairRecordService {

    private final RepairRecordMapper repairRecordMapper;
    private final MachineMapper machineMapper;

    @Override
    public IPage<RepairRecord> getPage(Integer page, Integer size, Long machineId) {
        Page<RepairRecord> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<RepairRecord> wrapper = new LambdaQueryWrapper<RepairRecord>()
                .eq(machineId != null, RepairRecord::getMachineId, machineId)
                .orderByDesc(RepairRecord::getCreateTime);
        IPage<RepairRecord> result = repairRecordMapper.selectPage(pageObj, wrapper);
        result.getRecords().forEach(r -> {
            if (r.getMachineId() != null) {
                Machine machine = machineMapper.selectById(r.getMachineId());
                if (machine != null) r.setMachineName(machine.getMachineName());
            }
        });
        return result;
    }

    @Override
    public void create(RepairRecord repairRecord) {
        if (repairRecord.getMachineId() == null) {
            throw new BizException("农机ID不能为空");
        }
        if (repairRecord.getRepairTime() == null) {
            repairRecord.setRepairTime(java.time.LocalDateTime.now());
        }
        repairRecordMapper.insert(repairRecord);
    }

    @Override
    public RepairRecord getById(Long id) {
        RepairRecord record = repairRecordMapper.selectById(id);
        if (record == null) {
            throw new BizException("维修记录不存在");
        }
        return record;
    }
}
