-- QQwebchat 数据库初始化脚本
-- 创建数据库后执行此脚本

CREATE DATABASE IF NOT EXISTS qqwebchat DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE qqwebchat;

CREATE TABLE IF NOT EXISTS users (
    id          VARCHAR(64)  NOT NULL PRIMARY KEY COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(255) NOT NULL COMMENT 'BCrypt加密密码',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS friends (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    user_id     VARCHAR(64) NOT NULL COMMENT '发起方用户ID',
    friend_id   VARCHAR(64) NOT NULL COMMENT '接收方用户ID',
    status      VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/ACCEPTED/REJECTED',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_friend_id (friend_id),
    INDEX idx_status (status),
    UNIQUE KEY uk_user_friend (user_id, friend_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友关系表';

CREATE TABLE IF NOT EXISTS messages (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '消息ID',
    from_user_id VARCHAR(64)  NOT NULL COMMENT '发送者ID',
    to_user_id   VARCHAR(64)  NOT NULL COMMENT '接收者ID',
    content      TEXT         NOT NULL COMMENT '消息内容',
    msg_type     VARCHAR(20)  NOT NULL DEFAULT 'text' COMMENT '消息类型: text/image/file',
    delivered    TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否已送达: 0=未送达, 1=已送达',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    INDEX idx_from_user (from_user_id),
    INDEX idx_to_user (to_user_id),
    INDEX idx_to_delivered (to_user_id, delivered),
    INDEX idx_conversation (from_user_id, to_user_id, create_time DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';
