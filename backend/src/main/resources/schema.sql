-- Designer Toy Mall Database
-- MySQL Database Schema

-- ----------------------------
-- Create database
-- ----------------------------
DROP DATABASE IF EXISTS toymall;
CREATE DATABASE toymall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE toymall;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `gender` tinyint DEFAULT 0 COMMENT '性别 0-未知 1-男 2-女',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ----------------------------
-- Table structure for admin_users
-- ----------------------------
DROP TABLE IF EXISTS `admin_users`;
CREATE TABLE `admin_users` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '管理员ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员用户表';

-- ----------------------------
-- Table structure for categories
-- ----------------------------
DROP TABLE IF EXISTS `categories`;
CREATE TABLE `categories` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) NOT NULL COMMENT '分类名称',
  `parent_id` bigint DEFAULT 0 COMMENT '父分类ID',
  `icon` varchar(255) DEFAULT NULL COMMENT '图标',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1-显示 0-隐藏',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类表';

-- ----------------------------
-- Table structure for sellers
-- ----------------------------
DROP TABLE IF EXISTS `sellers`;
CREATE TABLE `sellers` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商家ID',
  `seller_name` varchar(100) NOT NULL COMMENT '商家名称',
  `brand_name` varchar(100) DEFAULT NULL COMMENT '品牌名称',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `description` varchar(500) DEFAULT NULL COMMENT '商家描述',
  `logo` varchar(255) DEFAULT NULL COMMENT 'Logo',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1-正常 0-禁用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_brand_name` (`brand_name`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家表';

-- ----------------------------
-- Table structure for seller_messages
-- ----------------------------
DROP TABLE IF EXISTS `seller_messages`;
CREATE TABLE `seller_messages` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `seller_id` bigint NOT NULL COMMENT '商家ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  `sender_type` varchar(20) NOT NULL COMMENT '发送者类型: ADMIN-管理员, SELLER-商家, USER-用户',
  `content` text NOT NULL COMMENT '消息内容',
  `is_read` tinyint(1) DEFAULT 0 COMMENT '是否已读 0-未读 1-已读',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_seller_id` (`seller_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_sender_type` (`sender_type`),
  KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家消息表';

-- ----------------------------
-- Table structure for products
-- ----------------------------
DROP TABLE IF EXISTS `products`;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` varchar(200) NOT NULL COMMENT '商品名称',
  `description` text COMMENT '商品描述',
  `price` decimal(10,2) NOT NULL COMMENT '售价',
  `original_price` decimal(10,2) DEFAULT NULL COMMENT '原价',
  `stock` int DEFAULT 0 COMMENT '库存',
  `image` varchar(255) DEFAULT NULL COMMENT '主图',
  `images` text COMMENT '多图JSON',
  `category_id` bigint DEFAULT NULL COMMENT '分类ID',
  `is_hot` tinyint(1) DEFAULT 0 COMMENT '是否热销',
  `is_new` tinyint(1) DEFAULT 0 COMMENT '是否新品',
  `is_recommend` tinyint(1) DEFAULT 0 COMMENT '是否推荐',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1-上架 0-下架',
  `sales_count` int DEFAULT 0 COMMENT '销量',
  `brand` varchar(100) DEFAULT NULL COMMENT '品牌',
  `seller_id` bigint DEFAULT NULL COMMENT '商家ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_is_hot` (`is_hot`),
  KEY `idx_is_new` (`is_new`),
  KEY `idx_is_recommend` (`is_recommend`),
  KEY `idx_status` (`status`),
  KEY `idx_seller_id` (`seller_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- ----------------------------
-- Table structure for cart_items
-- ----------------------------
DROP TABLE IF EXISTS `cart_items`;
CREATE TABLE `cart_items` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '数量',
  `checked` tinyint(1) DEFAULT 1 COMMENT '是否选中',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_user_product` (`user_id`,`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- ----------------------------
-- Table structure for addresses
-- ----------------------------
DROP TABLE IF EXISTS `addresses`;
CREATE TABLE `addresses` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '地址ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `consignee` varchar(50) NOT NULL COMMENT '收货人',
  `phone` varchar(20) NOT NULL COMMENT '联系电话',
  `address` varchar(255) NOT NULL COMMENT '详细地址',
  `province` varchar(50) DEFAULT NULL COMMENT '省份',
  `city` varchar(50) DEFAULT NULL COMMENT '城市',
  `district` varchar(50) DEFAULT NULL COMMENT '区县',
  `township` varchar(100) DEFAULT NULL COMMENT '乡镇',
  `zip_code` varchar(10) DEFAULT NULL COMMENT '邮政编码',
  `is_default` tinyint(1) DEFAULT 0 COMMENT '是否默认',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收货地址表';

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额',
  `pay_amount` decimal(10,2) NOT NULL COMMENT '实付金额',
  `freight_amount` decimal(10,2) DEFAULT 0.00 COMMENT '运费',
  `coupon_amount` decimal(10,2) DEFAULT 0.00 COMMENT '优惠金额',
  `pay_type` varchar(20) DEFAULT NULL COMMENT '支付方式',
  `order_status` varchar(20) DEFAULT 'pending' COMMENT '订单状态',
  `pay_status` varchar(20) DEFAULT 'unpaid' COMMENT '支付状态',
  `consignee` varchar(50) DEFAULT NULL COMMENT '收货人',
  `consignee_phone` varchar(20) DEFAULT NULL COMMENT '收货人电话',
  `address` varchar(255) DEFAULT NULL COMMENT '收货地址',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `delivery_time` datetime DEFAULT NULL COMMENT '发货时间',
  `receive_time` datetime DEFAULT NULL COMMENT '收货时间',
  `tracking_no` varchar(100) DEFAULT NULL COMMENT '物流单号',
  `tracking_company` varchar(100) DEFAULT NULL COMMENT '物流公司',
  `warehouse_id` bigint DEFAULT NULL COMMENT '发货仓库ID',
  `warehouse_name` varchar(100) DEFAULT NULL COMMENT '发货仓库名称',
  `warehouse_address` varchar(255) DEFAULT NULL COMMENT '发货仓库地址',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_order_status` (`order_status`),
  KEY `idx_pay_status` (`pay_status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- ----------------------------
-- Table structure for order_items
-- ----------------------------
DROP TABLE IF EXISTS `order_items`;
CREATE TABLE `order_items` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单项ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `product_name` varchar(200) NOT NULL COMMENT '商品名称',
  `product_image` varchar(255) DEFAULT NULL COMMENT '商品图片',
  `quantity` int NOT NULL COMMENT '数量',
  `price` decimal(10,2) NOT NULL COMMENT '单价',
  `total_price` decimal(10,2) NOT NULL COMMENT '小计',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单项表';

-- ----------------------------
-- Table structure for favorites
-- ----------------------------
DROP TABLE IF EXISTS `favorites`;
CREATE TABLE `favorites` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`,`product_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- ----------------------------
-- Table structure for banners
-- ----------------------------
DROP TABLE IF EXISTS `banners`;
CREATE TABLE `banners` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '轮播图ID',
  `title` varchar(100) DEFAULT NULL COMMENT '标题',
  `image` varchar(255) NOT NULL COMMENT '图片地址',
  `link` varchar(255) DEFAULT NULL COMMENT '链接地址',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1-显示 0-隐藏',
  PRIMARY KEY (`id`),
  KEY `idx_sort_order` (`sort_order`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='轮播图表';

-- ----------------------------
-- Table structure for after_sales
-- ----------------------------
DROP TABLE IF EXISTS `after_sales`;
CREATE TABLE `after_sales` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '售后ID',
  `after_sales_no` varchar(50) NOT NULL COMMENT '售后单号',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `type` varchar(20) NOT NULL COMMENT '售后类型: refund-退款, return-退货, exchange-换货',
  `status` varchar(20) DEFAULT 'pending' COMMENT '售后状态',
  `amount` decimal(10,2) DEFAULT 0.00 COMMENT '退款金额',
  `reason` varchar(50) DEFAULT NULL COMMENT '退款原因',
  `description` text COMMENT '描述',
  `images` text COMMENT '图片JSON',
  `handle_remark` varchar(500) DEFAULT NULL COMMENT '处理备注',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_after_sales_no` (`after_sales_no`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='售后表';

-- ----------------------------
-- Table structure for warehouse_addresses
-- ----------------------------
DROP TABLE IF EXISTS `warehouse_addresses`;
CREATE TABLE `warehouse_addresses` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '仓库地址ID',
  `name` varchar(100) NOT NULL COMMENT '仓库名称（如：北京仓库）',
  `province` varchar(50) NOT NULL COMMENT '省份',
  `city` varchar(50) NOT NULL COMMENT '城市（省会城市）',
  `address` varchar(255) NOT NULL COMMENT '详细地址',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态 1-启用 0-禁用',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='仓库地址表';

-- ----------------------------
-- Table structure for seller_users（商家登录账号）
-- 说明：SellerUserService 在启动时（@PostConstruct）会读写这张表，
--       缺表会导致应用启动直接失败，所以必须随 schema 一起创建。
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
-- Table structure for seller_applications（商家入驻申请）
-- ----------------------------
DROP TABLE IF EXISTS `seller_applications`;
CREATE TABLE `seller_applications` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `username` varchar(100) DEFAULT NULL,
  `phone` varchar(50) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `seller_name` varchar(200) DEFAULT NULL,
  `brand_name` varchar(200) DEFAULT NULL,
  `logo` varchar(500) DEFAULT NULL,
  `business_license` varchar(500) DEFAULT NULL,
  `id_card` varchar(100) DEFAULT NULL,
  `status` varchar(20) DEFAULT NULL,
  `reject_reason` varchar(500) DEFAULT NULL,
  `created_at` datetime DEFAULT NULL,
  `updated_at` datetime DEFAULT NULL,
  `password` varchar(20) DEFAULT NULL COMMENT '密码',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家入驻申请表';

-- ----------------------------
-- Table structure for product_reviews（商品评价）
-- ----------------------------
DROP TABLE IF EXISTS `product_reviews`;
CREATE TABLE `product_reviews` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `seller_id` bigint DEFAULT NULL COMMENT '商家ID',
  `rating` int NOT NULL DEFAULT 5 COMMENT '评分 1-5',
  `content` text COMMENT '评价内容',
  `images` varchar(1000) DEFAULT NULL COMMENT '评价图片',
  `images_data` longtext COMMENT '评论图片Base64数据（JSON数组）',
  `reply_content` text COMMENT '商家回复内容',
  `is_show` tinyint(1) DEFAULT 1 COMMENT '是否展示',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_seller_id` (`seller_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品评价表';

-- ----------------------------
-- Table structure for order_trackings（订单物流轨迹）
-- ----------------------------
DROP TABLE IF EXISTS `order_trackings`;
CREATE TABLE `order_trackings` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '物流轨迹ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单号',
  `tracking_no` varchar(100) DEFAULT NULL COMMENT '物流单号',
  `status` varchar(50) DEFAULT NULL COMMENT '物流状态',
  `location` varchar(200) DEFAULT NULL COMMENT '位置',
  `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度',
  `description` varchar(500) DEFAULT NULL COMMENT '描述',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_order_no` (`order_no`),
  KEY `idx_tracking_no` (`tracking_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单物流轨迹表';

-- ----------------------------
-- Insert default warehouse addresses (省会城市)
-- ----------------------------
INSERT INTO `warehouse_addresses` (`name`, `province`, `city`, `address`, `contact_person`, `contact_phone`, `sort_order`, `status`) VALUES
('北京仓库', '北京市', '北京市', '北京市朝阳区建国路88号SOHO现代城', '张经理', '13800138001', 1, 1),
('上海仓库', '上海市', '上海市', '上海市浦东新区世纪大道1000号', '李经理', '13800138002', 2, 1),
('天津仓库', '天津市', '天津市', '天津市和平区南京路189号', '王经理', '13800138003', 3, 1),
('重庆仓库', '重庆市', '重庆市', '重庆市渝中区解放碑步行街88号', '刘经理', '13800138004', 4, 1),
('石家庄仓库', '河北省', '石家庄市', '石家庄市长安区中山东路322号', '赵经理', '13800138005', 5, 1),
('太原仓库', '山西省', '太原市', '太原市迎泽区迎泽大街180号', '孙经理', '13800138006', 6, 1),
('沈阳仓库', '辽宁省', '沈阳市', '沈阳市和平区和平南大街28号', '周经理', '13800138007', 7, 1),
('长春仓库', '吉林省', '长春市', '长春市朝阳区人民大街101号', '吴经理', '13800138008', 8, 1),
('哈尔滨仓库', '黑龙江省', '哈尔滨市', '哈尔滨市南岗区东大直街323号', '郑经理', '13800138009', 9, 1),
('南京仓库', '江苏省', '南京市', '南京市玄武区中山路18号', '钱经理', '13800138010', 10, 1),
('杭州仓库', '浙江省', '杭州市', '杭州市上城区延安路358号', '陈经理', '13800138011', 11, 1),
('合肥仓库', '安徽省', '合肥市', '合肥市庐阳区长江路369号', '褚经理', '13800138012', 12, 1),
('福州仓库', '福建省', '福州市', '福州市鼓楼区五四路100号', '卫经理', '13800138013', 13, 1),
('南昌仓库', '江西省', '南昌市', '南昌市东湖区八一大道266号', '蒋经理', '13800138014', 14, 1),
('济南仓库', '山东省', '济南市', '济南市历下区经十路123号', '沈经理', '13800138015', 15, 1),
('郑州仓库', '河南省', '郑州市', '郑州市金水区金水路106号', '韩经理', '13800138016', 16, 1),
('武汉仓库', '湖北省', '武汉市', '武汉市武昌区中北路1号', '杨经理', '13800138017', 17, 1),
('长沙仓库', '湖南省', '长沙市', '长沙市雨花区韶山中路1号', '朱经理', '13800138018', 18, 1),
('广州仓库', '广东省', '广州市', '广州市天河区天河路385号', '秦经理', '13800138019', 19, 1),
('成都仓库', '四川省', '成都市', '成都市锦江区人民南路二段1号', '尤经理', '13800138020', 20, 1),
('昆明仓库', '云南省', '昆明市', '昆明市五华区人民中路28号', '许经理', '13800138021', 21, 1),
('西安仓库', '陕西省', '西安市', '西安市新城区解放路1号', '何经理', '13800138022', 22, 1),
('兰州仓库', '甘肃省', '兰州市', '兰州市城关区东方红广场1号', '吕经理', '13800138023', 23, 1);

-- ----------------------------
-- Insert default admin user (password: admin123)
-- ----------------------------
INSERT INTO `admin_users` (`username`, `password`, `nickname`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 1);

-- ----------------------------
-- Insert default categories
-- ----------------------------
INSERT INTO `categories` (`name`, `parent_id`, `icon`, `sort_order`, `status`) VALUES
('手办模型', 0, NULL, 1, 1),
('盲盒', 0, NULL, 2, 1),
('积木', 0, NULL, 3, 1),
('玩偶公仔', 0, NULL, 4, 1),
('卡通衍生品', 0, NULL, 5, 1);

-- ----------------------------
-- Insert default sellers
-- ----------------------------
INSERT INTO `sellers` (`seller_name`, `brand_name`, `contact_person`, `contact_phone`, `contact_email`, `description`, `status`) VALUES
('泡泡玛特旗舰店', 'POP MART', '张经理', '13800138001', 'popmart@example.com', 'POP MART泡泡玛特官方旗舰店，专注潮玩手办盲盒', 1),
('DIMOO官方店', 'DIMOO', '李经理', '13800138002', 'dimoo@example.com', 'DIMOO官方授权店铺，限定款首发', 1),
('高达模型工坊', '高达', '王师傅', '13800138003', 'gundam@example.com', '专业高达模型销售，官方授权', 1),
('Halo工作室直营', 'Halo工作室', '刘总监', '13800138004', 'halo@example.com', '国风手办原创品牌，匠心之作', 1),
('W高达模型馆', 'W的高达模型', '陈老板', '13800138005', 'wmodel@example.com', 'W系列高达模型独家经销商', 1);

-- ----------------------------
-- Insert default banners
-- ----------------------------
INSERT INTO `banners` (`title`, `image`, `link`, `sort_order`, `status`) VALUES
('潮流盲盒精选', '/productimages/DIMOO 如果今天是初八系列 云层上跳舞 天鹅主题 潮玩手办.jpg', '/products?category=2', 1, 1),
('机甲模型特惠', '/productimages/[W的高达模型]白龙骑士机甲模型.jpg', '/products?category=5', 2, 1),
('国风手办系列', '/productimages/[Halo工作室]国风龙女手办.jpg', '/products?category=1', 3, 1);

-- ----------------------------
-- Insert default test user (password: user123)
-- ----------------------------
INSERT INTO `users` (`username`, `password`, `email`, `phone`, `nickname`, `status`) VALUES
('testuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'test@example.com', '13800138000', '测试用户', 1);

-- ----------------------------
-- Insert 99 Products
-- ----------------------------
INSERT INTO `products` (`name`, `description`, `price`, `original_price`, `stock`, `image`, `images`, `category_id`, `is_hot`, `is_new`, `is_recommend`, `status`, `sales_count`, `brand`, `seller_id`) VALUES
('DIMOO 如果今天是初八 云层上跳舞', 'DIMOO如果今天是初八系列云层上跳舞天鹅主题潮玩手办，梦幻云端场景，天鹅优雅造型，治愈系设计，适合收藏展示。', 78.00, 99.00, 350, '/productimages/DIMOO 如果今天是初八系列 云层上跳舞 天鹅主题 潮玩手办.jpg', '["/productimages/DIMOO 如果今天是初八系列 云层上跳舞 天鹅主题 潮玩手办.jpg"]', 2, 1, 1, 1, 1, 142, 'DIMOO', 2),
('DIMOO 如果今天是初八 想要晴天', 'DIMOO如果今天是初八系列想要晴天衣架云朵造型潮玩手办，创意衣架设计，云朵元素，清新可爱。', 78.00, 99.00, 340, '/productimages/DIMOO 如果今天是初八系列 想要晴天 衣架云朵造型 潮玩手办.jpg', '["/productimages/DIMOO 如果今天是初八系列 想要晴天 衣架云朵造型 潮玩手办.jpg"]', 2, 0, 1, 1, 1, 138, 'DIMOO', 2),
('DIMOO 如果今天是初八 睡大觉', 'DIMOO如果今天是初八系列睡大觉小狗抱枕治愈系潮玩手办，慵懒可爱，小狗抱枕设计，治愈满分。', 78.00, 99.00, 360, '/productimages/DIMOO 如果今天是初八系列 睡大觉 小狗抱枕 治愈系潮玩手办.jpg', '["/productimages/DIMOO 如果今天是初八系列 睡大觉 小狗抱枕 治愈系潮玩手办.jpg"]', 2, 1, 1, 1, 1, 175, 'DIMOO', 2),
('DIMOO 如果今天是初八 纽扣开花', 'DIMOO如果今天是初八系列纽扣开花遛气球鸭双款同框潮玩手办，两款设计趣味十足，创意无限。', 88.00, 119.00, 290, '/productimages/DIMOO 如果今天是初八系列 纽扣开花&遛气球鸭 双款同框 潮玩手办.jpg', '["/productimages/DIMOO 如果今天是初八系列 纽扣开花&遛气球鸭 双款同框 潮玩手办.jpg"]', 2, 0, 1, 1, 1, 118, 'DIMOO', 2),
('DIMOO 如果今天是初八 解锁时间', 'DIMOO如果今天是初八系列解锁时间时钟主题潮玩手办，时钟元素创意设计，时间主题独特新颖。', 78.00, 99.00, 330, '/productimages/DIMOO 如果今天是初八系列 解锁时间 时钟主题 潮玩手办.jpg', '["/productimages/DIMOO 如果今天是初八系列 解锁时间 时钟主题 潮玩手办.jpg"]', 2, 0, 1, 1, 1, 135, 'DIMOO', 2),
('DIMOO 限定时光系列 夏日青草地', 'DIMOO限定时光系列夏日青草地潮玩手办，带卡盒展示图，清新夏日主题，阳光草地氛围感强。', 98.00, 129.00, 260, '/productimages/DIMOO 限定时光系列 夏日青草地 潮玩手办 带卡盒展示图.jpg', '["/productimages/DIMOO 限定时光系列 夏日青草地 潮玩手办 带卡盒展示图.jpg"]', 2, 1, 1, 1, 1, 168, 'DIMOO', 2),
('DORA TNTSPACE 甜酷风 大娃', 'DORA TNTSPACE甜酷风大娃手办展示盒摆件，街头风格设计，潮流单品，个性十足。', 168.00, 228.00, 180, '/productimages/DORA TNTSPACE 甜酷风 大娃手办 展示盒摆件.jpg', '["/productimages/DORA TNTSPACE 甜酷风 大娃手办 展示盒摆件.jpg"]', 2, 1, 0, 1, 1, 108, 'DORA', 1),
('DORA TNTSPACE 粉豹毛绒 甜酷风', 'DORA TNTSPACE粉豹毛绒甜酷风潮玩毛绒挂件手办，豹纹元素野性美，粉嫩配色甜酷结合。', 88.00, 119.00, 350, '/productimages/DORA TNTSPACE 粉豹毛绒 甜酷风 潮玩毛绒挂件手办.jpg', '["/productimages/DORA TNTSPACE 粉豹毛绒 甜酷风 潮玩毛绒挂件手办.jpg"]', 2, 0, 1, 1, 1, 185, 'DORA', 1),
('DORA 限定时光系列 夏日青草地', 'DORA限定时光系列夏日青草地治愈系潮玩手办摆件，清新田园风，阳光草地氛围感强。', 88.00, 119.00, 280, '/productimages/DORA 限定时光系列 夏日青草地 治愈系 潮玩手办摆件.jpg', '["/productimages/DORA 限定时光系列 夏日青草地 治愈系 潮玩手办摆件.jpg"]', 2, 1, 1, 1, 1, 156, 'DORA', 1),
('HOU-HOUHOU TIDE PLAY 军绿武士', 'HOU-HOUHOU TIDE PLAY系列军绿武士双刀造型潮玩手办，3D建模设计图，武士风格酷感十足。', 78.00, 99.00, 350, '/productimages/HOU-HOUHOU TIDE PLAY系列 军绿武士 双刀造型 潮玩手办 3D建模设计图.jpg', '["/productimages/HOU-HOUHOU TIDE PLAY系列 军绿武士 双刀造型 潮玩手办 3D建模设计图.jpg"]', 2, 0, 1, 1, 1, 178, 'HOU-HOUHOU', 1),
('HOU-HOUHOU TIDE PLAY 沙色战术风', 'HOU-HOUHOU TIDE PLAY系列沙色战术风面罩步枪潮玩手办，3D建模设计图，特种部队风格。', 78.00, 99.00, 320, '/productimages/HOU-HOUHOU TIDE PLAY系列 沙色战术风 面罩步枪 潮玩手办 3D建模设计图.jpg', '["/productimages/HOU-HOUHOU TIDE PLAY系列 沙色战术风 面罩步枪 潮玩手办 3D建模设计图.jpg"]', 2, 0, 0, 1, 1, 162, 'HOU-HOUHOU', 1),
('HOU-HOUHOU TIDE PLAY 浅蓝运动服', 'HOU-HOUHOU TIDE PLAY系列浅蓝运动服炸发造型潮玩手办，3D建模设计图，时尚运动风。', 78.00, 99.00, 380, '/productimages/HOU-HOUHOU TIDE PLAY系列 浅蓝运动服 炸发造型 潮玩手办 3D建模设计图.jpg', '["/productimages/HOU-HOUHOU TIDE PLAY系列 浅蓝运动服 炸发造型 潮玩手办 3D建模设计图.jpg"]', 2, 0, 1, 1, 1, 195, 'HOU-HOUHOU', 1),
('HOU-HOUHOU TIDE PLAY 粉紫幽灵', 'HOU-HOUHOU TIDE PLAY系列粉紫幽灵溶解造型潮玩手办，3D建模设计图，梦幻幽灵主题。', 78.00, 99.00, 360, '/productimages/HOU-HOUHOU TIDE PLAY系列 粉紫幽灵 融解造型 潮玩手办 3D建模设计图.jpg', '["/productimages/HOU-HOUHOU TIDE PLAY系列 粉紫幽灵 融解造型 潮玩手办 3D建模设计图.jpg"]', 2, 1, 0, 1, 1, 188, 'HOU-HOUHOU', 1),
('HOU-HOUHOU TIDE PLAY 粉紫骷髅', 'HOU-HOUHOU TIDE PLAY系列粉紫骷髅休闲卫衣潮玩手办3D建模图，骷髅图案可爱风格。', 78.00, 99.00, 330, '/productimages/HOU-HOUHOU TIDE PLAY系列 粉紫骷髅 休闲卫衣 潮玩手办3D建模图.jpg', '["/productimages/HOU-HOUHOU TIDE PLAY系列 粉紫骷髅 休闲卫衣 潮玩手办3D建模图.jpg"]', 2, 0, 0, 1, 1, 168, 'HOU-HOUHOU', 1),
('HOU-HOUHOU TIDE PLAY 青蓝章鱼帽', 'HOU-HOUHOU TIDE PLAY系列青蓝章鱼帽武器造型潮玩手办3D建模图，创意章鱼帽设计。', 78.00, 99.00, 310, '/productimages/HOU-HOUHOU TIDE PLAY系列 青蓝章鱼帽 武器造型 潮玩手办3D建模图.jpg', '["/productimages/HOU-HOUHOU TIDE PLAY系列 青蓝章鱼帽 武器造型 潮玩手办3D建模图.jpg"]', 2, 0, 1, 1, 1, 155, 'HOU-HOUHOU', 1),
('HOU-HOUHOU TIDE PLAY 骷髅背包', 'HOU-HOUHOU TIDE PLAY系列骷髅背包白帽潮玩手办，3D建模设计图，骷髅元素搭配白色帽子。', 78.00, 99.00, 420, '/productimages/HOU-HOUHOU TIDE PLAY系列 骷髅背包 白帽潮玩手办 3D建模设计图.jpg', '["/productimages/HOU-HOUHOU TIDE PLAY系列 骷髅背包 白帽潮玩手办 3D建模设计图.jpg"]', 2, 1, 0, 1, 1, 225, 'HOU-HOUHOU', 1),
('HOU-HOUHOU TIDE PLAY 黑灰骷髅', 'HOU-HOUHOU TIDE PLAY系列黑灰骷髅斗篷火焰潮玩手办，3D建模设计图，暗黑火焰风格。', 78.00, 99.00, 340, '/productimages/HOU-HOUHOU TIDE PLAY系列 黑灰骷髅 斗篷火焰 潮玩手办 3D建模设计图.jpg', '["/productimages/HOU-HOUHOU TIDE PLAY系列 黑灰骷髅 斗篷火焰 潮玩手办 3D建模设计图.jpg"]', 2, 0, 1, 1, 1, 172, 'HOU-HOUHOU', 1),
('HOU-HOUHOU TIDE PLAY 黑粉骷髅', 'HOU-HOUHOU TIDE PLAY系列黑粉骷髅赛博斗篷潮玩手办3D建模图，赛博朋克风格设计。', 78.00, 99.00, 300, '/productimages/HOU-HOUHOU TIDE PLAY系列 黑粉骷髅 赛博斗篷 潮玩手办3D建模图.jpg', '["/productimages/HOU-HOUHOU TIDE PLAY系列 黑粉骷髅 赛博斗篷 潮玩手办3D建模图.jpg"]', 2, 0, 1, 1, 1, 148, 'HOU-HOUHOU', 1),
('Inner Monologue 依赖 抱猫', 'Inner Monologue心灵独白系列依赖抱猫造型潮玩盲盒手办，温馨抱猫设计，可爱治愈。', 58.00, 79.00, 480, '/productimages/Inner Monologue心灵独白系列 依赖 抱猫造型 潮玩盲盒手办.jpg', '["/productimages/Inner Monologue心灵独白系列 依赖 抱猫造型 潮玩盲盒手办.jpg"]', 2, 0, 1, 1, 1, 258, 'Inner Monologue', 1),
('Inner Monologue 双面 纸箱猫', 'Inner Monologue心灵独白系列双面纸箱猫造型潮玩盲盒手办，创意纸箱设计，两面不同表情。', 58.00, 79.00, 420, '/productimages/Inner Monologue心灵独白系列 双面 纸箱猫造型 潮玩盲盒手办.jpg', '["/productimages/Inner Monologue心灵独白系列 双面 纸箱猫造型 潮玩盲盒手办.jpg"]', 2, 0, 1, 1, 1, 225, 'Inner Monologue', 1),
('Inner Monologue 幻想 粉系甜酷风', 'Inner Monologue心灵独白系列幻想粉系甜酷风潮玩盲盒手办，心理独白主题，幻想风格。', 58.00, 79.00, 520, '/productimages/Inner Monologue心灵独白系列 幻想 粉系甜酷风 潮玩盲盒手办.jpg', '["/productimages/Inner Monologue心灵独白系列 幻想 粉系甜酷风 潮玩盲盒手办.jpg"]', 2, 1, 1, 1, 1, 285, 'Inner Monologue', 1),
('KIMMON 灰蓝虎斑猫', 'KIMMON奇梦生物灰蓝虎斑猫毛绒潮玩挂件艺术涂鸦风，街头艺术风格，时尚潮流。', 78.00, 99.00, 320, '/productimages/KIMMON奇梦生物 灰蓝虎斑猫 毛绒潮玩挂件 艺术涂鸦风.jpg', '["/productimages/KIMMON奇梦生物 灰蓝虎斑猫 毛绒潮玩挂件 艺术涂鸦风.jpg"]', 2, 0, 1, 1, 1, 165, 'KIMMON', 1),
('KUDOLL 傲娇小狼', 'KUDOLL银灰色傲娇小狼毛绒玩偶仿真动物公仔摆件，柔软毛绒，傲娇表情可爱。', 128.00, 178.00, 180, '/productimages/KUDOLL 银灰色 傲娇小狼 毛绒玩偶 仿真动物公仔摆件.jpg', '["/productimages/KUDOLL 银灰色 傲娇小狼 毛绒玩偶 仿真动物公仔摆件.jpg"]', 4, 0, 1, 1, 1, 98, 'KUDOLL', 1),
('MAN曼恩 重型拖头卡车', 'MAN曼恩白灰配色重型拖头卡车科技机械组拼装积木模型，仿真卡车爱好者首选。', 428.00, 588.00, 88, '/productimages/MAN曼恩 白灰配色 重型拖头卡车 科技机械组 拼装积木模型.jpg', '["/productimages/MAN曼恩 白灰配色 重型拖头卡车 科技机械组 拼装积木模型.jpg"]', 3, 1, 0, 1, 1, 65, 'MAN曼恩', 1),
('PLANET CULTURE 幸运星', 'PLANET CULTURE幸运星毛绒潮玩手办，星星元素闪耀，幸运主题设计，梦幻可爱。', 88.00, 118.00, 310, '/productimages/PLANET CULTURE 幸运星 毛绒潮玩手办.jpg', '["/productimages/PLANET CULTURE 幸运星 毛绒潮玩手办.jpg"]', 2, 0, 1, 1, 1, 158, 'PLANET CULTURE', 1),
('PLANET CULTURE 生日主题', 'PLANET CULTURE生日主题毛绒潮玩手办，庆祝生日氛围，礼物盒设计感，温馨祝福。', 88.00, 118.00, 320, '/productimages/PLANET CULTURE 生日主题 毛绒潮玩手办.jpg', '["/productimages/PLANET CULTURE 生日主题 毛绒潮玩手办.jpg"]', 2, 0, 1, 1, 1, 165, 'PLANET CULTURE', 1),
('POP MART ZSIGA 仙人掌', 'POP MART ZSIGA系列仙人掌盆栽倒立造型潮玩盲盒手办，创意仙人掌设计，绿植主题。', 68.00, 89.00, 520, '/productimages/POP MART ZSIGA系列 仙人掌盆栽 倒立造型 潮玩盲盒手办.jpg', '["/productimages/POP MART ZSIGA系列 仙人掌盆栽 倒立造型 潮玩盲盒手办.jpg"]', 2, 0, 1, 1, 1, 288, 'POP MART', 1),
('POP MART ZSIGA 小熊抱头', 'POP MART ZSIGA系列小熊抱头造型治愈系潮玩盲盒手办，POP MART出品必属精品。', 68.00, 89.00, 580, '/productimages/POP MART ZSIGA系列 小熊抱头造型 治愈系潮玩盲盒手办.jpg', '["/productimages/POP MART ZSIGA系列 小熊抱头造型 治愈系潮玩盲盒手办.jpg"]', 2, 1, 1, 1, 1, 325, 'POP MART', 1),
('SKULLPANDA 六翼天使', 'SKULLPANDA六翼天使黑银镶钻大娃手办展示盒摆件，顶级品质，镶钻工艺精致奢华。', 328.00, 458.00, 120, '/productimages/SKULLPANDA 六翼天使 黑银镶钻 大娃手办 展示盒摆件.jpg', '["/productimages/SKULLPANDA 六翼天使 黑银镶钻 大娃手办 展示盒摆件.jpg"]', 2, 1, 1, 1, 1, 92, 'SKULLPANDA', 1),
('SKULLPANDA 银饰苗族主题', 'SKULLPANDA银饰苗族主题凤冠银饰可发光灯笼潮玩大娃手办，民族文化与潮流结合，发光设计。', 288.00, 398.00, 140, '/productimages/SKULLPANDA 银饰苗族主题 凤冠银饰 可发光灯笼 潮玩大娃手办.jpg', '["/productimages/SKULLPANDA 银饰苗族主题 凤冠银饰 可发光灯笼 潮玩大娃手办.jpg"]', 2, 1, 0, 1, 1, 85, 'SKULLPANDA', 1),
('TNTSPACE Rayan 双款同框', 'TNTSPACE Rayan系列双款同框爱心挂链潮玩挂件手办，粉色可爱风格，配挂链设计。', 58.00, 79.00, 480, '/productimages/TNTSPACE Rayan系列 双款同框 爱心挂链 潮玩挂件手办.jpg', '["/productimages/TNTSPACE Rayan系列 双款同框 爱心挂链 潮玩挂件手办.jpg"]', 2, 1, 0, 1, 1, 265, 'TNTSPACE', 1),
('TNTSPACE Rayan 橙白护目镜', 'TNTSPACE Rayan系列橙白护目镜抱臂造型潮玩手办摆件，橙白色块设计感强，时尚潮流。', 68.00, 89.00, 420, '/productimages/TNTSPACE Rayan系列 橙白护目镜 抱臂造型 潮玩手办摆件.jpg', '["/productimages/TNTSPACE Rayan系列 橙白护目镜 抱臂造型 潮玩手办摆件.jpg"]', 2, 0, 1, 1, 1, 218, 'TNTSPACE', 1),
('TNTSPACE Rayan 蓝狗耳', 'TNTSPACE Rayan系列蓝狗耳造型潮玩手办摆件，蓝白色块设计，狗狗元素可爱俏皮。', 68.00, 89.00, 380, '/productimages/TNTSPACE Rayan系列 蓝狗耳造型 潮玩手办摆件.jpg', '["/productimages/TNTSPACE Rayan系列 蓝狗耳造型 潮玩手办摆件.jpg"]', 2, 0, 1, 1, 1, 195, 'TNTSPACE', 1),
('TNTSPACE Rayan 蓝猫耳耳机', 'TNTSPACE Rayan系列蓝猫耳耳机渐变背带裤潮玩手办摆件，猫耳配渐变设计时尚潮流。', 68.00, 89.00, 400, '/productimages/TNTSPACE Rayan系列 蓝猫耳耳机 渐变背带裤 潮玩手办摆件.jpg', '["/productimages/TNTSPACE Rayan系列 蓝猫耳耳机 渐变背带裤 潮玩手办摆件.jpg"]', 2, 0, 1, 1, 1, 205, 'TNTSPACE', 1),
('TNTSPACE Rayan 黄帽抱熊', 'TNTSPACE Rayan系列黄帽抱熊爱心挂链潮玩挂件手办，黄色帽子配小熊温馨可爱。', 58.00, 79.00, 450, '/productimages/TNTSPACE Rayan系列 黄帽抱熊 爱心挂链 潮玩挂件手办.jpg', '["/productimages/TNTSPACE Rayan系列 黄帽抱熊 爱心挂链 潮玩挂件手办.jpg"]', 2, 1, 0, 1, 1, 238, 'TNTSPACE', 1),
('WWKAI123 黑翼天使', 'WWKAI123黑翼天使甜酷风潮玩手办3D建模图，暗黑天使翅膀设计，帅气逼人。', 78.00, 99.00, 280, '/productimages/WWKAI123 黑翼天使 甜酷风 潮玩手办3D建模图.jpg', '["/productimages/WWKAI123 黑翼天使 甜酷风 潮玩手办3D建模图.jpg"]', 2, 0, 1, 1, 1, 142, 'WWKAI123', 1),
('XG 银灰狼耳毛绒 赛博朋克', 'XG银灰狼耳毛绒赛博朋克风潮玩挂件盲盒手办，酷炫银灰配色，狼耳设计个性十足。', 68.00, 89.00, 320, '/productimages/XG 银灰狼耳毛绒 赛博朋克风 潮玩挂件 盲盒手办.jpg', '["/productimages/XG 银灰狼耳毛绒 赛博朋克风 潮玩挂件 盲盒手办.jpg"]', 2, 1, 1, 1, 1, 185, 'XG', 1),
('Halo工作室 国风龙女', 'Halo工作室出品的国风龙女手办，精美涂装，龙女造型飘逸灵动，展现东方美学韵味。', 358.00, 499.00, 120, '/productimages/[Halo工作室]国风龙女手办.jpg', '["/productimages/[Halo工作室]国风龙女手办.jpg"]', 1, 1, 1, 1, 1, 86, 'Halo工作室', 4),
('W的高达模型 九龙主题白龙', 'W的高达模型九龙主题白龙机甲模型，九条龙纹装饰霸气侧漏，白色龙形机甲震撼登场。', 1188.00, 1699.00, 25, '/productimages/[W的高达模型]九龙主题白龙机甲模型.jpg', '["/productimages/[W的高达模型]九龙主题白龙机甲模型.jpg","/productimages/[W的高达模型]九龙主题白龙机甲模型_角度2.jpg"]', 5, 1, 0, 1, 1, 18, 'W的高达模型', 5),
('W的高达模型 九龙主题白龙 角度2', 'W的高达模型九龙主题白龙机甲模型，多角度展示，九条龙纹装饰霸气侧漏。', 1188.00, 1699.00, 25, '/productimages/[W的高达模型]九龙主题白龙机甲模型_角度2.jpg', '["/productimages/[W的高达模型]九龙主题白龙机甲模型_角度2.jpg"]', 5, 1, 0, 1, 1, 18, 'W的高达模型', 5),
('W的高达模型 哪吒六臂火焰', 'W的高达模型哪吒六臂火焰机甲模型，中国神话哪吒与机甲结合，六臂设计配火焰特效。', 928.00, 1299.00, 38, '/productimages/[W的高达模型]哪吒六臂火焰机甲模型.jpg', '["/productimages/[W的高达模型]哪吒六臂火焰机甲模型.jpg"]', 5, 1, 1, 1, 1, 31, 'W的高达模型', 5),
('W的高达模型 复仇女神双翅', 'W的高达模型复仇女神双翅造型机甲模型，双翅展开霸气十足，黑红配色战斗气息浓厚。', 788.00, 1099.00, 55, '/productimages/[W的高达模型]复仇女神机甲模型_双翅造型.jpg', '["/productimages/[W的高达模型]复仇女神机甲模型_双翅造型.jpg"]', 5, 0, 0, 1, 1, 41, 'W的高达模型', 5),
('W的高达模型 强袭自由改件 角度1', 'W的高达模型强袭自由高达改件模型，经典强袭自由机体改装，标志性翅膀设计。', 1088.00, 1499.00, 30, '/productimages/[W的高达模型]强袭自由高达改件模型_角度1.jpg', '["/productimages/[W的高达模型]强袭自由高达改件模型_角度1.jpg","/productimages/[W的高达模型]强袭自由高达改件模型_角度2.jpg"]', 5, 1, 0, 1, 1, 22, 'W的高达模型', 5),
('W的高达模型 强袭自由改件 角度2', 'W的高达模型强袭自由高达改件模型，多角度展示，经典强袭自由机体改装。', 1088.00, 1499.00, 30, '/productimages/[W的高达模型]强袭自由高达改件模型_角度2.jpg', '["/productimages/[W的高达模型]强袭自由高达改件模型_角度2.jpg"]', 5, 1, 0, 1, 1, 22, 'W的高达模型', 5),
('W的高达模型 灰蓝四臂兽型 角度1', 'W的高达模型灰蓝四臂兽型机甲模型，四臂设计独特机甲，灰色与蓝色搭配科技感十足。', 688.00, 899.00, 70, '/productimages/[W的高达模型]灰蓝四臂兽型机甲模型_角度1.jpg', '["/productimages/[W的高达模型]灰蓝四臂兽型机甲模型_角度1.jpg","/productimages/[W的高达模型]灰蓝四臂兽型机甲模型_角度2.jpg"]', 5, 0, 1, 1, 1, 33, 'W的高达模型', 5),
('W的高达模型 灰蓝四臂兽型 角度2', 'W的高达模型灰蓝四臂兽型机甲模型，角度展示，精细分件可动关节。', 688.00, 899.00, 70, '/productimages/[W的高达模型]灰蓝四臂兽型机甲模型_角度2.jpg', '["/productimages/[W的高达模型]灰蓝四臂兽型机甲模型_角度2.jpg"]', 5, 0, 1, 1, 1, 33, 'W的高达模型', 5),
('W的高达模型 白翼高达改件', 'W的高达模型白翼高达改件模型，白色机体搭配蓝色翅膀改装件，帅气逼真。', 759.00, 999.00, 60, '/productimages/[W的高达模型]白翼高达改件模型.jpg', '["/productimages/[W的高达模型]白翼高达改件模型.jpg"]', 5, 1, 0, 1, 1, 42, 'W的高达模型', 5),
('W的高达模型 白蓝Hi-ν高达改件 角度1', 'W的高达模型白蓝Hi-ν高达改件模型，白蓝经典配色改装件，细节丰富。', 698.00, 899.00, 65, '/productimages/[W的高达模型]白蓝Hi-ν高达改件模型_角度1.jpg', '["/productimages/[W的高达模型]白蓝Hi-ν高达改件模型_角度1.jpg","/productimages/[W的高达模型]白蓝Hi-ν高达改件模型_角度2.jpg"]', 5, 1, 0, 1, 1, 48, 'W的高达模型', 5),
('W的高达模型 白蓝Hi-ν高达改件 角度2', 'W的高达模型白蓝Hi-ν高达改件模型，多角度展示，完美还原设定。', 698.00, 899.00, 65, '/productimages/[W的高达模型]白蓝Hi-ν高达改件模型_角度2.jpg', '["/productimages/[W的高达模型]白蓝Hi-ν高达改件模型_角度2.jpg"]', 5, 1, 0, 1, 1, 48, 'W的高达模型', 5),
('W的高达模型 白虎骑乘机甲', 'W的高达模型白虎骑乘机甲模型，白虎神兽与机甲结合，霸气威武，精细涂装展现神兽毛皮纹理。', 858.00, 1199.00, 40, '/productimages/[W的高达模型]白虎骑乘机甲模型.jpg', '["/productimages/[W的高达模型]白虎骑乘机甲模型.jpg"]', 5, 0, 1, 1, 1, 29, 'W的高达模型', 5),
('W的高达模型 白龙骑士机甲', 'W的高达模型白龙骑士机甲模型，经典机体改装设计，白色主体配金色龙纹细节。', 899.00, 1299.00, 50, '/productimages/[W的高达模型]白龙骑士机甲模型.jpg', '["/productimages/[W的高达模型]白龙骑士机甲模型.jpg"]', 5, 1, 0, 1, 1, 38, 'W的高达模型', 5),
('W的高达模型 黑白金太极', 'W的高达模型黑白金太极主题国风机甲模型，东方美学与科幻完美融合，黑白金配色大气沉稳。', 988.00, 1399.00, 35, '/productimages/[W的高达模型]黑白金太极主题国风机甲模型.jpg', '["/productimages/[W的高达模型]黑白金太极主题国风机甲模型.jpg"]', 5, 1, 0, 1, 1, 25, 'W的高达模型', 5),
('W的高达模型 黑红复仇女神', 'W的高达模型黑红配色复仇女神机甲模型，炫酷黑红经典配色，霸气体感。', 829.00, 1199.00, 45, '/productimages/[W的高达模型]黑红配色复仇女神机甲模型.jpg', '["/productimages/[W的高达模型]黑红配色复仇女神机甲模型.jpg"]', 5, 0, 1, 1, 1, 56, 'W的高达模型', 5),
('小浣熊工作室 紫百合魔女', '小浣熊工作室紫百合魔女手办，神秘优雅的魔女形象，身披紫色披风，手持魔法杖。', 268.00, 369.00, 150, '/productimages/[小浣熊工作室]紫百合魔女手办.jpg', '["/productimages/[小浣熊工作室]紫百合魔女手办.jpg"]', 1, 0, 1, 1, 1, 72, '小浣熊工作室', 4),
('极境工作室 冰系女剑士', '极境工作室冰系女剑士手办，冷艳高贵的冰雪女王造型，手持长剑气势逼人。', 428.00, 599.00, 80, '/productimages/[极境工作室]冰系女剑士手办.jpg', '["/productimages/[极境工作室]冰系女剑士手办.jpg"]', 1, 1, 1, 1, 1, 45, '极境工作室', 4),
('神秘盲盒', '神秘盲盒手办，日期编号设计，隐藏款惊喜系列，收藏价值高。', 88.00, 128.00, 200, '/productimages/pic_20260321024722_0.jpg', '["/productimages/pic_20260321024722_0.jpg"]', 2, 0, 1, 1, 1, 68, '神秘', 1),
('乐高风格 月球基地重型运载车', '乐高风格月球基地重型运载车科幻航天主题拼装积木模型，还原未来月球基地运输场景。', 598.00, 828.00, 55, '/productimages/乐高风格 月球基地重型运载车 科幻航天主题 拼装积木模型.jpg', '["/productimages/乐高风格 月球基地重型运载车 科幻航天主题 拼装积木模型.jpg"]', 3, 0, 1, 1, 1, 43, '科幻积木', 1),
('乐高风格 独角兽高达&巴巴托斯', '乐高风格独角兽高达&巴巴托斯双款大型机甲拼装积木模型，两大经典机体同盒。', 758.00, 998.00, 45, '/productimages/乐高风格 独角兽高达&巴巴托斯 双款大型机甲 拼装积木模型.jpg', '["/productimages/乐高风格 独角兽高达&巴巴托斯 双款大型机甲 拼装积木模型.jpg"]', 3, 1, 0, 1, 1, 38, '机甲积木', 1),
('人生初体验系列 懵懂', '人生初体验系列懵懂猫耳造型潮玩盲盒手办，懵懂表情可爱，猫耳元素。', 58.00, 79.00, 450, '/productimages/人生初体验系列 懵懂 猫耳造型 潮玩盲盒手办.jpg', '["/productimages/人生初体验系列 懵懂 猫耳造型 潮玩盲盒手办.jpg"]', 2, 0, 1, 1, 1, 238, '人生初体验', 1),
('利勃海尔LTM-11200 重型起重机', '利勃海尔Liebherr LTM-11200白色重型起重机科技机械组拼装积木模型，工程机械仿真精品。', 628.00, 868.00, 48, '/productimages/利勃海尔Liebherr LTM-11200 白色重型起重机 科技机械组 拼装积木模型.jpg', '["/productimages/利勃海尔Liebherr LTM-11200 白色重型起重机 科技机械组 拼装积木模型.jpg"]', 3, 0, 0, 1, 1, 39, '利勃海尔', 1),
('利勃海尔LTM1750-9.1 重型起重机', '利勃海尔LTM1750-9.1黄色重型起重机吊臂展开科技机械组积木模型，大型工程车。', 698.00, 958.00, 38, '/productimages/利勃海尔Liebherr LTM1750-9.1 黄色重型起重机 吊臂展开 科技机械组积木模型.jpg', '["/productimages/利勃海尔Liebherr LTM1750-9.1 黄色重型起重机 吊臂展开 科技机械组积木模型.jpg"]', 3, 0, 0, 1, 1, 28, '利勃海尔', 1),
('利勃海尔LTM1750-9.1 重型起重机 多角度', '利勃海尔LTM1750-9.1黄色重型起重机多角度展示科技机械组积木模型。', 698.00, 958.00, 38, '/productimages/利勃海尔Liebherr LTM1750-9.1 黄色重型起重机 多角度展示 科技机械组积木模型.jpg', '["/productimages/利勃海尔Liebherr LTM1750-9.1 黄色重型起重机 多角度展示 科技机械组积木模型.jpg"]', 3, 0, 0, 1, 1, 28, '利勃海尔', 1),
('名创优品三丽鸥Kuromi', '名创优品MINISO三丽鸥Kuromi蔷薇花会系列限定大娃手办，美乐蒂同框展示。', 128.00, 168.00, 220, '/productimages/名创优品MINISO 三丽鸥Kuromi蔷薇花会系列 限定大娃手办 美乐蒂同框展示.jpg', '["/productimages/名创优品MINISO 三丽鸥Kuromi蔷薇花会系列 限定大娃手办 美乐蒂同框展示.jpg"]', 2, 1, 0, 1, 1, 112, '名创优品', 1),
('否极PJ 青丘有灵九尾狐小九', '否极PJ青丘有灵九尾狐小九GK手办，国风古风场景雕像，九尾狐灵动飘逸，仙气十足。', 1288.00, 1899.00, 20, '/productimages/否极PJ 青丘有灵 九尾狐小九 GK手办 国风古风场景雕像.jpg', '["/productimages/否极PJ 青丘有灵 九尾狐小九 GK手办 国风古风场景雕像.jpg"]', 1, 1, 1, 1, 1, 15, '否极PJ', 4),
('太趣TouchToys 歼35-C', '太趣TouchToys歼35-C舰载机甲变形模型，带展示底座，还原中国舰载机英姿。', 568.00, 788.00, 60, '/productimages/太趣TouchToys 歼35-C 舰载机 机甲变形模型 带展示底座.jpg', '["/productimages/太趣TouchToys 歼35-C 舰载机 机甲变形模型 带展示底座.jpg"]', 5, 1, 1, 1, 1, 47, '太趣TouchToys', 5),
('川崎Kawasaki Ninja H2R', '川崎Kawasaki Ninja H2R摩托车科技机械组拼装积木模型，精密还原实车造型。', 388.00, 528.00, 95, '/productimages/川崎Kawasaki Ninja H2R 摩托车 科技机械组 拼装积木模型.jpg', '["/productimages/川崎Kawasaki Ninja H2R 摩托车 科技机械组 拼装积木模型.jpg"]', 3, 1, 1, 1, 1, 78, '川崎', 1),
('强袭自由高达 彩翼翅膀', '强袭自由高达彩翼翅膀破镜特效成品机甲模型，墙面陈列，彩虹翅膀绚丽夺目。', 1388.00, 1899.00, 18, '/productimages/强袭自由高达 彩翼翅膀 破镜特效 成品机甲模型 墙面陈列.jpg', '["/productimages/强袭自由高达 彩翼翅膀 破镜特效 成品机甲模型 墙面陈列.jpg"]', 5, 1, 0, 1, 1, 14, '高达', 3),
('强袭自由高达 紫蓝发光翅膀', '强袭自由高达紫蓝发光翅膀破镜特效成品机甲模型，经典自由高达震撼特效。', 1288.00, 1699.00, 22, '/productimages/强袭自由高达 紫蓝发光翅膀 破镜特效 成品机甲模型.jpg', '["/productimages/强袭自由高达 紫蓝发光翅膀 破镜特效 成品机甲模型.jpg"]', 5, 1, 0, 1, 1, 18, '高达', 3),
('悬浮岛屿 多层城市基建', '悬浮岛屿多层城市基建乐高风格积木，创意立体沙盘，港口城市主题，拼装乐趣无穷。', 528.00, 728.00, 72, '/productimages/悬浮岛屿 多层城市基建 乐高风格积木 港口城市沙盘模型.jpg', '["/productimages/悬浮岛屿 多层城市基建 乐高风格积木 港口城市沙盘模型.jpg"]', 3, 0, 1, 1, 1, 54, '城市积木', 1),
('悬浮拱桥 暖色调城市', '悬浮拱桥暖色调城市乐高风格积木，山城立体沙盘模型，暖色灯光氛围感强。', 488.00, 668.00, 78, '/productimages/悬浮拱桥 暖色调城市 乐高风格积木 山城立体沙盘模型.jpg', '["/productimages/悬浮拱桥 暖色调城市 乐高风格积木 山城立体沙盘模型.jpg"]', 3, 0, 1, 1, 1, 61, '城市积木', 1),
('梦幻城堡 樱花粉迪士尼风格', '梦幻城堡樱花粉迪士尼风格拼装积木模型，大型街景摆件，粉嫩少女心，童话城堡浪漫梦幻。', 458.00, 628.00, 85, '/productimages/梦幻城堡 樱花粉迪士尼风格 拼装积木模型 大型街景摆件.jpg', '["/productimages/梦幻城堡 樱花粉迪士尼风格 拼装积木模型 大型街景摆件.jpg"]', 3, 1, 1, 1, 1, 68, '梦幻城堡', 1),
('橘猫造型 毛绒公仔', '橘猫造型毛绒玩偶仿真动物公仔摆件，橘色毛发温暖治愈，圆润可爱。', 98.00, 128.00, 260, '/productimages/橘猫造型 毛绒玩偶 仿真动物公仔摆件.jpg', '["/productimages/橘猫造型 毛绒玩偶 仿真动物公仔摆件.jpg"]', 4, 1, 1, 1, 1, 142, '萌宠', 1),
('海贼王索隆 紫焰特效', '海贼王索隆紫焰特效破镜陈列成品手办摆件，再现索隆三刀流霸气姿势，紫焰特效震撼。', 488.00, 668.00, 72, '/productimages/海贼王索隆 紫焰特效 破镜陈列 成品手办摆件.jpg', '["/productimages/海贼王索隆 紫焰特效 破镜陈列 成品手办摆件.jpg"]', 1, 1, 1, 1, 1, 58, '海贼王', 1),
('潘洛斯 爱国者导弹车', '潘洛斯Panlos 628014爱国者导弹车军事系列拼装积木模型，还原真实导弹车造型。', 558.00, 768.00, 52, '/productimages/潘洛斯Panlos 628014 M983爱国者导弹车 军事系列 拼装积木模型.jpg', '["/productimages/潘洛斯Panlos 628014 M983爱国者导弹车 军事系列 拼装积木模型.jpg"]', 3, 0, 1, 1, 1, 36, '潘洛斯Panlos', 1),
('灰黄配色 越野重型起重机', '灰黄配色越野重型起重机科技机械组拼装积木工程车模型，户外作业场景还原。', 468.00, 648.00, 75, '/productimages/灰黄配色 越野重型起重机 科技机械组 拼装积木工程车模型.jpg', '["/productimages/灰黄配色 越野重型起重机 科技机械组 拼装积木工程车模型.jpg"]', 3, 0, 0, 1, 1, 52, '工程积木', 1),
('熊猫主题 国风盘扣 正视图', '熊猫主题国风盘扣黑白渐变潮玩手办摆件，中国传统文化元素，熊猫可爱形象。', 188.00, 258.00, 160, '/productimages/熊猫主题 国风盘扣 黑白渐变 潮玩手办摆件（正视图）.jpg', '["/productimages/熊猫主题 国风盘扣 黑白渐变 潮玩手办摆件（正视图）.jpg","/productimages/熊猫主题 国风盘扣 黑白渐变 潮玩手办摆件（侧视图）.jpg"]', 2, 1, 1, 1, 1, 95, '国风', 4),
('熊猫主题 国风盘扣 侧视图', '熊猫主题国风盘扣黑白渐变潮玩手办摆件，侧视图展示，中国风设计。', 188.00, 258.00, 160, '/productimages/熊猫主题 国风盘扣 黑白渐变 潮玩手办摆件（侧视图）.jpg', '["/productimages/熊猫主题 国风盘扣 黑白渐变 潮玩手办摆件（侧视图）.jpg"]', 2, 1, 1, 1, 1, 95, '国风', 4),
('环形公路 多层城市', '环形公路多层城市乐高风格积木，全景城市沙盘模型，环形公路设计独特。', 468.00, 648.00, 82, '/productimages/环形公路 多层城市 乐高风格积木 全景城市沙盘模型.jpg', '["/productimages/环形公路 多层城市 乐高风格积木 全景城市沙盘模型.jpg"]', 3, 0, 0, 1, 1, 59, '城市积木', 1),
('白色兔耳 蕾丝蝴蝶结', '白色兔耳蕾丝蝴蝶结毛绒潮玩挂件盲盒手办，优雅白色系，兔耳配蕾丝精致可爱。', 68.00, 89.00, 420, '/productimages/白色兔耳 蕾丝蝴蝶结 毛绒潮玩挂件 盲盒手办.jpg', '["/productimages/白色兔耳 蕾丝蝴蝶结 毛绒潮玩挂件 盲盒手办.jpg"]', 2, 1, 1, 1, 1, 228, '潮玩', 1),
('白色毛绒兔耳 香奈儿背景', '白色毛绒兔耳香奈儿背景潮玩毛绒挂件手办，优雅香奈儿风格，白绒兔耳可爱。', 98.00, 129.00, 280, '/productimages/白色毛绒兔耳 香奈儿背景 潮玩毛绒挂件手办.jpg', '["/productimages/白色毛绒兔耳 香奈儿背景 潮玩毛绒挂件手办.jpg"]', 2, 0, 1, 1, 1, 145, '潮玩', 1),
('白金银红配色 六臂兽爪', '白金银红配色六臂兽爪科幻机甲模型，成品可动机甲摆件，多关节可动设计。', 688.00, 928.00, 52, '/productimages/白金银红配色 六臂兽爪 科幻机甲模型 成品可动机甲摆件.jpg', '["/productimages/白金银红配色 六臂兽爪 科幻机甲模型 成品可动机甲摆件.jpg"]', 5, 0, 1, 1, 1, 35, '科幻机甲', 1),
('粉色自由高达 破镜特效', '粉色自由高达破镜特效成品机甲模型，墙面陈列，少女粉配色浪漫梦幻。', 1188.00, 1599.00, 28, '/productimages/粉色自由高达 破镜特效 成品机甲模型 墙面陈列.jpg', '["/productimages/粉色自由高达 破镜特效 成品机甲模型 墙面陈列.jpg"]', 5, 0, 1, 1, 1, 22, '高达', 3),
('紫银渐变毛绒 睡美人', '紫银渐变毛绒睡美人造型蓝绣球花背景潮玩毛绒挂件手办，梦幻渐变仙气。', 98.00, 129.00, 240, '/productimages/紫银渐变毛绒 睡美人造型 蓝绣球花背景 潮玩毛绒挂件手办.jpg', '["/productimages/紫银渐变毛绒 睡美人造型 蓝绣球花背景 潮玩毛绒挂件手办.jpg"]', 2, 0, 1, 1, 1, 125, '潮玩', 1),
('红色重型越野起重机', '红色重型越野起重机科技机械组拼装积木工程车模型，鲜艳红色霸气十足。', 518.00, 718.00, 62, '/productimages/红色重型越野起重机 科技机械组 拼装积木工程车模型.jpg', '["/productimages/红色重型越野起重机 科技机械组 拼装积木工程车模型.jpg"]', 3, 0, 0, 1, 1, 44, '工程积木', 1),
('迪奥Dior 巴黎门店', '迪奥Dior巴黎门店欧式街景乐高风格积木，灯光版拼装模型，奢华典雅。', 698.00, 958.00, 42, '/productimages/迪奥Dior 巴黎门店 欧式街景 乐高风格积木 灯光版拼装模型.jpg', '["/productimages/迪奥Dior 巴黎门店 欧式街景 乐高风格积木 灯光版拼装模型.jpg"]', 3, 1, 0, 1, 1, 35, '迪奥', 1),
('鎏金古风 仙舟造型', '鎏金古风仙舟造型金属拼装模型展示盒摆件，精致金属质感，中国风航天主题。', 628.00, 868.00, 45, '/productimages/鎏金古风 仙舟造型 金属拼装模型 展示盒摆件.jpg', '["/productimages/鎏金古风 仙舟造型 金属拼装模型 展示盒摆件.jpg"]', 5, 1, 1, 1, 1, 32, '古风', 4),
('银白毛绒 卷毛造型', '银白毛绒卷毛造型蓝绣球花背景潮玩毛绒挂件手办，银白色系高级感，卷毛设计独特。', 98.00, 129.00, 250, '/productimages/银白毛绒 卷毛造型 蓝绣球花背景 潮玩毛绒挂件手办.jpg', '["/productimages/银白毛绒 卷毛造型 蓝绣球花背景 潮玩毛绒挂件手办.jpg"]', 2, 0, 1, 1, 1, 132, '潮玩', 1),
('青龙敖丙 成品机甲', '青龙敖丙蓝龙环绕圆形灯箱成品机甲模型，破镜陈列，中国神话角色机甲化。', 888.00, 1199.00, 35, '/productimages/青龙敖丙 蓝龙环绕 圆形灯箱 成品机甲模型 破镜陈列.jpg', '["/productimages/青龙敖丙 蓝龙环绕 圆形灯箱 成品机甲模型 破镜陈列.jpg"]', 5, 1, 1, 1, 1, 26, '神话机甲', 5),
('香奈儿CHANEL 黑白渐变 侧视图', '香奈儿CHANEL黑白渐变甜酷风潮玩手办摆件侧视图，奢侈品牌联名风格。', 258.00, 358.00, 120, '/productimages/香奈儿CHANEL 黑白渐变 甜酷风 潮玩手办摆件（侧视图）.jpg', '["/productimages/香奈儿CHANEL 黑白渐变 甜酷风 潮玩手办摆件（侧视图）.jpg","/productimages/香奈儿CHANEL 黑白渐变 甜酷风 潮玩手办摆件（正视图）.jpg"]', 2, 1, 0, 1, 1, 78, 'CHANEL', 1),
('香奈儿CHANEL 黑白渐变 正视图', '香奈儿CHANEL黑白渐变甜酷风潮玩手办摆件正视图，奢侈品牌联名风格。', 258.00, 358.00, 120, '/productimages/香奈儿CHANEL 黑白渐变 甜酷风 潮玩手办摆件（正视图）.jpg', '["/productimages/香奈儿CHANEL 黑白渐变 甜酷风 潮玩手办摆件（正视图）.jpg"]', 2, 1, 0, 1, 1, 78, 'CHANEL', 1),
('鬼灭之刃炭治郎 火之神乐', '鬼灭之刃炭治郎火之神乐破镜特效成品手办摆件，再现经典火之神神乐剧情。', 528.00, 728.00, 65, '/productimages/鬼灭之刃炭治郎 火之神乐 破镜特效 成品手办摆件.jpg', '["/productimages/鬼灭之刃炭治郎 火之神乐 破镜特效 成品手办摆件.jpg"]', 1, 1, 1, 1, 1, 52, '鬼灭之刃', 1),
('黄色履带式大型起重机', '黄色履带式大型起重机科技机械组拼装积木工程车模型，履带设计增加仿真度。', 498.00, 688.00, 68, '/productimages/黄色履带式大型起重机 科技机械组 拼装积木工程车模型.jpg', '["/productimages/黄色履带式大型起重机 科技机械组 拼装积木工程车模型.jpg"]', 3, 0, 0, 1, 1, 47, '工程积木', 1),
('黑白羽翼高达 成品机甲', '黑白羽翼高达羽毛场景展示成品机甲模型，破镜陈列效果，经典黑白配色。', 728.00, 998.00, 42, '/productimages/黑白羽翼高达 羽毛场景展示 成品机甲模型 破镜陈列.jpg', '["/productimages/黑白羽翼高达 羽毛场景展示 成品机甲模型 破镜陈列.jpg"]', 5, 1, 0, 1, 1, 32, '高达', 3),
('黑白银红配色 多刃机甲', '黑白银红配色多刃机甲成品可动机甲模型，漫画背景展示，科幻风格十足。', 758.00, 998.00, 38, '/productimages/黑白银红配色 多刃机甲 成品可动机甲模型 漫画背景展示.jpg', '["/productimages/黑白银红配色 多刃机甲 成品可动机甲模型 漫画背景展示.jpg"]', 5, 0, 0, 1, 1, 28, '高达', 3);

SET FOREIGN_KEY_CHECKS = 1;