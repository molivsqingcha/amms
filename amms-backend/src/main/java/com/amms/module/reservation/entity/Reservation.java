package com.amms.module.reservation.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("amms_reservation")
public class Reservation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long machineId;

    private Long farmerId;

    private String workType;

    private String workLocation;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String status; // PENDING-待审批 APPROVED-已通过 REJECTED-已拒绝 WORKING-作业中 COMPLETED-已完成

    private String rejectReason;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    // 非数据库字段，查询时补充展示用
    @TableField(exist = false)
    private String machineName;

    @TableField(exist = false)
    private String operatorName; // 对应机手姓名
}
