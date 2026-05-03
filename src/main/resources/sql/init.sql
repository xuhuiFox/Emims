-- =============================================
-- 环境监测管理系统 (EMIMS) 初始化SQL
-- 需要在 application.yml 中指定目标数据库
-- =============================================

-- =============================================
-- 1. 系统管理模块
-- =============================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL,
    role_code VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200),
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '角色表';

-- 菜单权限表
CREATE TABLE IF NOT EXISTS sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT 0,
    menu_name VARCHAR(50) NOT NULL,
    menu_type CHAR(1) COMMENT 'M目录 C菜单 F按钮',
    path VARCHAR(200),
    component VARCHAR(255),
    perms VARCHAR(100),
    icon VARCHAR(100),
    sort_order INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '菜单权限表';

-- 用户角色关联
CREATE TABLE IF NOT EXISTS sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id)
) COMMENT '用户角色关联';

-- 角色菜单关联
CREATE TABLE IF NOT EXISTS sys_role_menu (
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
) COMMENT '角色菜单关联';

-- 数据字典类型
CREATE TABLE IF NOT EXISTS sys_dict_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_name VARCHAR(100) NOT NULL,
    dict_code VARCHAR(100) NOT NULL UNIQUE,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '字典类型';

-- 数据字典数据
CREATE TABLE IF NOT EXISTS sys_dict_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_code VARCHAR(100) NOT NULL,
    dict_label VARCHAR(100) NOT NULL,
    dict_value VARCHAR(100) NOT NULL,
    sort_order INT DEFAULT 0,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '字典数据';

-- =============================================
-- 2. 基础数据模块
-- =============================================

-- 客户/委托单位
CREATE TABLE IF NOT EXISTS base_customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    customer_code VARCHAR(50) UNIQUE,
    contact_person VARCHAR(50),
    contact_phone VARCHAR(20),
    address VARCHAR(255),
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '客户表';

