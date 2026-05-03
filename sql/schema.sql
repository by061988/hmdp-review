-- ============================================================
-- 街巷点评 (Hmdp) - 数据库建表脚本
-- 类似黑马点评 / 大众点评 的本地生活服务平台
-- ============================================================

CREATE DATABASE IF NOT EXISTS hmdp DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_general_ci;
USE hmdp;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `phone` VARCHAR(11) NOT NULL COMMENT '手机号',
  `password` VARCHAR(128) DEFAULT '' COMMENT '密码，加密存储',
  `nick_name` VARCHAR(32) DEFAULT '' COMMENT '昵称',
  `icon` VARCHAR(256) DEFAULT '' COMMENT '头像',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 2. 商户表
-- ----------------------------
DROP TABLE IF EXISTS `tb_shop`;
CREATE TABLE `tb_shop` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(128) NOT NULL COMMENT '商户名称',
  `type_id` BIGINT NOT NULL COMMENT '商户类型id',
  `images` VARCHAR(1024) NOT NULL COMMENT '商户图片，多张用逗号分隔',
  `area` VARCHAR(128) DEFAULT '' COMMENT '商圈',
  `address` VARCHAR(256) NOT NULL COMMENT '地址',
  `x` DOUBLE NOT NULL COMMENT '经度',
  `y` DOUBLE NOT NULL COMMENT '纬度',
  `avg_price` INT DEFAULT 0 COMMENT '均价',
  `sold` INT DEFAULT 0 COMMENT '销量',
  `comments` INT DEFAULT 0 COMMENT '评论数',
  `score` INT DEFAULT 0 COMMENT '评分 1-50，50代表5.0分',
  `open_hours` VARCHAR(32) DEFAULT '10:00-22:00' COMMENT '营业时间',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_type_id` (`type_id`),
  KEY `idx_area` (`area`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户表';

-- ----------------------------
-- 3. 商户类型表
-- ----------------------------
DROP TABLE IF EXISTS `tb_shop_type`;
CREATE TABLE `tb_shop_type` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(32) NOT NULL COMMENT '类型名称',
  `icon` VARCHAR(256) DEFAULT '' COMMENT '图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户类型表';

-- ----------------------------
-- 4. 探店笔记（点评博文）
-- ----------------------------
DROP TABLE IF EXISTS `tb_blog`;
CREATE TABLE `tb_blog` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `shop_id` BIGINT NOT NULL COMMENT '商户id',
  `user_id` BIGINT NOT NULL COMMENT '用户id',
  `title` VARCHAR(256) NOT NULL COMMENT '标题',
  `images` VARCHAR(2048) NOT NULL COMMENT '探店笔记图片，多张用逗号分隔',
  `content` VARCHAR(2048) NOT NULL COMMENT '正文',
  `liked` INT DEFAULT 0 COMMENT '点赞数',
  `comments` INT DEFAULT 0 COMMENT '评论数',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_shop_id` (`shop_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='探店笔记';

-- ----------------------------
-- 5. 笔记点赞表
-- ----------------------------
DROP TABLE IF EXISTS `tb_blog_comments`;
CREATE TABLE `tb_blog_comments` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户id',
  `blog_id` BIGINT NOT NULL COMMENT '笔记id',
  `parent_id` BIGINT DEFAULT NULL COMMENT '父评论id',
  `answer_id` BIGINT DEFAULT NULL COMMENT '回复目标评论id',
  `content` VARCHAR(512) NOT NULL COMMENT '内容',
  `liked` INT DEFAULT 0 COMMENT '点赞数',
  `status` TINYINT DEFAULT 1 COMMENT '状态 1正常 0删除',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_blog_id` (`blog_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='笔记评论';

-- ----------------------------
-- 6. 粉丝关注表
-- ----------------------------
DROP TABLE IF EXISTS `tb_follow`;
CREATE TABLE `tb_follow` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户id',
  `follow_user_id` BIGINT NOT NULL COMMENT '关注的用户id',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_follow` (`user_id`, `follow_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='关注关系表';

-- ----------------------------
-- 7. 优惠券表
-- ----------------------------
DROP TABLE IF EXISTS `tb_voucher`;
CREATE TABLE `tb_voucher` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `shop_id` BIGINT NOT NULL COMMENT '商户id',
  `title` VARCHAR(256) NOT NULL COMMENT '代金券标题',
  `sub_title` VARCHAR(256) DEFAULT '' COMMENT '副标题',
  `rules` VARCHAR(1024) DEFAULT '' COMMENT '使用规则',
  `pay_value` BIGINT NOT NULL COMMENT '支付价格，单位分',
  `actual_value` BIGINT NOT NULL COMMENT '抵扣价格，单位分',
  `type` TINYINT NOT NULL DEFAULT 0 COMMENT '0 普通券 1 秒杀券',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1 上架 0 下架',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_shop_id` (`shop_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- ----------------------------
-- 8. 秒杀优惠券表（库存表）
-- ----------------------------
DROP TABLE IF EXISTS `tb_voucher_stock`;
CREATE TABLE `tb_voucher_stock` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `voucher_id` BIGINT NOT NULL COMMENT '优惠券id',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存',
  `begin_time` TIMESTAMP NOT NULL COMMENT '生效时间',
  `end_time` TIMESTAMP NOT NULL COMMENT '失效时间',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_voucher_id` (`voucher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀优惠券库存表';

-- ----------------------------
-- 9. 优惠券领取记录
-- ----------------------------
DROP TABLE IF EXISTS `tb_voucher_order`;
CREATE TABLE `tb_voucher_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '用户id',
  `voucher_id` BIGINT NOT NULL COMMENT '优惠券id',
  `pay_type` TINYINT NOT NULL DEFAULT 1 COMMENT '1 微信 2 支付宝',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '1 已支付 2 已核销 3 已取消',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_voucher_id` (`voucher_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券订单表';

-- ----------------------------
-- 初始数据
-- ----------------------------
INSERT INTO `tb_shop_type` (`name`, `icon`, `sort`) VALUES
('美食', '/images/food.png', 1),
('KTV', '/images/ktv.png', 2),
('丽人', '/images/beauty.png', 3),
('运动健身', '/images/sport.png', 4),
('酒店', '/images/hotel.png', 5),
('景点', '/images/scenic.png', 6),
('电影', '/images/movie.png', 7),
('购物', '/images/shopping.png', 8);

INSERT INTO `tb_shop` (`name`, `type_id`, `images`, `area`, `address`, `x`, `y`, `avg_price`, `sold`, `comments`, `score`) VALUES
('海底捞火锅(中关村店)', 1, '/images/shop/haidilao.jpg', '中关村', '北京市海淀区中关村大街1号', 116.310, 39.982, 150, 5680, 3200, 48),
('星巴克(五道口店)', 1, '/images/shop/starbucks.jpg', '五道口', '北京市海淀区成府路28号', 116.337, 39.993, 42, 12500, 8900, 45),
('万达影城(CBD店)', 7, '/images/shop/wanda.jpg', 'CBD', '北京市朝阳区建国路93号', 116.470, 39.908, 65, 34200, 15600, 46),
('超级猩猩(望京店)', 4, '/images/shop/supermonkey.jpg', '望京', '北京市朝阳区望京SOHO', 116.481, 39.996, 89, 8900, 4200, 47),
('全季酒店(国贸店)', 5, '/images/shop/jihotel.jpg', '国贸', '北京市朝阳区光华路9号', 116.460, 39.915, 380, 6700, 2800, 44);
