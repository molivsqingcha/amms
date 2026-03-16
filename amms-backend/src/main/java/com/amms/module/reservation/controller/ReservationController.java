package com.amms.module.reservation.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.annotation.SaMode;
import com.amms.common.result.R;
import com.amms.module.reservation.entity.Reservation;
import com.amms.module.reservation.service.ReservationService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    // 所有登录用户均可查询（service层做数据过滤）
    @GetMapping
    public R<IPage<Reservation>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        IPage<Reservation> result = reservationService.getPage(page, size, status);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<Reservation> getById(@PathVariable Long id) {
        Reservation reservation = reservationService.getById(id);
        return R.ok(reservation);
    }

    // 预约创建：调度员受理
    @SaCheckRole(value = {"ADMIN", "DISPATCHER"}, mode = SaMode.OR)
    @PostMapping
    public R<Void> create(@RequestBody Reservation reservation) {
        reservationService.create(reservation);
        return R.ok();
    }

    // 审批通过/驳回：调度员操作
    @SaCheckRole(value = {"ADMIN", "DISPATCHER"}, mode = SaMode.OR)
    @PutMapping("/{id}/approve")
    public R<Void> approve(@PathVariable Long id) {
        reservationService.approve(id);
        return R.ok();
    }

    @SaCheckRole(value = {"ADMIN", "DISPATCHER"}, mode = SaMode.OR)
    @PutMapping("/{id}/reject")
    public R<Void> reject(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        reservationService.reject(id, reason);
        return R.ok();
    }

    // 标记完成：机手操作
    @SaCheckRole(value = {"ADMIN", "DISPATCHER", "OPERATOR"}, mode = SaMode.OR)
    @PutMapping("/{id}/complete")
    public R<Void> complete(@PathVariable Long id) {
        reservationService.complete(id);
        return R.ok();
    }

    // 调度看板：调度员 + 管理员
    @SaCheckRole(value = {"ADMIN", "DISPATCHER"}, mode = SaMode.OR)
    @GetMapping("/board")
    public R<List<Reservation>> getBoard(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        List<Reservation> result = reservationService.getBoard(date);
        return R.ok(result);
    }

    @SaCheckRole(value = {"ADMIN", "DISPATCHER", "OPERATOR"}, mode = SaMode.OR)
    @GetMapping("/eligible-for-work")
    public R<List<Reservation>> getApprovedForWork() {
        return R.ok(reservationService.getApprovedForWork());
    }
}