-- 监测点位
CREATE TABLE IF NOT EXISTS base_monitoring_point (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    point_name VARCHAR(100) NOT NULL,
    point_code VARCHAR(50) UNIQUE,
    point_type VARCHAR(20) COMMENT '废水/废气/噪声/土壤/地下水',
    address VARCHAR(255),
    longitude DECIMAL(10,7),
    latitude DECIMAL(10,7),
    customer_id BIGINT,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '监测点位表';

-- 监测项目（污染物）
CREATE TABLE IF NOT EXISTS base_monitoring_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    item_code VARCHAR(50) UNIQUE,
    item_type VARCHAR(20) COMMENT '废水/废气/噪声/土壤',
    unit VARCHAR(20) COMMENT '计量单位',
    analysis_method VARCHAR(200) COMMENT '分析方法',
    detection_limit DECIMAL(10,6) COMMENT '检出限',
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '监测项目表';

-- 标准限值
CREATE TABLE IF NOT EXISTS base_standard (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    standard_name VARCHAR(200) NOT NULL,
    standard_code VARCHAR(50) UNIQUE,
    standard_type VARCHAR(20),
    publish_date DATE,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '标准限值表';

-- 标准-项目关联
CREATE TABLE IF NOT EXISTS base_standard_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    standard_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    limit_value DECIMAL(10,4),
    limit_type VARCHAR(20) COMMENT '上限/下限/范围',
    remark VARCHAR(200),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '标准项目关联表';

-- =============================================
-- 3. 采样管理模块
-- =============================================

-- 采样任务
CREATE TABLE IF NOT EXISTS sample_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_no VARCHAR(50) NOT NULL UNIQUE COMMENT '任务编号',
    task_name VARCHAR(200),
    customer_id BIGINT COMMENT '委托单位',
    task_type VARCHAR(20) COMMENT '例行监测/委托监测/验收监测',
    sampling_date DATE COMMENT '采样日期',
    samplers VARCHAR(200) COMMENT '采样人员',
    task_status VARCHAR(20) DEFAULT 'DRAFT' COMMENT 'DRAFT/ASSIGNED/SAMPLING/COMPLETED',
    remark VARCHAR(500),
    create_by BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '采样任务表';

-- 任务-点位关联
CREATE TABLE IF NOT EXISTS sample_task_point (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    point_id BIGINT NOT NULL,
    sort_order INT DEFAULT 0
) COMMENT '任务点位关联表';

-- 样品登记
CREATE TABLE IF NOT EXISTS sample_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sample_code VARCHAR(50) NOT NULL UNIQUE COMMENT '样品编号',
    task_id BIGINT COMMENT '所属任务',
    point_id BIGINT COMMENT '采样点位',
    sample_name VARCHAR(200) COMMENT '样品名称',
    sample_type VARCHAR(50) COMMENT '废水/废气/土壤等',
    sampling_date DATETIME COMMENT '采样时间',
    weather_condition VARCHAR(50) COMMENT '天气状况',
    container_type VARCHAR(50) COMMENT '容器类型',
    preservative VARCHAR(100) COMMENT '保存剂',
    sample_status VARCHAR(20) DEFAULT 'COLLECTED' COMMENT 'COLLECTED/RECEIVED/TESTING/DONE',
    collector VARCHAR(50) COMMENT '采样人',
    receiver VARCHAR(50) COMMENT '接样人',
    receive_date DATETIME COMMENT '接样时间',
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '样品登记表';

-- 样品流转
CREATE TABLE IF NOT EXISTS sample_transfer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sample_id BIGINT NOT NULL,
    from_user VARCHAR(50) COMMENT '移交人',
    to_user VARCHAR(50) COMMENT '接收人',
    transfer_time DATETIME COMMENT '移交时间',
    transfer_status VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/CONFIRMED',
    confirm_time DATETIME COMMENT '确认时间',
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '样品流转表';

-- =============================================
-- 4. 实验室分析模块
-- =============================================

-- 检测结果
CREATE TABLE IF NOT EXISTS lab_test_result (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sample_id BIGINT NOT NULL COMMENT '关联样品',
    item_id BIGINT NOT NULL COMMENT '监测项目',
    test_value DECIMAL(12,6) COMMENT '检测值',
    unit VARCHAR(20) COMMENT '单位',
    analysis_method VARCHAR(200) COMMENT '分析方法',
    instrument_id BIGINT COMMENT '使用仪器',
    analyst VARCHAR(50) COMMENT '分析人员',
    analysis_date DATE COMMENT '分析日期',
    result_status VARCHAR(20) DEFAULT 'DRAFT' COMMENT 'DRAFT/SUBMITTED/REVIEWED/APPROVED',
    reviewer VARCHAR(50) COMMENT '审核人',
    review_date DATE COMMENT '审核日期',
    review_opinion VARCHAR(500) COMMENT '审核意见',
    is_qualified TINYINT COMMENT '是否达标',
    standard_id BIGINT COMMENT '判定标准',
    limit_value DECIMAL(12,6) COMMENT '标准限值',
    remark VARCHAR(500),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '检测结果表';

-- 质控记录
CREATE TABLE IF NOT EXISTS lab_quality_control (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    qc_type VARCHAR(30) COMMENT '平行样/加标回收/标准样品/空白',
    batch_no VARCHAR(50) COMMENT '批号',
    sample_id BIGINT COMMENT '关联样品',
    item_id BIGINT COMMENT '监测项目',
    qc_value DECIMAL(12,6) COMMENT '质控测定值',
    standard_value DECIMAL(12,6) COMMENT '标准值',
    recovery_rate DECIMAL(8,4) COMMENT '回收率(%)',
    is_qualified TINYINT COMMENT '是否合格',
    analyst VARCHAR(50),
    test_date DATE,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '质控记录表';

-- 监测报告
CREATE TABLE IF NOT EXISTS lab_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    report_no VARCHAR(50) NOT NULL UNIQUE COMMENT '报告编号',
    task_id BIGINT COMMENT '关联任务',
    customer_id BIGINT COMMENT '委托单位',
    report_type VARCHAR(30) COMMENT '监测报告/验收报告/比对报告',
    report_status VARCHAR(20) DEFAULT 'DRAFT' COMMENT 'DRAFT/REVIEWING/APPROVED/ISSUED',
    compiler VARCHAR(50) COMMENT '编制人',
    compile_date DATE COMMENT '编制日期',
    reviewer VARCHAR(50) COMMENT '审核人',
    review_date DATE,
    approver VARCHAR(50) COMMENT '签发人',
    approve_date DATE,
    report_content TEXT COMMENT '报告内容JSON',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) COMMENT '监测报告表';

-- =============================================
-- 5. 数据库迁移（兼容已存在的表）
-- =============================================

-- 确保 base_standard_item 包含 BaseEntity 字段
SET @schema = (SELECT DATABASE());
SET @exist_create_time = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'base_standard_item' AND COLUMN_NAME = 'create_time');
SET @sql_create_time = IF(@exist_create_time = 0, 'ALTER TABLE base_standard_item ADD COLUMN create_time DATETIME DEFAULT CURRENT_TIMESTAMP', 'SELECT 1');
PREPARE stmt FROM @sql_create_time;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @exist_update_time = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'base_standard_item' AND COLUMN_NAME = 'update_time');
SET @sql_update_time = IF(@exist_update_time = 0, 'ALTER TABLE base_standard_item ADD COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP', 'SELECT 1');
PREPARE stmt FROM @sql_update_time;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @exist_deleted = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'base_standard_item' AND COLUMN_NAME = 'deleted');
SET @sql_deleted = IF(@exist_deleted = 0, 'ALTER TABLE base_standard_item ADD COLUMN deleted TINYINT DEFAULT 0', 'SELECT 1');
PREPARE stmt FROM @sql_deleted;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加标准项目关联表索引
SET @exist_idx_standard = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'base_standard_item' AND INDEX_NAME = 'idx_standard_id');
SET @sql_idx_standard = IF(@exist_idx_standard = 0, 'CREATE INDEX idx_standard_id ON base_standard_item(standard_id)', 'SELECT 1');
PREPARE stmt FROM @sql_idx_standard;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @exist_idx_item = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @schema AND TABLE_NAME = 'base_standard_item' AND INDEX_NAME = 'idx_item_id');
SET @sql_idx_item = IF(@exist_idx_item = 0, 'CREATE INDEX idx_item_id ON base_standard_item(item_id)', 'SELECT 1');
PREPARE stmt FROM @sql_idx_item;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- =============================================
-- 6. 初始数据
-- =============================================

