package com.amms.module.reservation.enums;

/**
 * Reservation lifecycle status.
 */
public enum ReservationStatus {
    PENDING,
    APPROVED,
    REJECTED,
    WORKING,
    COMPLETED;

    /**
     * Returns the persistent code used in database and API payloads.
     *
     * @return status code
     */
    public String code() {
        return name();
    }
}
