package com.amms.module.maintenance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("amms_maintenance_alert")
public class MaintenanceAlert {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long machineId;

    private String alertType; // HOUR_THRESHOLD-小时阈值预警

    private BigDecimal triggerHours;

    private String status; // PENDING-待处理 HANDLED-已处理

    private LocalDateTime handleTime;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String machineName;
}