-- 管理员用户通过 DataInitializer 自动创建，密码: admin123

-- 角色
INSERT IGNORE INTO sys_role (id, role_name, role_code, description, status) VALUES
(1, '超级管理员', 'ADMIN', '系统所有权限', 1),
(2, '采样员', 'SAMPLER', '负责现场采样', 1),
(3, '分析员', 'ANALYST', '负责实验室分析', 1),
(4, '审核员', 'REVIEWER', '负责数据审核', 1);

-- 用户角色关联
INSERT IGNORE INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 菜单
INSERT IGNORE INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, icon, sort_order, status) VALUES
-- 一级菜单
(1, 0, '系统管理', 'M', '/system', NULL, 'Setting', 100, 1),
(2, 0, '基础数据', 'M', '/base', NULL, 'Document', 200, 1),
(3, 0, '采样管理', 'M', '/sample', NULL, 'Filter', 300, 1),
(4, 0, '实验室分析', 'M', '/lab', NULL, 'DataAnalysis', 400, 1),
-- 系统管理子菜单
(11, 1, '用户管理', 'C', '/system/user', 'system/user/index', 'User', 1, 1),
(12, 1, '角色管理', 'C', '/system/role', 'system/role/index', 'Avatar', 2, 1),
(13, 1, '菜单管理', 'C', '/system/menu', 'system/menu/index', 'Menu', 3, 1),
(14, 1, '数据字典', 'C', '/system/dict', 'system/dict/index', 'Collection', 4, 1),
-- 基础数据子菜单
(21, 2, '客户管理', 'C', '/base/customer', 'base/customer/index', 'OfficeBuilding', 1, 1),
(22, 2, '监测点位', 'C', '/base/point', 'base/point/index', 'Location', 2, 1),
(23, 2, '监测项目', 'C', '/base/item', 'base/item/index', 'Grid', 3, 1),
(24, 2, '标准限值', 'C', '/base/standard', 'base/standard/index', 'Notebook', 4, 1),
-- 采样管理子菜单
(31, 3, '采样任务', 'C', '/sample/task', 'sample/task/index', 'List', 1, 1),
(32, 3, '样品登记', 'C', '/sample/record', 'sample/record/index', 'Stamp', 2, 1),
(33, 3, '样品流转', 'C', '/sample/transfer', 'sample/transfer/index', 'Refresh', 3, 1),
-- 实验室分析子菜单
(41, 4, '检测结果', 'C', '/lab/result', 'lab/result/index', 'Edit', 1, 1),
(42, 4, '质控记录', 'C', '/lab/qc', 'lab/qc/index', 'Checked', 2, 1),
(43, 4, '报告管理', 'C', '/lab/report', 'lab/report/index', 'Files', 3, 1);

