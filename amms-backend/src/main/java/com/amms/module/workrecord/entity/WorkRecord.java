package com.amms.module.workrecord.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("amms_work_record")
public class WorkRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reservationId;

    private Long machineId;

    private Long operatorId;

    private Long farmerId;

    private LocalDateTime actualStart;

    private LocalDateTime actualEnd;

    private BigDecimal workHours;

    private BigDecimal workArea;

    private BigDecimal fuelCost;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String machineName;
}
