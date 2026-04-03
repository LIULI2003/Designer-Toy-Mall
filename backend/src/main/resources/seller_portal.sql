USE toymall;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for seller_users (商家用户表 - 用于商家端登录)
-- ----------------------------
DROP TABLE IF EXISTS `seller_users`;
CREATE TABLE `seller_users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商家用户ID',
  `seller_id` bigint NOT NULL COMMENT '关联商家ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_seller_id` (`seller_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家用户表';

-- ----------------------------
-- Insert default seller users (password: seller123)
-- ----------------------------
INSERT INTO `seller_users` (`seller_id`, `username`, `password`, `nickname`, `status`) VALUES
(1, 'popmart_admin', '$2a$10$EixlY9n/Z5HX9xkKX0QY7OpaGUX7RzNz6yU3fqEYqJ3L5pEQF4Luy', 'POP MART管理员', 1),
(2, 'dimoo_admin', '$2a$10$EixlY9n/Z5HX9xkKX0QY7OpaGUX7RzNz6yU3fqEYqJ3L5pEQF4Luy', 'DIMOO管理员', 1),
(3, 'gundam_admin', '$2a$10$EixlY9n/Z5HX9xkKX0QY7OpaGUX7RzNz6yU3fqEYqJ3L5pEQF4Luy', '高达管理员', 1),
(4, 'halo_admin', '$2a$10$EixlY9n/Z5HX9xkKX0QY7OpaGUX7RzNz6yU3fqEYqJ3L5pEQF4Luy', 'Halo管理员', 1),
(5, 'wmodel_admin', '$2a$10$EixlY9n/Z5HX9xkKX0QY7OpaGUX7RzNz6yU3fqEYqJ3L5pEQF4Luy', 'W高达管理员', 1);

SET FOREIGN_KEY_CHECKS = 1;