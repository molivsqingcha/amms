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
     * Parses a raw status string to enum.
     *
     * @param rawStatus status value from persistence
     * @return parsed status enum
     */
    public static ReservationStatus parse(String rawStatus) {
        if (rawStatus == null || rawStatus.isBlank()) {
            throw new BizException("Reservation status is missing");
        }
        try {
            return ReservationStatus.valueOf(rawStatus);
        } catch (IllegalArgumentException ex) {
            throw new BizException("Unsupported reservation status: " + rawStatus);
        }
    }

    /**
     * Returns whether the state transition is allowed.
     *
     * @param current current status
     * @param target target status
     * @return true when transition is allowed
     */
    public static boolean canTransition(ReservationStatus current, ReservationStatus target) {
        Set<ReservationStatus> nextStates = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        return nextStates.contains(target);
    }

    /**
     * Ensures the target state is reachable from current state.
     *
     * @param current current status
     * @param target target status
     */
    public static void assertTransition(ReservationStatus current, ReservationStatus target) {
        if (!canTransition(current, target)) {
            throw new BizException("Invalid reservation transition: " + current.code() + " -> " + target.code());
        }
    }
}
