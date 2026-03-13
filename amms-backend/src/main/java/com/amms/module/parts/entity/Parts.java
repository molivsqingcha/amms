package com.amms.module.parts.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("amms_parts")
public class Parts {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String partsName;

    private String spec;

    private Integer stock;

    private String unit;

    private BigDecimal unitPrice;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
