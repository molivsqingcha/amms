package com.amms.module.parts.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("amms_parts_log")
public class PartsLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long partsId;

    private String opType; // IN-入库 OUT-出库

    private Integer quantity;

    private Long repairId;

    private Long operatorId;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
