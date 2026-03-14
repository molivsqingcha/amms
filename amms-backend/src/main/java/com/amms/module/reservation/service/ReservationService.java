package com.amms.module.reservation.service;

import com.amms.module.reservation.entity.Reservation;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.time.LocalDate;
import java.util.List;

public interface ReservationService {

    IPage<Reservation> getPage(Integer page, Integer size, String status);

    Reservation getById(Long id);

    void create(Reservation reservation);

    void approve(Long id);

    void reject(Long id, String reason);

    void complete(Long id);

    List<Reservation> getBoard(LocalDate date);

    /**
     * Returns reservations that can be used to create a work record.
     * The result is filtered by current user role:
     * ADMIN and DISPATCHER can access all approved reservations,
     * OPERATOR can access approved reservations of assigned machines only.
     *
     * @return approved reservations available for work record creation
     */
    List<Reservation> getApprovedForWork();
}
