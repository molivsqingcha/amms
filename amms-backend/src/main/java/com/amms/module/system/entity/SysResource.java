package com.amms.module.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统资源实体
 * 对应表：sys_resource
 */
@Data
@TableName("sys_resource")
public class SysResource {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 父级ID
     */
    private Long parentId;

    /**
     * 资源名称
     */
    private String name;

    /**
     * 资源编码（唯一标识）
     */
    private String code;

    /**
     * 资源类型：MENU-菜单，BUTTON-按钮，API-接口
     */
    private String type;

    /**
     * 路由路径（前端）
     */
    private String path;

    /**
     * 组件路径（前端）
     */
    private String component;

    /**
     * 图标
     */
    private String icon;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态：1-启用，0-禁用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    /** 子资源列表（非数据库字段，用于树形结构返回） */
    @TableField(exist = false)
    private List<SysResource> children;
}