package com.amms.module.reservation.mapper;

import com.amms.module.reservation.entity.Reservation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {

    /**
     * 查询时间冲突的预约（用于时间冲突检测）
     */
    List<Reservation> selectConflict(
            @Param("machineId") Long machineId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("excludeId") Long excludeId
    );

    /**
     * Returns approved reservations that can be selected for work record creation.
     *
     * @param operatorId operator user id; null means no operator filter
     * @return approved reservations available for work records
     */
    List<Reservation> selectApprovedForWork(@Param("operatorId") Long operatorId);
}
