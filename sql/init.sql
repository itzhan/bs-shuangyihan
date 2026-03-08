-- ============================================
-- 环保志愿活动管理系统 - 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS eco_volunteer DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE eco_volunteer;

SET NAMES utf8mb4;
SET CHARACTER_SET_CLIENT = utf8mb4;
SET CHARACTER_SET_RESULTS = utf8mb4;
SET CHARACTER_SET_CONNECTION = utf8mb4;

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名/登录账号',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    nickname VARCHAR(50) NOT NULL COMMENT '昵称/真实姓名',
    avatar VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
    phone VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    email VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0=未知, 1=男, 2=女',
    role TINYINT NOT NULL DEFAULT 1 COMMENT '角色: 0=管理员, 1=志愿者',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0=禁用, 1=正常',
    introduction VARCHAR(500) DEFAULT NULL COMMENT '个人简介',
    total_hours DECIMAL(10,1) DEFAULT 0.0 COMMENT '累计志愿时长(小时)',
    activity_count INT DEFAULT 0 COMMENT '参与活动次数',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_username (username),
    KEY idx_role (role),
    KEY idx_status (status),
    KEY idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ----------------------------
-- 活动分类表
-- ----------------------------
DROP TABLE IF EXISTS activity_category;
CREATE TABLE activity_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
    icon VARCHAR(100) DEFAULT NULL COMMENT '分类图标',
    sort_order INT DEFAULT 0 COMMENT '排序序号',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0=禁用, 1=正常',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='活动分类表';

-- ----------------------------
-- 活动表
-- ----------------------------
DROP TABLE IF EXISTS activity;
CREATE TABLE activity (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(100) NOT NULL COMMENT '活动标题',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    description TEXT COMMENT '活动描述',
    cover_image VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
    location VARCHAR(255) NOT NULL COMMENT '活动地点',
    start_time DATETIME NOT NULL COMMENT '活动开始时间',
    end_time DATETIME NOT NULL COMMENT '活动结束时间',
    registration_deadline DATETIME NOT NULL COMMENT '报名截止时间',
    max_participants INT NOT NULL DEFAULT 50 COMMENT '最大参与人数',
    current_participants INT NOT NULL DEFAULT 0 COMMENT '当前报名人数',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0=草稿, 1=招募中, 2=进行中, 3=已完成, 4=已取消',
    organizer_id BIGINT NOT NULL COMMENT '组织者ID(管理员)',
    contact_phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    requirements VARCHAR(500) DEFAULT NULL COMMENT '参与要求',
    address_detail VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_category (category_id),
    KEY idx_status (status),
    KEY idx_organizer (organizer_id),
    KEY idx_start_time (start_time),
    KEY idx_registration_deadline (registration_deadline)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='活动表';

-- ----------------------------
-- 活动报名表
-- ----------------------------
DROP TABLE IF EXISTS activity_registration;
CREATE TABLE activity_registration (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '志愿者ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0=待审核, 1=已通过, 2=已拒绝, 3=已取消',
    remark VARCHAR(255) DEFAULT NULL COMMENT '报名备注',
    review_remark VARCHAR(255) DEFAULT NULL COMMENT '审核备注',
    reviewed_by BIGINT DEFAULT NULL COMMENT '审核人ID',
    reviewed_at DATETIME DEFAULT NULL COMMENT '审核时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    KEY idx_activity (activity_id),
    KEY idx_user (user_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='活动报名表';

-- ----------------------------
-- 活动签到表
-- ----------------------------
DROP TABLE IF EXISTS activity_checkin;
CREATE TABLE activity_checkin (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '志愿者ID',
    checkin_time DATETIME NOT NULL COMMENT '签到时间',
    checkout_time DATETIME DEFAULT NULL COMMENT '签退时间',
    duration_hours DECIMAL(5,1) DEFAULT 0.0 COMMENT '服务时长(小时)',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0=已签到, 1=已签退',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    KEY idx_activity (activity_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='活动签到表';

-- ----------------------------
-- 公告表
-- ----------------------------
DROP TABLE IF EXISTS announcement;
CREATE TABLE announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    title VARCHAR(100) NOT NULL COMMENT '公告标题',
    content TEXT NOT NULL COMMENT '公告内容',
    type TINYINT NOT NULL DEFAULT 0 COMMENT '类型: 0=系统公告, 1=活动通知',
    publisher_id BIGINT NOT NULL COMMENT '发布者ID',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0=草稿, 1=已发布',
    is_top TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶: 0=否, 1=是',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_type (type),
    KEY idx_status (status),
    KEY idx_is_top (is_top),
    KEY idx_publisher (publisher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='公告表';

-- ----------------------------
-- 活动反馈表
-- ----------------------------
DROP TABLE IF EXISTS feedback;
CREATE TABLE feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '志愿者ID',
    rating TINYINT NOT NULL COMMENT '评分(1-5)',
    content VARCHAR(1000) DEFAULT NULL COMMENT '反馈内容',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_activity_user (activity_id, user_id),
    KEY idx_activity (activity_id),
    KEY idx_user (user_id),
    KEY idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='活动反馈表';

-- ----------------------------
-- 志愿证书表
-- ----------------------------
DROP TABLE IF EXISTS volunteer_certificate;
CREATE TABLE volunteer_certificate (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '志愿者ID',
    title VARCHAR(100) NOT NULL COMMENT '证书标题',
    description VARCHAR(500) DEFAULT NULL COMMENT '证书描述',
    certificate_no VARCHAR(50) NOT NULL COMMENT '证书编号',
    issue_date DATE NOT NULL COMMENT '颁发日期',
    issuer_id BIGINT NOT NULL COMMENT '颁发人ID(管理员)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_certificate_no (certificate_no),
    KEY idx_user (user_id),
    KEY idx_issuer (issuer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='志愿证书表';
