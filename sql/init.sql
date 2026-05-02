-- 数据库初始化脚本
-- 数据库名: shouzu

-- 创建数据库
-- CREATE DATABASE IF NOT EXISTS shouzu DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 使用数据库
-- USE shouzu;

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    status INT DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(200) COMMENT '描述',
    status INT DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '角色表';

-- 菜单表
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    menu_type VARCHAR(20) COMMENT '菜单类型：directory目录, menu菜单, button按钮',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    perms VARCHAR(100) COMMENT '权限标识',
    icon VARCHAR(100) COMMENT '图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '菜单表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '用户角色关联表';

-- 角色菜单关联表
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '角色菜单关联表';

-- 租客表
DROP TABLE IF EXISTS tenant;
CREATE TABLE tenant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_name VARCHAR(50) NOT NULL COMMENT '租客姓名',
    gender INT COMMENT '性别 1:男 2:女',
    age INT COMMENT '年龄',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    id_card VARCHAR(20) COMMENT '身份证号',
    address VARCHAR(200) COMMENT '联系地址',
    remark VARCHAR(500) COMMENT '备注',
    status INT DEFAULT 1 COMMENT '状态 1:正常 0:禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '租客表';

-- 房子表
DROP TABLE IF EXISTS house;
CREATE TABLE house (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    community_name VARCHAR(100) NOT NULL COMMENT '小区名称',
    building_number VARCHAR(20) COMMENT '楼号',
    unit_number VARCHAR(20) COMMENT '单元号',
    room_number VARCHAR(20) NOT NULL COMMENT '房间号',
    rent_type INT NOT NULL COMMENT '出租类型 1:整租 2:合租',
    price DECIMAL(10,2) NOT NULL COMMENT '租金价格',
    rent_date DATE COMMENT '出租日期',
    charge_type INT NOT NULL COMMENT '收费类型 1:月付 2:季付 3:半年付 4:年付',
    house_status INT DEFAULT 0 COMMENT '房子状态 0:未租 1:已租',
    is_paid INT DEFAULT 0 COMMENT '是否已付 0:未付 1:已付',
    tenant_id BIGINT COMMENT '租客ID',
    area DECIMAL(10,2) COMMENT '面积',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '房子表';

-- 初始化数据

-- 初始化角色
INSERT INTO sys_role (role_name, role_code, description) VALUES ('超级管理员', 'admin', '系统超级管理员，拥有所有权限');
INSERT INTO sys_role (role_name, role_code, description) VALUES ('普通用户', 'user', '普通用户，拥有基本操作权限');

-- 初始化菜单
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, perms, icon, sort_order) VALUES 
(0, '系统管理', 'directory', '/system', '', '', 'setting', 1),
(0, '业务管理', 'directory', '/business', '', '', 'office-building', 2);

-- 系统管理子菜单
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, perms, icon, sort_order) VALUES 
(1, '用户管理', 'menu', '/system/user', 'system/user/index', 'system:user:list', 'user', 1),
(1, '角色管理', 'menu', '/system/role', 'system/role/index', 'system:role:list', 'peoples', 2),
(1, '菜单管理', 'menu', '/system/menu', 'system/menu/index', 'system:menu:list', 'tree-table', 3);

-- 业务管理子菜单
INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, perms, icon, sort_order) VALUES 
(2, '房子管理', 'menu', '/business/house', 'business/house/index', 'business:house:list', 'home-filled', 1),
(2, '租客管理', 'menu', '/business/tenant', 'business/tenant/index', 'business:tenant:list', 'user', 2);

-- 初始化用户 (密码: 123456)
INSERT INTO sys_user (username, password, real_name, phone, status) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '管理员', '13800138000', 1);

-- 给admin用户分配超级管理员角色
INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 给超级管理员角色分配所有菜单
INSERT INTO sys_role_menu (role_id, menu_id) 
SELECT 1, id FROM sys_menu;

-- 给普通用户角色分配业务管理菜单
INSERT INTO sys_role_menu (role_id, menu_id) 
SELECT 2, id FROM sys_menu WHERE parent_id = 2;
