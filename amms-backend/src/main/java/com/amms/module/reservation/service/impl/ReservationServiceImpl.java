package com.amms.module.reservation.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.machine.entity.Machine;
import com.amms.module.machine.mapper.MachineMapper;
import com.amms.module.reservation.entity.Reservation;
import com.amms.module.reservation.enums.ReservationStateMachine;
import com.amms.module.reservation.enums.ReservationStatus;
import com.amms.module.reservation.mapper.ReservationMapper;
import com.amms.module.reservation.service.ReservationService;
import com.amms.module.system.service.SysMessageService;
import com.amms.utils.SecurityUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationMapper reservationMapper;
    private final MachineMapper machineMapper;
    private final SysMessageService sysMessageService;

    @Override
    public IPage<Reservation> getPage(Integer page, Integer size, String status) {
        Page<Reservation> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getDeleted, 0)
                .eq(StringUtils.hasText(status), Reservation::getStatus, status)
                .orderByDesc(Reservation::getCreateTime);
        IPage<Reservation> result = reservationMapper.selectPage(pageObj, wrapper);
        enrichMachineName(result.getRecords());
        return result;
    }

    private void enrichMachineName(List<Reservation> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        list.forEach(item -> {
            if (item.getMachineId() != null) {
                Machine machine = machineMapper.selectById(item.getMachineId());
                if (machine != null) {
                    item.setMachineName(machine.getMachineName());
                }
            }
        });
    }

    @Override
    public Reservation getById(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BizException("Reservation does not exist");
        }
        return reservation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(Reservation reservation) {
        Machine machine = machineMapper.selectById(reservation.getMachineId());
        if (machine == null) {
            throw new BizException("Machine does not exist");
        }
        if ("SCRAPPED".equals(machine.getStatus())) {
            throw new BizException("The machine is scrapped and cannot be reserved");
        }
        if ("MAINTENANCE".equals(machine.getStatus())) {
            throw new BizException("The machine is under maintenance and cannot be reserved");
        }

        if (reservation.getStartTime() == null || reservation.getEndTime() == null) {
            throw new BizException("Reservation time is required");
        }
        if (!reservation.getEndTime().isAfter(reservation.getStartTime())) {
            throw new BizException("End time must be after start time");
        }
        if (reservation.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BizException("Start time cannot be earlier than now");
        }

        List<Reservation> conflicts = reservationMapper.selectConflict(
                reservation.getMachineId(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                null
        );
        if (!conflicts.isEmpty()) {
            throw new BizException("The machine is already reserved in this time range");
        }

        Long currentUserId = SecurityUtil.getCurrentUserId();
        reservation.setFarmerId(currentUserId);
        reservation.setStatus(ReservationStatus.PENDING.code());
        reservation.setDeleted(0);
        reservationMapper.insert(reservation);

        sysMessageService.sendMessage(
                1L,
                "新的预约申请",
                "农户 [ID:" + currentUserId + "] 提交了农机 [" + machine.getMachineName() + "] 的预约",
                "RESERVATION",
                reservation.getId()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BizException("Reservation does not exist");
        }
        assertTransition(reservation.getStatus(), ReservationStatus.APPROVED, "只有待批准的预约才能被批准");

        List<Reservation> conflicts = reservationMapper.selectConflict(
                reservation.getMachineId(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                id
        );
        if (!conflicts.isEmpty()) {
            throw new BizException("该时间段内已存在其他已批准的预约");
        }

        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus(ReservationStatus.APPROVED.code());
        reservationMapper.updateById(update);

        sysMessageService.sendMessage(
                reservation.getFarmerId(),
                "预约已批准",
                "您的预约已获批准",
                "RESERVATION",
                id
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String reason) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BizException("Reservation does not exist");
        }
        assertTransition(reservation.getStatus(), ReservationStatus.REJECTED, "只有待批准的预约才能被拒绝");

        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus(ReservationStatus.REJECTED.code());
        update.setRejectReason(reason);
        reservationMapper.updateById(update);

        sysMessageService.sendMessage(
                reservation.getFarmerId(),
                "预约已拒绝",
                "您的预约已被拒绝。原因：" + reason,
                "RESERVATION",
                id
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BizException("Reservation does not exist");
        }
        assertTransition(reservation.getStatus(), ReservationStatus.COMPLETED, "只有作业中的预约才能完成");

        Machine machine = machineMapper.selectById(reservation.getMachineId());
        if (machine == null) {
            throw new BizException("Machine does not exist");
        }
        if (SecurityUtil.isOperator()) {
            Long currentUserId = SecurityUtil.getCurrentUserId();
            if (currentUserId == null) {
                throw new BizException("当前用户不可用");
            }
            if (machine.getOperatorId() != null && !currentUserId.equals(machine.getOperatorId())) {
                throw new BizException("只有分配的操作员才能完成此预约");
            }
        }

        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus(ReservationStatus.COMPLETED.code());
        reservationMapper.updateById(update);

        if (!"SCRAPPED".equals(machine.getStatus()) && !"MAINTENANCE".equals(machine.getStatus())) {
            Machine machineUpdate = new Machine();
            machineUpdate.setId(machine.getId());
            machineUpdate.setStatus("IDLE");
            machineMapper.updateById(machineUpdate);
        }
    }

    @Override
    public List<Reservation> getBoard(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);
        List<Reservation> list = reservationMapper.selectList(
                new LambdaQueryWrapper<Reservation>()
                        .eq(Reservation::getDeleted, 0)
                        .and(wrapper -> wrapper
                                .between(Reservation::getStartTime, startOfDay, endOfDay)
                                .or()
                                .between(Reservation::getEndTime, startOfDay, endOfDay)
                                .or()
                                .le(Reservation::getStartTime, startOfDay)
                                .ge(Reservation::getEndTime, endOfDay)
                        )
                        .orderByAsc(Reservation::getStartTime)
        );
        enrichMachineName(list);
        return list;
    }

    @Override
    public List<Reservation> getApprovedForWork() {
        Long operatorId = null;
        if (SecurityUtil.isOperator()) {
            operatorId = SecurityUtil.getCurrentUserId();
            if (operatorId == null) {
                throw new BizException("当前用户不可用");
            }
        } else if (!SecurityUtil.hasAnyRole("ADMIN", "DISPATCHER")) {
            return List.of();
        }
        List<Reservation> list = reservationMapper.selectApprovedForWork(operatorId);
        enrichMachineName(list);
        return list;
    }

    /**
     * Validates a state transition against the reservation state machine.
     *
     * @param currentStatus current status code persisted in reservation
     * @param targetStatus target status
     * @param errorMessage business-facing error message when transition is not allowed
     */
    private void assertTransition(String currentStatus, ReservationStatus targetStatus, String errorMessage) {
        ReservationStatus current = ReservationStateMachine.parse(currentStatus);
        if (!ReservationStateMachine.canTransition(current, targetStatus)) {
            throw new BizException(errorMessage);
        }
    }
}
