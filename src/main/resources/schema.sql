-- 用户表
CREATE TABLE IF NOT EXISTS `t_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户 ID（主键）',
  `username` varchar(50) NOT NULL COMMENT '用户名（登录账号）',
  `password` varchar(100) NOT NULL COMMENT '密码（BCrypt 加密存储）',
  `nickname` varchar(50) DEFAULT NULL COMMENT '用户昵称',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '用户状态：0-禁用，1-正常',
  `login_fail_count` int(11) DEFAULT '0' COMMENT '登录失败次数',
  `locked` tinyint(4) DEFAULT '0' COMMENT '用户锁定标志：0-未锁定，1-锁定',
  `lock_time` datetime DEFAULT NULL COMMENT '锁定时间',
  `is_first_login` tinyint(4) DEFAULT '1' COMMENT '是否首次登录：0-否，1-是（首次登录需要修改密码）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`) COMMENT '用户名唯一索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入测试数据（密码都是 123456，使用 BCrypt 加密）
-- 注意：BCrypt 每次加密结果不同，但验证时都能通过
INSERT INTO `t_user` (`username`, `password`, `nickname`, `email`, `phone`, `status`) 
VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lqkkO9QS3TzCjH3rS', '管理员', 'admin@example.com', '13800138000', 1),
('test', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lqkkO9QS3TzCjH3rS', '测试用户', 'test@example.com', '13900139000', 1);
