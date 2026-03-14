package com.amms.module.workrecord.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.machine.entity.Machine;
import com.amms.module.machine.mapper.MachineMapper;
import com.amms.module.maintenance.entity.MaintenanceAlert;
import com.amms.module.maintenance.mapper.MaintenanceAlertMapper;
import com.amms.module.workrecord.entity.WorkRecord;
import com.amms.module.workrecord.mapper.WorkRecordMapper;
import com.amms.module.workrecord.service.WorkRecordService;
import com.amms.utils.SecurityUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkRecordServiceImpl implements WorkRecordService {

    private final WorkRecordMapper workRecordMapper;
    private final MachineMapper machineMapper;
    private final MaintenanceAlertMapper maintenanceAlertMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(WorkRecord workRecord) {
        // 1. 验证农机存在
        Machine machine = machineMapper.selectById(workRecord.getMachineId());
        if (machine == null) {
            throw new BizException("农机不存在");
        }

        // 2. 计算工作时长（如果未传入则根据开始/结束时间计算）
        if (workRecord.getWorkHours() == null
                && workRecord.getActualStart() != null
                && workRecord.getActualEnd() != null) {
            long minutes = java.time.Duration.between(
                    workRecord.getActualStart(), workRecord.getActualEnd()).toMinutes();
            workRecord.setWorkHours(new BigDecimal(minutes).divide(new BigDecimal(60), 2, java.math.RoundingMode.HALF_UP));
        }

        // 3. 设置操作员ID
        if (workRecord.getOperatorId() == null) {
            workRecord.setOperatorId(SecurityUtil.getCurrentUserId());
        }

        workRecordMapper.insert(workRecord);

        // 4. 更新农机累计作业时长
        BigDecimal addHours = workRecord.getWorkHours() != null ? workRecord.getWorkHours() : BigDecimal.ZERO;
        BigDecimal newTotalHours = (machine.getTotalHours() != null ? machine.getTotalHours() : BigDecimal.ZERO)
                .add(addHours);

        Machine machineUpdate = new Machine();
        machineUpdate.setId(machine.getId());
        machineUpdate.setTotalHours(newTotalHours);
        machineMapper.updateById(machineUpdate);

        // 5. 检查是否超过维护阈值，若超过则自动生成维护预警
        int threshold = machine.getMaintainThreshold() != null ? machine.getMaintainThreshold() : 200;
        BigDecimal thresholdBD = new BigDecimal(threshold);
        // 检查是否刚刚越过阈值（之前未超，现在超了）
        BigDecimal oldHours = machine.getTotalHours() != null ? machine.getTotalHours() : BigDecimal.ZERO;
        if (oldHours.compareTo(thresholdBD) < 0 && newTotalHours.compareTo(thresholdBD) >= 0) {
            // 检查是否已有待处理的预警
            Long existingAlert = maintenanceAlertMapper.selectCount(
                    new LambdaQueryWrapper<MaintenanceAlert>()
                            .eq(MaintenanceAlert::getMachineId, machine.getId())
                            .eq(MaintenanceAlert::getStatus, "PENDING")
            );
            if (existingAlert == 0) {
                MaintenanceAlert alert = new MaintenanceAlert();
                alert.setMachineId(machine.getId());
                alert.setAlertType("HOUR_THRESHOLD");
                alert.setTriggerHours(newTotalHours);
                alert.setStatus("PENDING");
                alert.setRemark("累计作业时长超过" + threshold + "小时，请及时维护");
                maintenanceAlertMapper.insert(alert);
                log.info("农机[{}]累计时长{}超过阈值{}，已生成维护预警", machine.getMachineName(), newTotalHours, threshold);
            }
        }
    }

    @Override
    public IPage<WorkRecord> getPage(Integer page, Integer size, Long machineId) {
        Page<WorkRecord> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<WorkRecord> wrapper = new LambdaQueryWrapper<WorkRecord>()
                .eq(machineId != null, WorkRecord::getMachineId, machineId)
                .orderByDesc(WorkRecord::getCreateTime);
        IPage<WorkRecord> result = workRecordMapper.selectPage(pageObj, wrapper);
        result.getRecords().forEach(r -> {
            if (r.getMachineId() != null) {
                Machine m = machineMapper.selectById(r.getMachineId());
                if (m != null) r.setMachineName(m.getMachineName());
            }
        });
        return result;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();

        // 各农机累计时长
        List<WorkRecord> allRecords = workRecordMapper.selectList(null);
        Map<Long, BigDecimal> machineHours = allRecords.stream()
                .collect(Collectors.groupingBy(
                        WorkRecord::getMachineId,
                        Collectors.reducing(BigDecimal.ZERO,
                                r -> r.getWorkHours() != null ? r.getWorkHours() : BigDecimal.ZERO,
                                BigDecimal::add)
                ));
        result.put("machineHours", machineHours);

        // 本月作业次数
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime startOfMonth = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = currentMonth.atEndOfMonth().atTime(23, 59, 59);
        List<WorkRecord> monthRecords = workRecordMapper.selectList(
                new LambdaQueryWrapper<WorkRecord>()
                        .between(WorkRecord::getCreateTime, startOfMonth, endOfMonth)
        );
        result.put("monthCount", monthRecords.size());

        // 近7天每天作业趋势（按天统计次数）
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        List<WorkRecord> recentRecords = workRecordMapper.selectList(
                new LambdaQueryWrapper<WorkRecord>()
                        .ge(WorkRecord::getCreateTime, sevenDaysAgo)
                        .orderByAsc(WorkRecord::getCreateTime)
        );
        Map<String, Long> dailyCount = recentRecords.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getCreateTime().toLocalDate().toString(),
                        Collectors.counting()
                ));
        result.put("dailyCount", dailyCount);

        return result;
    }
}
