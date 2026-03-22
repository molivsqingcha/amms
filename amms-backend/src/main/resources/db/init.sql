-- 创建数据库
CREATE DATABASE IF NOT EXISTS amms DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE amms;

-- 系统用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    username     VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password     VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
    real_name    VARCHAR(50)  COMMENT '真实姓名',
    phone        VARCHAR(20)  COMMENT '手机号',
    avatar       VARCHAR(2000) COMMENT '头像URL',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1-启用 0-禁用',
    create_time  DATETIME     COMMENT '创建时间',
    update_time  DATETIME     COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除:0-正常 1-删除'
) COMMENT='系统用户表';

-- 系统角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    role_code   VARCHAR(50)  NOT NULL UNIQUE COMMENT '角色编码',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    status      TINYINT      DEFAULT 1 COMMENT '状态:1-启用 0-禁用',
    is_system   TINYINT      DEFAULT 0 COMMENT '是否为系统内置角色:1-是 0-否',
    remark      VARCHAR(200) COMMENT '备注',
    create_time DATETIME     COMMENT '创建时间',
    update_time DATETIME     COMMENT '更新时间',
    deleted     TINYINT      DEFAULT 0 COMMENT '逻辑删除'
) COMMENT='系统角色表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常,1-删除)',
    KEY idx_user_id (user_id)
) COMMENT='用户角色关联表';

-- 系统消息表
CREATE TABLE IF NOT EXISTS sys_message (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    receiver_id BIGINT       NOT NULL COMMENT '接收者ID',
    title       VARCHAR(100) NOT NULL COMMENT '标题',
    content     TEXT         COMMENT '内容',
    is_read     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已读:0-未读 1-已读',
    rel_type    VARCHAR(50)  COMMENT '关联类型',
    rel_id      BIGINT       COMMENT '关联ID',
    create_time DATETIME     COMMENT '创建时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常,1-删除)',
    KEY idx_receiver_id (receiver_id)
) COMMENT='系统消息表';

-- 系统资源表（菜单、按钮、API）
CREATE TABLE IF NOT EXISTS sys_resource (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    parent_id   BIGINT       DEFAULT 0 COMMENT '父级ID',
    name        VARCHAR(50)  NOT NULL COMMENT '资源名称',
    code        VARCHAR(100) NOT NULL UNIQUE COMMENT '资源编码（唯一标识）',
    type        VARCHAR(20)  NOT NULL COMMENT '类型:MENU/BUTTON/API',
    path        VARCHAR(200) COMMENT '路由路径（前端）',
    component   VARCHAR(200) COMMENT '组件路径（前端）',
    icon        VARCHAR(50)  COMMENT '图标',
    sort        INT          DEFAULT 0 COMMENT '排序',
    status      TINYINT      DEFAULT 1 COMMENT '状态:1-启用 0-禁用',
    remark      VARCHAR(200) COMMENT '备注',
    create_time DATETIME     COMMENT '创建时间',
    update_time DATETIME     COMMENT '更新时间',
    deleted     TINYINT      DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_parent_id (parent_id),
    KEY idx_type_status (type, status)
) COMMENT='系统资源表';

-- 角色资源关联表
CREATE TABLE IF NOT EXISTS sys_role_resource (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    role_id     BIGINT NOT NULL COMMENT '角色ID',
    resource_id BIGINT NOT NULL COMMENT '资源ID',
    create_time DATETIME COMMENT '创建时间',
    deleted     TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常,1-删除)',
    UNIQUE KEY uk_role_resource (role_id, resource_id),
    KEY idx_role_id (role_id),
    KEY idx_resource_id (resource_id)
) COMMENT='角色资源关联表';

-- 系统字典表
CREATE TABLE IF NOT EXISTS amms_dict_item (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    dict_type   VARCHAR(50)   NOT NULL COMMENT '字典类型:MACHINE_TYPE/WORK_TYPE/PARTS_UNIT',
    item_value  VARCHAR(100)  NOT NULL COMMENT '字典值',
    sort        INT           NOT NULL DEFAULT 0 COMMENT '排序值',
    status      TINYINT       NOT NULL DEFAULT 1 COMMENT '状态:1-启用 0-停用',
    remark      VARCHAR(500)  COMMENT '备注',
    create_time DATETIME      COMMENT '创建时间',
    update_time DATETIME      COMMENT '更新时间',
    deleted     TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_dict_type_value_deleted (dict_type, item_value, deleted),
    KEY idx_dict_type_status (dict_type, status)
) COMMENT='系统字典项表';