-- 管理员角色分配所有菜单
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- 采样员角色菜单
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(2, 3), (2, 31), (2, 32), (2, 33);

-- 分析员角色菜单
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(3, 4), (3, 41), (3, 42);

-- 审核员角色菜单
INSERT IGNORE INTO sys_role_menu (role_id, menu_id) VALUES
(4, 4), (4, 41), (4, 42), (4, 43);

-- 数据字典类型
INSERT IGNORE INTO sys_dict_type (id, dict_name, dict_code) VALUES
(1, '任务状态', 'task_status'),
(2, '样品状态', 'sample_status'),
(3, '样品类型', 'sample_type'),
(4, '监测点位类型', 'point_type'),
(5, '质控类型', 'qc_type'),
(6, '报告状态', 'report_status');

-- 数据字典数据
INSERT IGNORE INTO sys_dict_data (dict_code, dict_label, dict_value, sort_order) VALUES
('task_status', '草稿', 'DRAFT', 1),
('task_status', '已派发', 'ASSIGNED', 2),
('task_status', '采样中', 'SAMPLING', 3),
('task_status', '已完成', 'COMPLETED', 4),
('sample_status', '已采集', 'COLLECTED', 1),
('sample_status', '已接收', 'RECEIVED', 2),
('sample_status', '检测中', 'TESTING', 3),
('sample_status', '已完成', 'DONE', 4),
('sample_type', '废水', 'WASTE_WATER', 1),
('sample_type', '废气', 'WASTE_GAS', 2),
('sample_type', '噪声', 'NOISE', 3),
('sample_type', '土壤', 'SOIL', 4),
('sample_type', '地下水', 'GROUND_WATER', 5),
('point_type', '废水', 'WASTE_WATER', 1),
('point_type', '废气', 'WASTE_GAS', 2),
('point_type', '噪声', 'NOISE', 3),
('point_type', '土壤', 'SOIL', 4),
('point_type', '地下水', 'GROUND_WATER', 5),
('qc_type', '平行样', 'PARALLEL', 1),
('qc_type', '加标回收', 'SPIKE_RECOVERY', 2),
('qc_type', '标准样品', 'STANDARD_SAMPLE', 3),
('qc_type', '空白', 'BLANK', 4),
('report_status', '草稿', 'DRAFT', 1),
('report_status', '审核中', 'REVIEWING', 2),
('report_status', '已批准', 'APPROVED', 3),
('report_status', '已签发', 'ISSUED', 4);
