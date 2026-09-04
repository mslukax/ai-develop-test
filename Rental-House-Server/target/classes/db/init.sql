-- ============================================
-- 租房管理系统 数据库初始化 (MySQL 8.0+)
-- 模块1：用户与权限管理
-- ============================================

CREATE DATABASE IF NOT EXISTS rental_house DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;
USE rental_house;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 系统用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    nickname VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像',
    gender TINYINT DEFAULT 0 COMMENT '0未知 1男 2女',
    role_id BIGINT DEFAULT NULL COMMENT '角色ID',
    status TINYINT DEFAULT 1 COMMENT '0禁用 1启用',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    last_login_ip VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL, update_time DATETIME DEFAULT NULL,
    create_by VARCHAR(50) DEFAULT NULL, update_by VARCHAR(50) DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='系统用户';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    data_scope TINYINT DEFAULT 1 COMMENT '1全部 2本人',
    sort INT DEFAULT 0, status TINYINT DEFAULT 1,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL, update_time DATETIME DEFAULT NULL,
    create_by VARCHAR(50) DEFAULT NULL, update_by VARCHAR(50) DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id), UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='角色';

-- 菜单权限表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT NOT NULL AUTO_INCREMENT,
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    menu_type CHAR(1) DEFAULT 'M' COMMENT 'M目录 C菜单 F按钮',
    path VARCHAR(200) DEFAULT NULL COMMENT '路由',
    component VARCHAR(255) DEFAULT NULL COMMENT '组件路径',
    perms VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
    icon VARCHAR(100) DEFAULT NULL COMMENT '图标',
    sort INT DEFAULT 0, visible TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT NULL, update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='菜单权限';

-- 角色菜单关联
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    role_id BIGINT NOT NULL, menu_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, menu_id)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='角色菜单关联';

