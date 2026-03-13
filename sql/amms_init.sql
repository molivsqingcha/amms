-- =============================================
-- 农机管理服务系统 数据库初始化脚本
-- 数据库：MySQL 8.0
-- =============================================

CREATE DATABASE IF NOT EXISTS amms DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE amms;

-- =============================================
-- 系统用户表
-- =============================================
CREATE TABLE sys_user (
    id          BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username    VARCHAR(50)     NOT NULL COMMENT '用户名',
    password    VARCHAR(100)    NOT NULL COMMENT '密码（BCrypt加密）',
    real_name   VARCHAR(50)     NULL     COMMENT '真实姓名',
    phone       VARCHAR(20)     NULL     COMMENT '手机号',
    avatar      VARCHAR(255)    NULL     COMMENT '头像URL',
    status      TINYINT         NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-正常 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- =============================================
-- 角色表
-- =============================================
CREATE TABLE sys_role (
    id          BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    role_code   VARCHAR(50)     NOT NULL COMMENT '角色编码：ADMIN / OPERATOR / FARMER',
    role_name   VARCHAR(50)     NOT NULL COMMENT '角色名称',
    remark      VARCHAR(200)    NULL     COMMENT '备注',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- =============================================
-- 用户角色关联表
-- =============================================
CREATE TABLE sys_user_role (
    id      BIGINT  NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT  NOT NULL COMMENT '用户ID',
    role_id BIGINT  NOT NULL COMMENT '角色ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- =============================================
-- 站内消息表
-- =============================================
CREATE TABLE sys_message (
    id          BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    receiver_id BIGINT          NOT NULL COMMENT '接收人用户ID',
    title       VARCHAR(100)    NOT NULL COMMENT '消息标题',
    content     VARCHAR(500)    NOT NULL COMMENT '消息内容',
    is_read     TINYINT         NOT NULL DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
    rel_type    VARCHAR(50)     NULL     COMMENT '关联业务类型：RESERVATION / MAINTENANCE',
    rel_id      BIGINT          NULL     COMMENT '关联业务ID',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_receiver (receiver_id),
    INDEX idx_is_read (receiver_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息表';

-- =============================================
-- 农机档案表
-- =============================================
CREATE TABLE amms_machine (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    machine_no      VARCHAR(50)     NOT NULL COMMENT '农机编号',
    machine_name    VARCHAR(100)    NOT NULL COMMENT '农机名称',
    machine_type    VARCHAR(50)     NOT NULL COMMENT '农机类型（拖拉机/收割机/播种机等）',
    brand           VARCHAR(50)     NULL     COMMENT '品牌',
    model           VARCHAR(50)     NULL     COMMENT '型号',
    purchase_date   DATE            NULL     COMMENT '购买日期',
    status          VARCHAR(20)     NOT NULL DEFAULT 'IDLE' COMMENT '状态：IDLE-空闲 IN_USE-使用中 REPAIRING-维修中 SCRAPPED-已报废',
    operator_id     BIGINT          NULL     COMMENT '负责农机手用户ID',
    total_hours     DECIMAL(10,1)   NOT NULL DEFAULT 0.0 COMMENT '累计作业时长（小时）',
    maintain_threshold INT          NOT NULL DEFAULT 200 COMMENT '保养阈值（小时）',
    image_url       VARCHAR(255)    NULL     COMMENT '农机图片URL（MinIO）',
    scrap_reason    VARCHAR(500)    NULL     COMMENT '报废原因',
    remark          VARCHAR(500)    NULL     COMMENT '备注',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_machine_no (machine_no),
    INDEX idx_status (status),
    INDEX idx_operator (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农机档案表';

-- =============================================
-- 预约申请表
-- =============================================
CREATE TABLE amms_reservation (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    machine_id      BIGINT          NOT NULL COMMENT '农机ID',
    farmer_id       BIGINT          NOT NULL COMMENT '申请农户用户ID',
    work_type       VARCHAR(50)     NOT NULL COMMENT '作业类型（耕地/播种/收割/喷药等）',
    work_location   VARCHAR(200)    NOT NULL COMMENT '作业地点',
    start_time      DATETIME        NOT NULL COMMENT '期望开始时间',
    end_time        DATETIME        NOT NULL COMMENT '期望结束时间',
    status          VARCHAR(20)     NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING-待审批 APPROVED-已通过 REJECTED-已拒绝 COMPLETED-已完成',
    reject_reason   VARCHAR(500)    NULL     COMMENT '拒绝原因',
    remark          VARCHAR(500)    NULL     COMMENT '申请备注',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    INDEX idx_machine (machine_id),
    INDEX idx_farmer (farmer_id),
    INDEX idx_status (status),
    INDEX idx_time_range (machine_id, start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约申请表';

-- =============================================
-- 作业记录表
-- =============================================
CREATE TABLE amms_work_record (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    reservation_id  BIGINT          NOT NULL COMMENT '关联预约ID',
    machine_id      BIGINT          NOT NULL COMMENT '农机ID',
    operator_id     BIGINT          NOT NULL COMMENT '农机手用户ID',
    farmer_id       BIGINT          NOT NULL COMMENT '农户用户ID',
    actual_start    DATETIME        NOT NULL COMMENT '实际开始时间',
    actual_end      DATETIME        NOT NULL COMMENT '实际结束时间',
    work_hours      DECIMAL(10,1)   NOT NULL COMMENT '实际作业时长（小时）',
    work_area       DECIMAL(10,2)   NULL     COMMENT '作业面积（亩）',
    fuel_cost       DECIMAL(10,2)   NULL     COMMENT '燃油消耗（升）',
    remark          VARCHAR(500)    NULL     COMMENT '备注',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_machine (machine_id),
    INDEX idx_operator (operator_id),
    INDEX idx_reservation (reservation_id),
    INDEX idx_actual_start (actual_start)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业记录表';

-- =============================================
-- 维护预警记录表
-- =============================================
CREATE TABLE amms_maintenance_alert (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    machine_id      BIGINT          NOT NULL COMMENT '农机ID',
    alert_type      VARCHAR(50)     NOT NULL DEFAULT 'HOUR_THRESHOLD' COMMENT '预警类型：HOUR_THRESHOLD-时长阈值',
    trigger_hours   DECIMAL(10,1)   NOT NULL COMMENT '触发时的累计时长',
    status          VARCHAR(20)     NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING-待处理 HANDLED-已处理',
    handle_time     DATETIME        NULL     COMMENT '处理时间',
    remark          VARCHAR(500)    NULL     COMMENT '备注',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_machine (machine_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维护预警记录表';

-- =============================================
-- 维修记录表
-- =============================================
CREATE TABLE amms_repair_record (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    machine_id      BIGINT          NOT NULL COMMENT '农机ID',
    alert_id        BIGINT          NULL     COMMENT '关联预警ID（可为空，支持主动维修）',
    repair_time     DATETIME        NOT NULL COMMENT '维修时间',
    repair_content  VARCHAR(500)    NOT NULL COMMENT '维修内容',
    repair_cost     DECIMAL(10,2)   NULL     COMMENT '维修费用（元）',
    repairer        VARCHAR(50)     NULL     COMMENT '维修人员',
    remark          VARCHAR(500)    NULL     COMMENT '备注',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_machine (machine_id),
    INDEX idx_alert (alert_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修记录表';

-- =============================================
-- 配件库存表
-- =============================================
CREATE TABLE amms_parts (
    id          BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    parts_name  VARCHAR(100)    NOT NULL COMMENT '配件名称',
    spec        VARCHAR(100)    NULL     COMMENT '规格型号',
    stock       INT             NOT NULL DEFAULT 0 COMMENT '库存数量',
    unit        VARCHAR(20)     NULL     COMMENT '单位（个/套/米等）',
    unit_price  DECIMAL(10,2)   NULL     COMMENT '单价（元）',
    remark      VARCHAR(200)    NULL     COMMENT '备注',
    create_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配件库存表';

-- =============================================
-- 配件出入库记录表
-- =============================================
CREATE TABLE amms_parts_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    parts_id        BIGINT          NOT NULL COMMENT '配件ID',
    op_type         VARCHAR(10)     NOT NULL COMMENT '操作类型：IN-入库 OUT-出库',
    quantity        INT             NOT NULL COMMENT '数量',
    repair_id       BIGINT          NULL     COMMENT '关联维修记录ID（出库时关联）',
    operator_id     BIGINT          NOT NULL COMMENT '操作人用户ID',
    remark          VARCHAR(200)    NULL     COMMENT '备注',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_parts (parts_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配件出入库记录表';

-- =============================================
-- 初始化数据
-- =============================================

-- 初始化角色
INSERT INTO sys_role (role_code, role_name, remark) VALUES
('ADMIN',    '管理员',   '系统管理员，拥有全部权限'),
('OPERATOR', '农机手',   '负责操作农机、上报作业记录'),
('FARMER',   '农户',     '发起预约申请，查看作业记录');

-- 初始化管理员账号（密码：admin123，BCrypt加密）
INSERT INTO sys_user (username, password, real_name, phone, status) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', '13800000000', 1);

-- 为admin分配管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);