-- 初始化字典项（农机类型、作业类型、配件单位）
INSERT IGNORE INTO amms_dict_item (dict_type, item_value, sort, status, remark, create_time, update_time, deleted) VALUES
('MACHINE_TYPE', '拖拉机', 10, 1, '', NOW(), NOW(), 0),
('MACHINE_TYPE', '收割机', 20, 1, '', NOW(), NOW(), 0),
('MACHINE_TYPE', '插秧机', 30, 1, '', NOW(), NOW(), 0),
('MACHINE_TYPE', '播种机', 40, 1, '', NOW(), NOW(), 0),
('MACHINE_TYPE', '其他',   50, 1, '', NOW(), NOW(), 0),
('WORK_TYPE',    '耕地',   10, 1, '', NOW(), NOW(), 0),
('WORK_TYPE',    '播种',   20, 1, '', NOW(), NOW(), 0),
('WORK_TYPE',    '插秧',   30, 1, '', NOW(), NOW(), 0),
('WORK_TYPE',    '收割',   40, 1, '', NOW(), NOW(), 0),
('WORK_TYPE',    '植保',   50, 1, '', NOW(), NOW(), 0),
('WORK_TYPE',    '其他',   60, 1, '', NOW(), NOW(), 0),
('PARTS_UNIT',   '个',     10, 1, '', NOW(), NOW(), 0),
('PARTS_UNIT',   '套',     20, 1, '', NOW(), NOW(), 0),
('PARTS_UNIT',   '件',     30, 1, '', NOW(), NOW(), 0),
('PARTS_UNIT',   '箱',     40, 1, '', NOW(), NOW(), 0),
('PARTS_UNIT',   '升',     50, 1, '', NOW(), NOW(), 0);
-- 农机表
CREATE TABLE IF NOT EXISTS amms_machine (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    machine_no         VARCHAR(20)    NOT NULL UNIQUE COMMENT '农机编号',
    machine_name       VARCHAR(100)   NOT NULL COMMENT '农机名称',
    machine_type       VARCHAR(50)    COMMENT '农机类型',
    brand              VARCHAR(50)    COMMENT '品牌',
    model              VARCHAR(50)    COMMENT '型号',
    purchase_date      DATE           COMMENT '购买日期',
    status             VARCHAR(20)    NOT NULL DEFAULT 'IDLE' COMMENT '状态:IDLE/WORKING/MAINTENANCE/SCRAPPED',
    operator_id        BIGINT         COMMENT '操作员ID',
    total_hours        DECIMAL(10, 2) DEFAULT 0 COMMENT '累计作业时长',
    maintain_threshold INT            DEFAULT 200 COMMENT '维护时长阈值',
    image_url          VARCHAR(500)   COMMENT '图片URL',
    scrap_reason       VARCHAR(500)   COMMENT '报废原因',
    remark             VARCHAR(500)   COMMENT '备注',
    create_time        DATETIME       COMMENT '创建时间',
    update_time        DATETIME       COMMENT '更新时间',
    deleted            TINYINT        NOT NULL DEFAULT 0 COMMENT '逻辑删除'
) COMMENT='农机信息表';

-- 预约表
CREATE TABLE IF NOT EXISTS amms_reservation (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    machine_id    BIGINT       NOT NULL COMMENT '农机ID',
    farmer_id     BIGINT       NOT NULL COMMENT '农户ID',
    work_type     VARCHAR(50)  COMMENT '作业类型',
    work_location VARCHAR(200) COMMENT '作业地点',
    start_time    DATETIME     NOT NULL COMMENT '预计开始时间',
    end_time      DATETIME     NOT NULL COMMENT '预计结束时间',
    status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态:PENDING/APPROVED/REJECTED/WORKING/COMPLETED',
    reject_reason VARCHAR(500) COMMENT '拒绝原因',
    remark        VARCHAR(500) COMMENT '备注',
    create_time   DATETIME     COMMENT '创建时间',
    update_time   DATETIME     COMMENT '更新时间',
    deleted       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_machine_id (machine_id),
    KEY idx_farmer_id (farmer_id)
) COMMENT='农机预约表';

