package com.amms.module.reservation.enums;

import com.amms.common.exception.BizException;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Centralized reservation state machine.
 * <p>
 * Allowed transitions:
 * PENDING -> APPROVED / REJECTED,
 * APPROVED -> WORKING,
 * WORKING -> COMPLETED.
 * </p>
 */
public final class ReservationStateMachine {

    private static final Map<ReservationStatus, Set<ReservationStatus>> ALLOWED_TRANSITIONS = Map.of(
            ReservationStatus.PENDING, EnumSet.of(ReservationStatus.APPROVED, ReservationStatus.REJECTED),
            ReservationStatus.APPROVED, EnumSet.of(ReservationStatus.WORKING),
            ReservationStatus.WORKING, EnumSet.of(ReservationStatus.COMPLETED),
            ReservationStatus.REJECTED, EnumSet.noneOf(ReservationStatus.class),
            ReservationStatus.COMPLETED, EnumSet.noneOf(ReservationStatus.class)
    );

    private ReservationStateMachine() {
    }

    /**
     * 解析原始状态字符串为枚举
     *
     * @param rawStatus 持久层返回的状态值
     * @return 解析后的状态枚举
     */
    public static ReservationStatus parse(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            throw new BizException("预约状态不能为空");
        }
        try {
            return ReservationStatus.valueOf(rawStatus);
        } catch (IllegalArgumentException ex) {
            throw new BizException("不支持的预约状态：" + rawStatus);
        }
    }

    /**
     * 返回是否允许该状态转换
     *
     * @param current 当前状态
     * @param target 目标状态
     * @return 当转换被允许时返回 true
     */
    public static boolean canTransition(ReservationStatus current, ReservationStatus target) {
        Set<ReservationStatus> nextStates = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        return nextStates.contains(target);
    }

    /**
     * 确保目标状态可以从当前状态到达
     *
     * @param current 当前状态
     * @param target 目标状态
     */
    public static void assertTransition(ReservationStatus current, ReservationStatus target) {
        if (!canTransition(current, target)) {
            throw new BizException("无效的预约状态转换：" + current.code() + " -> " + target.code());
        }
    }
}
