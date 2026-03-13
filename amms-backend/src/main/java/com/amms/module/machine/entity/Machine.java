package com.amms.module.machine.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("amms_machine")
public class Machine {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String machineNo;

    private String machineName;

    private String machineType;

    private String brand;

    private String model;

    private LocalDate purchaseDate;

    private String status; // IDLE-空闲 WORKING-作业中 MAINTENANCE-维修中 SCRAPPED-已报废

    private Long operatorId;

    private BigDecimal totalHours;

    private Integer maintainThreshold; // 维护阈值（小时）

    private String imageUrl;

    private String scrapReason;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
