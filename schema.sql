CREATE DATABASE IF NOT EXISTS chat_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE chat_db;

DROP TABLE IF EXISTS `message`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户唯一标识',
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名（登录账号）',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    `nickname` VARCHAR(50) NOT NULL COMMENT '用户昵称（显示用）',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `online_status` TINYINT DEFAULT 0 COMMENT '在线状态（0=离线，1=在线）',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_username` (`username`),
    INDEX `idx_online_status` (`online_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE `message` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '消息唯一标识',
    `from_user_id` INT NOT NULL COMMENT '发送者用户ID',
    `to_user_id` INT DEFAULT NULL COMMENT '接收者用户ID（NULL=群聊）',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `message_type` TINYINT NOT NULL COMMENT '消息类型（1=群聊，2=私聊）',
    `send_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    INDEX `idx_from_user_id` (`from_user_id`),
    INDEX `idx_to_user_id` (`to_user_id`),
    INDEX `idx_message_type` (`message_type`),
    INDEX `idx_send_time` (`send_time`),
    FOREIGN KEY (`from_user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`to_user_id`) REFERENCES `user`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天消息表';

INSERT INTO `user` (`username`, `password`, `nickname`, `online_status`) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '管理员', 0);
