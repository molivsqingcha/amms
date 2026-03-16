package com.amms.module.workrecord.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.machine.entity.Machine;
import com.amms.module.machine.mapper.MachineMapper;
import com.amms.module.maintenance.entity.MaintenanceAlert;
import com.amms.module.maintenance.mapper.MaintenanceAlertMapper;
import com.amms.module.reservation.entity.Reservation;
import com.amms.module.reservation.enums.ReservationStateMachine;
import com.amms.module.reservation.enums.ReservationStatus;
import com.amms.module.reservation.mapper.ReservationMapper;
import com.amms.module.workrecord.entity.WorkRecord;
import com.amms.module.system.entity.SysUser;
import com.amms.module.system.mapper.SysUserMapper;
import com.amms.module.system.service.SysMessageService;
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
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Arrays;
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
    private final ReservationMapper reservationMapper;
    private final SysUserMapper sysUserMapper;
    private final SysMessageService sysMessageService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(WorkRecord workRecord) {
        if (workRecord.getReservationId() == null) {
            throw new BizException("预约ID不能为空");
        }

        Reservation reservation = reservationMapper.selectById(workRecord.getReservationId());
        if (reservation == null) {
            throw new BizException("预约记录不存在");
        }
        ReservationStatus currentStatus = ReservationStateMachine.parse(reservation.getStatus());
        if (!ReservationStateMachine.canTransition(currentStatus, ReservationStatus.WORKING)) {
            throw new BizException("只有已批准的预约才能创建作业记录");
        }

        Long existingRecordCount = workRecordMapper.selectCount(
                new LambdaQueryWrapper<WorkRecord>()
                        .eq(WorkRecord::getReservationId, reservation.getId())
        );
        if (existingRecordCount > 0) {
            throw new BizException("该预约已存在作业记录");
        }

        Machine machine = machineMapper.selectById(reservation.getMachineId());
        if (machine == null) {
            throw new BizException("农机不存在");
        }

        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (SecurityUtil.isOperator()) {
            if (currentUserId == null) {
                throw new BizException("当前用户不可用");
            }
            if (machine.getOperatorId() != null && !currentUserId.equals(machine.getOperatorId())) {
                throw new BizException("操作员只能为分配的农机提交记录");
            }
        }

        if (workRecord.getActualStart() != null
                && workRecord.getActualEnd() != null
                && !workRecord.getActualEnd().isAfter(workRecord.getActualStart())) {
            throw new BizException("实际结束时间必须晚于实际开始时间");
        }

        workRecord.setMachineId(reservation.getMachineId());
        workRecord.setFarmerId(reservation.getFarmerId());
        if (workRecord.getOperatorId() == null) {
            workRecord.setOperatorId(currentUserId);
        }

        if (workRecord.getWorkHours() == null
                && workRecord.getActualStart() != null
                && workRecord.getActualEnd() != null) {
            long minutes = Duration.between(workRecord.getActualStart(), workRecord.getActualEnd()).toMinutes();
            workRecord.setWorkHours(new BigDecimal(minutes).divide(new BigDecimal(60), 2, RoundingMode.HALF_UP));
        }

        workRecordMapper.insert(workRecord);

        BigDecimal addHours = workRecord.getWorkHours() != null ? workRecord.getWorkHours() : BigDecimal.ZERO;
        BigDecimal oldHours = machine.getTotalHours() != null ? machine.getTotalHours() : BigDecimal.ZERO;
        BigDecimal newTotalHours = oldHours.add(addHours);

        Machine machineUpdate = new Machine();
        machineUpdate.setId(machine.getId());
        machineUpdate.setTotalHours(newTotalHours);
        machineUpdate.setStatus("WORKING");
        machineMapper.updateById(machineUpdate);

        Reservation reservationUpdate = new Reservation();
        reservationUpdate.setId(reservation.getId());
        reservationUpdate.setStatus(ReservationStatus.WORKING.code());
        reservationMapper.updateById(reservationUpdate);

        int threshold = machine.getMaintainThreshold() != null ? machine.getMaintainThreshold() : 200;
        BigDecimal thresholdHours = new BigDecimal(threshold);
        if (newTotalHours.compareTo(thresholdHours) >= 0) {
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
                alert.setRemark("累计工时已超过" + threshold + "小时，需要进行维护");
                maintenanceAlertMapper.insert(alert);
                log.info("农机[{}]累计工时{}已超过阈值{}小时，已创建维护预警",
                        machine.getMachineName(), newTotalHours, threshold);

                // 通知 ADMIN 和 ASSET_MANAGER
                String title = "维护预警：" + machine.getMachineName();
                String content = "农机【" + machine.getMachineName() + "】（编号：" + machine.getMachineNo()
                        + "）累计工时已达 " + newTotalHours + " 小时，超过维护阈值 " + threshold + " 小时，请及时安排维护。";
                List<SysUser> admins = sysUserMapper.selectUsersByRoleCodes(
                        Arrays.asList("ADMIN", "ASSET_MANAGER"));
                for (SysUser user : admins) {
                    sysMessageService.sendMessage(user.getId(), title, content, "MAINTENANCE_ALERT", alert.getId());
                }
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
        result.getRecords().forEach(record -> {
            if (record.getMachineId() != null) {
                Machine machine = machineMapper.selectById(record.getMachineId());
                if (machine != null) {
                    record.setMachineName(machine.getMachineName());
                }
            }
        });
        return result;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();

        List<WorkRecord> allRecords = workRecordMapper.selectList(null);
        Map<Long, BigDecimal> machineHours = allRecords.stream()
                .collect(Collectors.groupingBy(
                        WorkRecord::getMachineId,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                record -> record.getWorkHours() != null ? record.getWorkHours() : BigDecimal.ZERO,
                                BigDecimal::add
                        )
                ));
        result.put("machineHours", machineHours);

        YearMonth currentMonth = YearMonth.now();
        LocalDateTime startOfMonth = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime endOfMonth = currentMonth.atEndOfMonth().atTime(23, 59, 59);
        List<WorkRecord> monthRecords = workRecordMapper.selectList(
                new LambdaQueryWrapper<WorkRecord>()
                        .between(WorkRecord::getCreateTime, startOfMonth, endOfMonth)
        );
        result.put("monthCount", monthRecords.size());

        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        List<WorkRecord> recentRecords = workRecordMapper.selectList(
                new LambdaQueryWrapper<WorkRecord>()
                        .ge(WorkRecord::getCreateTime, sevenDaysAgo)
                        .orderByAsc(WorkRecord::getCreateTime)
        );
        Map<String, Long> dailyCount = recentRecords.stream()
                .collect(Collectors.groupingBy(
                        record -> record.getCreateTime().toLocalDate().toString(),
                        Collectors.counting()
                ));
        result.put("dailyCount", dailyCount);

        return result;
    }
}