-- 作业记录表
CREATE TABLE IF NOT EXISTS amms_work_record (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    reservation_id BIGINT         COMMENT '关联预约ID',
    machine_id     BIGINT         NOT NULL COMMENT '农机ID',
    operator_id    BIGINT         COMMENT '操作员ID',
    farmer_id      BIGINT         COMMENT '农户ID',
    actual_start   DATETIME       COMMENT '实际开始时间',
    actual_end     DATETIME       COMMENT '实际结束时间',
    work_hours     DECIMAL(10, 2) COMMENT '作业时长(小时)',
    work_area      DECIMAL(10, 2) COMMENT '作业面积(亩)',
    fuel_cost      DECIMAL(10, 2) COMMENT '燃油费',
    remark         VARCHAR(500)   COMMENT '备注',
    create_time    DATETIME       COMMENT '创建时间',
    deleted        TINYINT        NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常,1-删除)',
    KEY idx_machine_id (machine_id)
) COMMENT='作业记录表';

-- 维护预警表
CREATE TABLE IF NOT EXISTS amms_maintenance_alert (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    machine_id    BIGINT         NOT NULL COMMENT '农机ID',
    alert_type    VARCHAR(50)    NOT NULL DEFAULT 'HOUR_THRESHOLD' COMMENT '预警类型',
    trigger_hours DECIMAL(10, 2) COMMENT '触发时长',
    status        VARCHAR(20)    NOT NULL DEFAULT 'PENDING' COMMENT '状态:PENDING/HANDLED',
    handle_time   DATETIME       COMMENT '处理时间',
    remark        VARCHAR(500)   COMMENT '备注',
    create_time   DATETIME       COMMENT '创建时间',
    deleted       TINYINT        NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常,1-删除)',
    KEY idx_machine_id (machine_id)
) COMMENT='维护预警表';

-- 维修记录表
CREATE TABLE IF NOT EXISTS amms_repair_record (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    machine_id     BIGINT         NOT NULL COMMENT '农机ID',
    alert_id       BIGINT         COMMENT '关联预警ID',
    repair_time    DATETIME       COMMENT '维修时间',
    repair_content TEXT           COMMENT '维修内容',
    repair_cost    DECIMAL(10, 2) COMMENT '维修费用',
    repairer       VARCHAR(50)    COMMENT '维修人员',
    remark         VARCHAR(500)   COMMENT '备注',
    create_time    DATETIME       COMMENT '创建时间',
    deleted        TINYINT        NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常,1-删除)',
    KEY idx_machine_id (machine_id)
) COMMENT='维修记录表';

-- 配件表
CREATE TABLE IF NOT EXISTS amms_parts (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    parts_name  VARCHAR(100)   NOT NULL COMMENT '配件名称',
    spec        VARCHAR(100)   COMMENT '规格',
    stock       INT            NOT NULL DEFAULT 0 COMMENT '库存数量',
    unit        VARCHAR(20)    COMMENT '单位',
    unit_price  DECIMAL(10, 2) COMMENT '单价',
    remark      VARCHAR(500)   COMMENT '备注',
    create_time DATETIME       COMMENT '创建时间',
    update_time DATETIME       COMMENT '更新时间',
    deleted     TINYINT        NOT NULL DEFAULT 0 COMMENT '逻辑删除'
) COMMENT='配件表';

-- 配件操作日志表
CREATE TABLE IF NOT EXISTS amms_parts_log (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    parts_id    BIGINT      NOT NULL COMMENT '配件ID',
    op_type     VARCHAR(10) NOT NULL COMMENT '操作类型:IN-入库 OUT-出库',
    quantity    INT         NOT NULL COMMENT '数量',
    repair_id   BIGINT      COMMENT '关联维修记录ID',
    operator_id BIGINT      COMMENT '操作员ID',
    remark      VARCHAR(500) COMMENT '备注',
    create_time DATETIME    COMMENT '创建时间',
    deleted     TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除(0-正常,1-删除)',
    KEY idx_parts_id (parts_id)
) COMMENT='配件操作日志表';

-- 初始化角色数据（5角色体系）
INSERT IGNORE INTO sys_role (role_code, role_name, remark, status, is_system, create_time, update_time, deleted) VALUES
('ADMIN',         '系统管理员', '用户/角色管理、全局配置、日志查看', 1, 1, NOW(), NOW(), 0),
('ASSET_MANAGER', '农机管理员', '农机档案维护、状态更新、报废管理、维护计划、维修记录、配件库存', 1, 1, NOW(), NOW(), 0),
('DISPATCHER',    '调度员',     '预约受理、智能排程、调度看板、作业状态跟踪、通知发送', 1, 1, NOW(), NOW(), 0),
('OPERATOR',      '机手/操作员','查看任务/预约信息、填报作业记录、自己相关农机查询', 1, 1, NOW(), NOW(), 0),
('VIEWER',        '访客/只读',  '只读查询、报表浏览', 1, 1, NOW(), NOW(), 0);

