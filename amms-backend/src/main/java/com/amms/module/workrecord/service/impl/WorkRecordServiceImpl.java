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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(WorkRecord workRecord) {
        if (workRecord.getReservationId() == null) {
            throw new BizException("Reservation ID is required");
        }

        Reservation reservation = reservationMapper.selectById(workRecord.getReservationId());
        if (reservation == null) {
            throw new BizException("Reservation does not exist");
        }
        ReservationStatus currentStatus = ReservationStateMachine.parse(reservation.getStatus());
        if (!ReservationStateMachine.canTransition(currentStatus, ReservationStatus.WORKING)) {
            throw new BizException("Only approved reservations can create work records");
        }

        Long existingRecordCount = workRecordMapper.selectCount(
                new LambdaQueryWrapper<WorkRecord>()
                        .eq(WorkRecord::getReservationId, reservation.getId())
        );
        if (existingRecordCount > 0) {
            throw new BizException("A work record already exists for this reservation");
        }

        Machine machine = machineMapper.selectById(reservation.getMachineId());
        if (machine == null) {
            throw new BizException("Machine does not exist");
        }

        Long currentUserId = SecurityUtil.getCurrentUserId();
        if (SecurityUtil.isOperator()) {
            if (currentUserId == null) {
                throw new BizException("Current user is not available");
            }
            if (machine.getOperatorId() == null || !currentUserId.equals(machine.getOperatorId())) {
                throw new BizException("Operators can only submit records for assigned machines");
            }
        }

        if (workRecord.getActualStart() != null
                && workRecord.getActualEnd() != null
                && !workRecord.getActualEnd().isAfter(workRecord.getActualStart())) {
            throw new BizException("Actual end time must be after actual start time");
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
                alert.setRemark("Total work hours exceeded " + threshold + ", maintenance is required");
                maintenanceAlertMapper.insert(alert);
                log.info("Machine [{}] total hours {} exceeded threshold {}, maintenance alert created",
                        machine.getMachineName(), newTotalHours, threshold);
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