-- 字典类型
DROP TABLE IF EXISTS sys_dict_type;
CREATE TABLE sys_dict_type (
    id BIGINT NOT NULL AUTO_INCREMENT,
    dict_name VARCHAR(50) NOT NULL, dict_type VARCHAR(50) NOT NULL,
    status TINYINT DEFAULT 1, remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL, update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='字典类型';

-- 字典数据
DROP TABLE IF EXISTS sys_dict_data;
CREATE TABLE sys_dict_data (
    id BIGINT NOT NULL AUTO_INCREMENT,
    dict_type VARCHAR(50) NOT NULL, dict_label VARCHAR(100) NOT NULL,
    dict_value VARCHAR(100) NOT NULL, sort INT DEFAULT 0,
    css_class VARCHAR(100) DEFAULT NULL, status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT NULL, update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='字典数据';

-- 系统配置
DROP TABLE IF EXISTS sys_config;
CREATE TABLE sys_config (
    id BIGINT NOT NULL AUTO_INCREMENT,
    config_name VARCHAR(100) NOT NULL, config_key VARCHAR(100) NOT NULL,
    config_value VARCHAR(500) DEFAULT NULL,
    config_type VARCHAR(10) DEFAULT 'Y' COMMENT 'Y系统 N非系统',
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL, update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id), UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='系统配置';

-- 登录日志
DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) DEFAULT NULL, login_ip VARCHAR(50) DEFAULT NULL,
    login_location VARCHAR(100) DEFAULT NULL,
    browser VARCHAR(255) DEFAULT NULL, os VARCHAR(100) DEFAULT NULL,
    status TINYINT DEFAULT 1 COMMENT '0失败 1成功',
    msg VARCHAR(255) DEFAULT NULL, login_time DATETIME DEFAULT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='登录日志';

-- 操作日志
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(100) DEFAULT NULL, method VARCHAR(200) DEFAULT NULL,
    oper_user VARCHAR(50) DEFAULT NULL, oper_url VARCHAR(255) DEFAULT NULL,
    oper_ip VARCHAR(50) DEFAULT NULL, oper_param TEXT DEFAULT NULL,
    status VARCHAR(10) DEFAULT '成功', error_msg VARCHAR(500) DEFAULT NULL,
    cost_time BIGINT DEFAULT 0, oper_time DATETIME DEFAULT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='操作日志';

-- 系统公告
DROP TABLE IF EXISTS sys_notice;
CREATE TABLE sys_notice (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL, content TEXT,
    notice_type TINYINT DEFAULT 1 COMMENT '1通知 2公告',
    status TINYINT DEFAULT 1,
    create_by VARCHAR(50) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL, update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE=InnoDB CHARSET=utf8mb4 COMMENT='系统公告';



CREATE TABLE IF NOT EXISTS biz_building (
                                            id BIGINT NOT NULL AUTO_INCREMENT,
                                            name VARCHAR(100) NOT NULL COMMENT 'building name',
    address VARCHAR(255) DEFAULT NULL,
    floors INT DEFAULT 0,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
      deleted TINYINT DEFAULT 0,
      PRIMARY KEY (id),
      KEY idx_building_deleted (deleted)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='rental building';

CREATE TABLE IF NOT EXISTS biz_room (
                                        id BIGINT NOT NULL AUTO_INCREMENT,
                                        room_no VARCHAR(50) NOT NULL,
    building_id BIGINT DEFAULT NULL,
    floor INT DEFAULT 0,
    layout VARCHAR(50) DEFAULT NULL,
    area DECIMAL(10,2) DEFAULT NULL,
    orientation VARCHAR(20) DEFAULT NULL,
    rent_price DECIMAL(12,2) DEFAULT NULL,
    status TINYINT DEFAULT 0 COMMENT '0 vacant, 1 rented, 2 cleaning, 3 repairing',
    facilities VARCHAR(500) DEFAULT NULL,
    images TEXT,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
      deleted TINYINT DEFAULT 0,
      PRIMARY KEY (id),
      KEY idx_room_building (building_id),
    KEY idx_room_status (status)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='rental room';

CREATE TABLE IF NOT EXISTS biz_tenant (
                                          id BIGINT NOT NULL AUTO_INCREMENT,
                                          name VARCHAR(50) NOT NULL,
    phone VARCHAR(20) DEFAULT NULL,
    id_card VARCHAR(50) DEFAULT NULL,
    gender TINYINT DEFAULT 0,
    occupation VARCHAR(100) DEFAULT NULL,
    emergency_contact VARCHAR(50) DEFAULT NULL,
    emergency_phone VARCHAR(20) DEFAULT NULL,
    id_card_img VARCHAR(500) DEFAULT NULL,
    status TINYINT DEFAULT 1 COMMENT '1 normal, 0 blacklist',
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_tenant_phone (phone),
    KEY idx_tenant_status (status)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='rental tenant';

CREATE TABLE IF NOT EXISTS biz_contract (
                                            id BIGINT NOT NULL AUTO_INCREMENT,
                                            contract_no VARCHAR(50) NOT NULL,
    tenant_id BIGINT DEFAULT NULL,
    room_id BIGINT DEFAULT NULL,
    start_date DATE DEFAULT NULL,
    end_date DATE DEFAULT NULL,
    monthly_rent DECIMAL(12,2) DEFAULT NULL,
    deposit DECIMAL(12,2) DEFAULT NULL,
    pay_type TINYINT DEFAULT 1 COMMENT '1 monthly, 2 quarterly, 3 half-year, 4 yearly',
    status TINYINT DEFAULT 1 COMMENT '1 active, 2 expired, 3 terminated, 4 archived',
    sign_img VARCHAR(500) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_contract_no (contract_no),
    KEY idx_contract_tenant (tenant_id),
    KEY idx_contract_room (room_id),
    KEY idx_contract_status (status)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='rental contract';

CREATE TABLE IF NOT EXISTS biz_bill (
                                        id BIGINT NOT NULL AUTO_INCREMENT,
                                        bill_no VARCHAR(50) NOT NULL,
    contract_id BIGINT DEFAULT NULL,
    tenant_id BIGINT DEFAULT NULL,
    room_id BIGINT DEFAULT NULL,
    bill_period VARCHAR(20) DEFAULT NULL,
    amount DECIMAL(12,2) DEFAULT NULL,
    paid_amount DECIMAL(12,2) DEFAULT 0,
    bill_type TINYINT DEFAULT 1 COMMENT '1 rent, 2 utility, 3 property, 4 misc, 5 deposit',
    due_date DATE DEFAULT NULL,
    status TINYINT DEFAULT 0 COMMENT '0 unpaid, 1 partial, 2 paid, 3 overdue',
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_bill_no (bill_no),
    KEY idx_bill_contract (contract_id),
    KEY idx_bill_tenant (tenant_id),
    KEY idx_bill_status_period (status, bill_period)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='rental bill';

CREATE TABLE IF NOT EXISTS biz_payment (
                                           id BIGINT NOT NULL AUTO_INCREMENT,
                                           bill_id BIGINT DEFAULT NULL,
                                           amount DECIMAL(12,2) DEFAULT NULL,
    pay_type TINYINT DEFAULT 1 COMMENT '1 cash, 2 wechat, 3 alipay, 4 bank, 5 public account',
    pay_time DATETIME DEFAULT NULL,
    collector VARCHAR(50) DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_payment_bill (bill_id),
    KEY idx_payment_time (pay_time)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='payment record';

CREATE TABLE IF NOT EXISTS biz_fee (
                                       id BIGINT NOT NULL AUTO_INCREMENT,
                                       room_id BIGINT DEFAULT NULL,
                                       fee_type VARCHAR(50) DEFAULT NULL,
    period VARCHAR(20) DEFAULT NULL,
    amount DECIMAL(12,2) DEFAULT NULL,
    status TINYINT DEFAULT 0 COMMENT '0 unsettled, 1 settled',
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_fee_room (room_id),
    KEY idx_fee_type_period (fee_type, period)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='fee record';

CREATE TABLE IF NOT EXISTS biz_meter_reading (
                                                 id BIGINT NOT NULL AUTO_INCREMENT,
                                                 room_id BIGINT DEFAULT NULL,
                                                 meter_type TINYINT DEFAULT 1 COMMENT '1 water, 2 electric, 3 gas',
                                                 last_reading DECIMAL(12,2) DEFAULT 0,
    current_reading DECIMAL(12,2) DEFAULT 0,
    meter_threshold DECIMAL(12,2) DEFAULT NULL COMMENT 'meter rollover threshold',
    usage_amount DECIMAL(12,2) DEFAULT 0,
    unit_price DECIMAL(10,4) DEFAULT 0,
    amount DECIMAL(12,2) DEFAULT 0,
    period VARCHAR(20) DEFAULT NULL,
    reading_date DATE DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_meter_room (room_id),
    KEY idx_meter_period (period)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='meter reading';

CREATE TABLE IF NOT EXISTS biz_repair_work_order (
                                                     id BIGINT NOT NULL AUTO_INCREMENT,
                                                     work_order_no VARCHAR(50) NOT NULL,
    room_id BIGINT DEFAULT NULL,
    tenant_id BIGINT DEFAULT NULL,
    repair_type VARCHAR(100) DEFAULT NULL,
    priority TINYINT DEFAULT 2 COMMENT '1 low, 2 normal, 3 urgent',
    description VARCHAR(1000) DEFAULT NULL,
    handler VARCHAR(50) DEFAULT NULL,
    status TINYINT DEFAULT 0 COMMENT '0 pending, 1 processing, 2 finished, 3 cancelled',
    cost DECIMAL(12,2) DEFAULT 0,
    report_user VARCHAR(50) DEFAULT NULL,
    finish_time DATETIME DEFAULT NULL,
    remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_work_order_no (work_order_no),
    KEY idx_repair_status_room (status, room_id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='repair work order';

CREATE TABLE IF NOT EXISTS biz_notification (
                                                id BIGINT NOT NULL AUTO_INCREMENT,
                                                user_id BIGINT DEFAULT NULL,
                                                title VARCHAR(200) DEFAULT NULL,
    content TEXT,
    notify_type TINYINT DEFAULT 1 COMMENT '1 contract, 2 rent overdue, 3 meter, 4 system',
    biz_type VARCHAR(50) DEFAULT NULL,
    biz_id BIGINT DEFAULT NULL,
    is_read TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT NULL,
    deleted TINYINT DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_notification_user_read (user_id, is_read)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='system notification';

-- ========== 初始数据 ==========

INSERT INTO sys_role (role_name, role_code, data_scope, sort, status, create_time) VALUES
('系统管理员', 'admin', 1, 1, 1, NOW()),
('房东', 'landlord', 1, 2, 1, NOW()),
('管家', 'housekeeper', 2, 3, 1, NOW());

-- 密码均为 123456 (BCrypt)
INSERT INTO sys_user (username, password, nickname, phone, role_id, status, create_time) VALUES
('admin', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '超级管理员', '13800000000', 1, 1, NOW()),
('landlord', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '房东张先生', '13800000001', 2, 1, NOW()),
('keeper', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q.jeeGm/TEZyj15C', '管家小李', '13800000002', 3, 1, NOW());

INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible) VALUES
(1, 0, '工作台', 'C', '/dashboard', 'dashboard/index', NULL, 'Odometer', 1, 1),
(12, 0, '房源管理', 'M', '/house', NULL, NULL, 'OfficeBuilding', 2, 1),
(13, 12, '楼栋管理', 'C', '/house/building', 'house/building', 'system:house:building:list', 'OfficeBuilding', 1, 1),
(14, 12, '房间管理', 'C', '/house/room', 'house/room', 'system:house:room:list', 'Key', 2, 1),
(15, 0, '租客管理', 'C', '/tenant', 'tenant', 'system:tenant:list', 'User', 3, 1),
(16, 0, '合同管理', 'C', '/contract', 'contract', 'system:contract:list', 'Document', 4, 1),
(17, 0, '收租与账单管理', 'C', '/bill', 'bill', 'system:bill:list', 'Wallet', 6, 1),
(18, 0, '费用管理', 'C', '/fee', 'fee', 'system:fee:list', 'Coin', 5, 1),
(19, 0, '报修与工单管理', 'C', '/repair', 'repair', 'system:repair:list', 'Service', 7, 1),
(20, 0, '提醒与通知', 'C', '/notify', 'notify', 'system:notify:list', 'Bell', 8, 1),
(21, 0, '统计与报表', 'C', '/stats', 'stats', 'system:stats:list', 'DataAnalysis', 9, 1),
(2, 0, '系统管理', 'M', '/system', NULL, NULL, 'Setting', 10, 1),
(3, 2, '用户管理', 'C', '/system/user', 'system/user', 'system:user:list', 'UserFilled', 1, 1),
(4, 2, '角色管理', 'C', '/system/role', 'system/role', 'system:role:list', 'Avatar', 2, 1),
(5, 2, '菜单管理', 'C', '/system/menu', 'system/menu', 'system:menu:list', 'Menu', 3, 1),
(6, 2, '字典管理', 'C', '/system/dict', 'system/dict', 'system:dict:list', 'Collection', 4, 1),
(7, 2, '系统配置', 'C', '/system/config', 'system/config', 'system:config:list', 'Tools', 5, 1),
(8, 2, '通知公告', 'C', '/system/notice', 'system/notice', 'system:notice:list', 'ChatLineRound', 6, 1),
(9, 2, '日志管理', 'M', '/system/log', NULL, NULL, 'Document', 7, 1),
(10, 9, '登录日志', 'C', '/system/log/login', 'system/log/login', 'system:log:login', 'Monitor', 1, 1),
(11, 9, '操作日志', 'C', '/system/log/oper', 'system/log/oper', 'system:log:oper', 'EditPen', 2, 1);

INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),
(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20),(1,21),
(2,1),(2,2),(2,3),(2,4),(2,5),(2,6),(2,7),(2,8),(2,9),(2,10),(2,11),
(2,12),(2,13),(2,14),(2,15),(2,16),(2,17),(2,18),(2,19),(2,20),(2,21),
(3,1),(3,2),(3,3),(3,4),(3,5),(3,6),(3,7),(3,8),(3,9),(3,10),(3,11),
(3,12),(3,13),(3,14),(3,15),(3,16),(3,17),(3,18),(3,19),(3,20),(3,21);

INSERT INTO sys_dict_type (dict_name, dict_type, status, create_time) VALUES
('用户性别', 'sys_user_sex', 1, NOW()), ('通用状态', 'sys_normal_disable', 1, NOW());

INSERT INTO sys_dict_data (dict_type, dict_label, dict_value, sort, status, create_time) VALUES
('sys_user_sex','男','1',1,1,NOW()), ('sys_user_sex','女','2',2,1,NOW()), ('sys_user_sex','未知','0',3,1,NOW()),
('sys_normal_disable','正常','1',1,1,NOW()), ('sys_normal_disable','停用','0',2,1,NOW());

INSERT INTO sys_config (config_name, config_key, config_value, config_type, remark, create_time) VALUES
('默认密码', 'user.default.password', '123456', 'Y', '用户默认密码', NOW()),
('系统名称', 'system.title', '租房管理系统', 'Y', '系统名称', NOW()),
('合同到期提醒天数', 'contract.expire.remind', '30', 'Y', '提前多少天提醒', NOW());

INSERT INTO sys_notice (title, content, notice_type, status, create_by, create_time) VALUES
('系统上线通知', '欢迎使用租房管理系统！', 2, 1, 'admin', NOW());

UPDATE sys_config
SET config_value = '租房管理系统', update_time = NOW()
WHERE config_key = 'system.title' AND config_value = '出租屋管理系统';

UPDATE sys_notice
SET content = '欢迎使用租房管理系统！', update_time = NOW()
WHERE content = '欢迎使用出租屋管理系统！';


INSERT IGNORE INTO biz_building (name, address, floors, remark, create_time, update_time, deleted)
VALUES ('阳光花园1栋', '上海市浦东新区演示路88号', 18, '演示楼栋', NOW(), NOW(), 0);

INSERT IGNORE INTO biz_room (room_no, building_id, floor, layout, area, orientation, rent_price, status, facilities, remark, create_time, update_time, deleted)
SELECT '101', b.id, 1, '1室1厅', 50.00, '南', 3600.00, 1, '空调,WiFi,独卫', '演示房间', NOW(), NOW(), 0
FROM biz_building b
WHERE b.name = '阳光花园1栋'
  AND NOT EXISTS (SELECT 1 FROM biz_room r WHERE r.room_no = '101' AND r.building_id = b.id);

INSERT IGNORE INTO biz_room (room_no, building_id, floor, layout, area, orientation, rent_price, status, facilities, remark, create_time, update_time, deleted)
SELECT '102', b.id, 1, '2室1厅', 68.00, '南', 4200.00, 0, '空调,洗衣机,WiFi', '演示空置房', NOW(), NOW(), 0
FROM biz_building b
WHERE b.name = '阳光花园1栋'
  AND NOT EXISTS (SELECT 1 FROM biz_room r WHERE r.room_no = '102' AND r.building_id = b.id);

INSERT INTO biz_tenant (name, phone, id_card, gender, occupation, emergency_contact, emergency_phone, status, remark, create_time, update_time, deleted)
SELECT '张三', '13800001001', '310101199001011234', 1, '软件工程师', '李四', '13800001002', 1, '演示租客', NOW(), NOW(), 0
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM biz_tenant WHERE phone = '13800001001');

INSERT INTO biz_contract (contract_no, tenant_id, room_id, start_date, end_date, monthly_rent, deposit, pay_type, status, remark, create_time, update_time, deleted)
SELECT 'HT-DEMO-20260801', t.id, r.id, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 1 YEAR), 3600.00, 3600.00, 1, 1, '演示合同', NOW(), NOW(), 0
FROM biz_tenant t
         JOIN biz_room r ON r.room_no = '101'
WHERE t.phone = '13800001001'
  AND NOT EXISTS (SELECT 1 FROM biz_contract c WHERE c.contract_no = 'HT-DEMO-20260801');

INSERT INTO biz_bill (bill_no, contract_id, tenant_id, room_id, bill_period, amount, paid_amount, bill_type, due_date, status, remark, create_time, update_time, deleted)
SELECT 'ZD-DEMO-20260801', c.id, c.tenant_id, c.room_id, DATE_FORMAT(CURDATE(), '%Y-%m'), c.monthly_rent, 0, 1, DATE_ADD(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 1 MONTH), 0, '演示账单', NOW(), NOW(), 0
FROM biz_contract c
WHERE c.contract_no = 'HT-DEMO-20260801'
  AND NOT EXISTS (SELECT 1 FROM biz_bill b WHERE b.bill_no = 'ZD-DEMO-20260801');



SET FOREIGN_KEY_CHECKS = 1;