-- 初始化演示账户（统一密码：admin123，BCrypt加密）
INSERT IGNORE INTO sys_user (username, password, real_name, phone, status, create_time, update_time, deleted) VALUES
('admin',        '$2a$10$kUcw4papnXBSzY7ONqPzV.fMncuI3LXV33qR0SN5uDAo9oET2KV6K', '系统管理员', '13800138000', 1, NOW(), NOW(), 0),
('asset_mgr',    '$2a$10$kUcw4papnXBSzY7ONqPzV.fMncuI3LXV33qR0SN5uDAo9oET2KV6K', '农机管理员', '13800138001', 1, NOW(), NOW(), 0),
('dispatcher01', '$2a$10$kUcw4papnXBSzY7ONqPzV.fMncuI3LXV33qR0SN5uDAo9oET2KV6K', '调度员张三', '13800138002', 1, NOW(), NOW(), 0),
('operator01',   '$2a$10$kUcw4papnXBSzY7ONqPzV.fMncuI3LXV33qR0SN5uDAo9oET2KV6K', '机手李四',   '13800138003', 1, NOW(), NOW(), 0),
('viewer01',     '$2a$10$kUcw4papnXBSzY7ONqPzV.fMncuI3LXV33qR0SN5uDAo9oET2KV6K', '访客王五',   '13800138004', 1, NOW(), NOW(), 0);

-- 绑定角色
INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username = 'admin'        AND r.role_code = 'ADMIN';
INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username = 'asset_mgr'    AND r.role_code = 'ASSET_MANAGER';
INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username = 'dispatcher01' AND r.role_code = 'DISPATCHER';
INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username = 'operator01'   AND r.role_code = 'OPERATOR';
INSERT IGNORE INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username = 'viewer01'     AND r.role_code = 'VIEWER';

-- ============================================================
-- 初始化菜单资源数据
-- 一级菜单 parent_id=0；子菜单 parent_id 引用父级
-- ============================================================
INSERT IGNORE INTO sys_resource (id, parent_id, name, code, type, path, component, icon, sort, status, remark, create_time, update_time, deleted) VALUES
-- 一级菜单
(1,  0, '首页概览', 'menu:dashboard',           'MENU', '/dashboard',          'dashboard/index',          'House',       10, 1, '所有角色可见', NOW(), NOW(), 0),
(2,  0, '农机管理', 'menu:machine',              'MENU', '/machine',            'machine/index',            'SetUp',       20, 1, '所有角色可见', NOW(), NOW(), 0),
(3,  0, '预约管理', 'menu:reservation',          'MENU', '',                    '',                         'Calendar',    30, 1, '子菜单容器',   NOW(), NOW(), 0),
(4,  0, '作业记录', 'menu:work-record',          'MENU', '/work-record',        'workRecord/index',         'Document',    40, 1, '所有角色可见', NOW(), NOW(), 0),
(5,  0, '维护管理', 'menu:maintenance',          'MENU', '',                    '',                         'Tools',       50, 1, '子菜单容器',   NOW(), NOW(), 0),
(6,  0, '配件库存', 'menu:parts',                'MENU', '/parts',              'parts/index',              'Box',         60, 1, 'ADMIN/农机管理员', NOW(), NOW(), 0),
(7,  0, '消息中心', 'menu:message',              'MENU', '/message',            'message/index',            'Message',     70, 1, '所有角色可见', NOW(), NOW(), 0),
(8,  0, '系统管理', 'menu:system',               'MENU', '',                    '',                         'Setting',     80, 1, '仅ADMIN',     NOW(), NOW(), 0),
(9,  0, '字典管理', 'menu:system:dicts',         'MENU', '/system/dicts',       'system/dict/index',        'Collection',  90, 1, 'ADMIN/农机管理员', NOW(), NOW(), 0),
-- 预约管理子菜单
(10, 3, '预约列表', 'menu:reservation:list',     'MENU', '/reservation',        'reservation/index',        'Calendar',            10, 1, '所有角色可见', NOW(), NOW(), 0),
(11, 3, '调度看板', 'menu:reservation:board',    'MENU', '/reservation/board',  'reservation/board',        'DataBoard',   20, 1, 'ADMIN/调度员', NOW(), NOW(), 0),
-- 维护管理子菜单
(12, 5, '维护预警', 'menu:maintenance:alerts',   'MENU', '/maintenance/alerts', 'maintenance/alerts',       'Warning',     10, 1, 'ADMIN/农机管理员/机手', NOW(), NOW(), 0),
(13, 5, '维修记录', 'menu:maintenance:repairs',  'MENU', '/maintenance/repairs','maintenance/repairs',      'Tools',       20, 1, 'ADMIN/农机管理员', NOW(), NOW(), 0),
-- 系统管理子菜单
(14, 8, '用户管理', 'menu:system:users',         'MENU', '/system/users',       'system/user/index',        'User',        10, 1, '仅ADMIN',     NOW(), NOW(), 0),
(15, 8, '角色管理', 'menu:system:roles',         'MENU', '/system/roles',       'system/role/index',        'Avatar',      20, 1, '仅ADMIN',     NOW(), NOW(), 0),
(16, 8, '资源管理', 'menu:system:resources',     'MENU', '/system/resources',   'system/resource/index',    'Menu',        30, 1, '仅ADMIN',     NOW(), NOW(), 0);

