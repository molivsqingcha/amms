package com.amms.module.reservation.service.impl;

import com.amms.common.exception.BizException;
import com.amms.module.machine.entity.Machine;
import com.amms.module.machine.mapper.MachineMapper;
import com.amms.module.reservation.entity.Reservation;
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
        // 填充农机名称
        enrichMachineName(result.getRecords());
        return result;
    }

    private void enrichMachineName(List<Reservation> list) {
        if (list == null || list.isEmpty()) return;
        list.forEach(r -> {
            if (r.getMachineId() != null) {
                Machine machine = machineMapper.selectById(r.getMachineId());
                if (machine != null) {
                    r.setMachineName(machine.getMachineName());
                }
            }
        });
    }

    @Override
    public Reservation getById(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BizException("预约不存在");
        }
        return reservation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(Reservation reservation) {
        // 1. 验证农机存在且可用
        Machine machine = machineMapper.selectById(reservation.getMachineId());
        if (machine == null) {
            throw new BizException("农机不存在");
        }
        if ("SCRAPPED".equals(machine.getStatus())) {
            throw new BizException("该农机已报废，无法预约");
        }
        if ("MAINTENANCE".equals(machine.getStatus())) {
            throw new BizException("该农机正在维修，无法预约");
        }

        // 2. 时间验证
        if (reservation.getStartTime() == null || reservation.getEndTime() == null) {
            throw new BizException("预约时间不能为空");
        }
        if (!reservation.getEndTime().isAfter(reservation.getStartTime())) {
            throw new BizException("结束时间必须晚于开始时间");
        }
        if (reservation.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BizException("预约开始时间不能早于当前时间");
        }

        // 3. 时间冲突检测
        List<Reservation> conflicts = reservationMapper.selectConflict(
                reservation.getMachineId(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                null
        );
        if (!conflicts.isEmpty()) {
            throw new BizException("该时间段农机已有预约，请选择其他时间");
        }

        // 4. 设置默认值
        Long currentUserId = SecurityUtil.getCurrentUserId();
        reservation.setFarmerId(currentUserId);
        reservation.setStatus("PENDING");
        reservation.setDeleted(0);
        reservationMapper.insert(reservation);

        // 5. 发送通知消息给管理员（此处简化，实际应查管理员列表）
        sysMessageService.sendMessage(
                1L, // 默认通知ID为1的管理员
                "新预约申请",
                "农户[ID:" + currentUserId + "]提交了农机[" + machine.getMachineName() + "]的预约申请，请及时审批。",
                "RESERVATION",
                reservation.getId()
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BizException("预约不存在");
        }
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new BizException("只能审批待处理状态的预约");
        }

        // 再次检测时间冲突（可能已有其他预约被审批）
        List<Reservation> conflicts = reservationMapper.selectConflict(
                reservation.getMachineId(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                id
        );
        if (!conflicts.isEmpty()) {
            throw new BizException("该时间段农机已有其他已审批的预约，无法通过");
        }

        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus("APPROVED");
        reservationMapper.updateById(update);

        // 通知农户
        sysMessageService.sendMessage(
                reservation.getFarmerId(),
                "预约审批通知",
                "您的预约申请已通过审批，请按时使用农机。",
                "RESERVATION",
                id
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, String reason) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BizException("预约不存在");
        }
        if (!"PENDING".equals(reservation.getStatus())) {
            throw new BizException("只能拒绝待处理状态的预约");
        }

        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus("REJECTED");
        update.setRejectReason(reason);
        reservationMapper.updateById(update);

        // 通知农户
        sysMessageService.sendMessage(
                reservation.getFarmerId(),
                "预约审批通知",
                "您的预约申请已被拒绝，原因：" + reason,
                "RESERVATION",
                id
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void complete(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BizException("预约不存在");
        }
        if (!"APPROVED".equals(reservation.getStatus()) && !"WORKING".equals(reservation.getStatus())) {
            throw new BizException("只能完成已审批或作业中状态的预约");
        }

        Reservation update = new Reservation();
        update.setId(id);
        update.setStatus("COMPLETED");
        reservationMapper.updateById(update);
    }

    @Override
    public List<Reservation> getBoard(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(23, 59, 59);
        List<Reservation> list = reservationMapper.selectList(
                new LambdaQueryWrapper<Reservation>()
                        .eq(Reservation::getDeleted, 0)
                        .and(w -> w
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
                throw new BizException("Current user is not available");
            }
        } else if (!SecurityUtil.hasAnyRole("ADMIN", "DISPATCHER")) {
            return List.of();
        }
        List<Reservation> list = reservationMapper.selectApprovedForWork(operatorId);
        enrichMachineName(list);
        return list;
    }
}