-- ============================================================
-- 初始化各角色的资源授权
-- ADMIN          : 全部菜单
-- ASSET_MANAGER  : 首页/农机/预约列表/作业记录/维护全部/配件/消息/字典
-- DISPATCHER     : 首页/农机/预约列表/调度看板/作业记录/消息
-- OPERATOR       : 首页/农机/预约列表/作业记录/维护预警/消息
-- VIEWER         : 首页/农机/预约列表/作业记录/消息
-- ============================================================

-- ADMIN：绑定全部资源
INSERT IGNORE INTO sys_role_resource (role_id, resource_id, create_time)
SELECT r.id, res.id, NOW()
FROM sys_role r, sys_resource res
WHERE r.role_code = 'ADMIN' AND res.deleted = 0;

-- ASSET_MANAGER：1,2,3,4,5,6,7,9,10,12,13
INSERT IGNORE INTO sys_role_resource (role_id, resource_id, create_time)
SELECT r.id, res.id, NOW()
FROM sys_role r, sys_resource res
WHERE r.role_code = 'ASSET_MANAGER'
  AND res.deleted = 0
  AND res.code IN (
    'menu:dashboard', 'menu:machine',
    'menu:reservation', 'menu:reservation:list',
    'menu:work-record',
    'menu:maintenance', 'menu:maintenance:alerts', 'menu:maintenance:repairs',
    'menu:parts', 'menu:message', 'menu:system:dicts'
  );

-- DISPATCHER：1,2,3,4,7,10,11
INSERT IGNORE INTO sys_role_resource (role_id, resource_id, create_time)
SELECT r.id, res.id, NOW()
FROM sys_role r, sys_resource res
WHERE r.role_code = 'DISPATCHER'
  AND res.deleted = 0
  AND res.code IN (
    'menu:dashboard', 'menu:machine',
    'menu:reservation', 'menu:reservation:list', 'menu:reservation:board',
    'menu:work-record', 'menu:message'
  );

-- OPERATOR：1,2,3,4,5,7,10,12
INSERT IGNORE INTO sys_role_resource (role_id, resource_id, create_time)
SELECT r.id, res.id, NOW()
FROM sys_role r, sys_resource res
WHERE r.role_code = 'OPERATOR'
  AND res.deleted = 0
  AND res.code IN (
    'menu:dashboard', 'menu:machine',
    'menu:reservation', 'menu:reservation:list',
    'menu:work-record',
    'menu:maintenance', 'menu:maintenance:alerts',
    'menu:message'
  );

-- VIEWER：1,2,3,4,7,10
INSERT IGNORE INTO sys_role_resource (role_id, resource_id, create_time)
SELECT r.id, res.id, NOW()
FROM sys_role r, sys_resource res
WHERE r.role_code = 'VIEWER'
  AND res.deleted = 0
  AND res.code IN (
    'menu:dashboard', 'menu:machine',
    'menu:reservation', 'menu:reservation:list',
    'menu:work-record', 'menu:message'
  );
