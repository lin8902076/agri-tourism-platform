-- ============================================
-- 数据库升级迁移脚本（v1.0 → v2.0）
-- MySQL 版 — 每个 ALTER 只执行一次
-- 在 Navicat/DataGrip 中全选执行即可
-- 如遇 "Duplicate column" 错误忽略即可
-- ============================================

USE agri_tourism;

SET SQL_SAFE_UPDATES = 0;

-- 1. 用户表：扩展密码字段
ALTER TABLE `user` MODIFY COLUMN `password` VARCHAR(200) NOT NULL COMMENT '密码';
ALTER TABLE `user` ADD COLUMN `email` VARCHAR(100) DEFAULT NULL COMMENT '电子邮箱' AFTER `phone`;
ALTER TABLE `user` ADD COLUMN `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`;

-- 2. 农技知识表
ALTER TABLE `agri_article` ADD COLUMN `image_url` VARCHAR(500) DEFAULT NULL COMMENT '配图URL' AFTER `type`;
ALTER TABLE `agri_article` ADD COLUMN `view_count` INT DEFAULT 0 COMMENT '浏览次数' AFTER `image_url`;
ALTER TABLE `agri_article` ADD COLUMN `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`;

-- 3. 文旅资源表（景点/农产品/活动）
ALTER TABLE `scenic_spot` ADD COLUMN `price` DECIMAL(10,2) DEFAULT NULL COMMENT '价格（元）' AFTER `detail`;
ALTER TABLE `scenic_spot` ADD COLUMN `price_unit` VARCHAR(50) DEFAULT NULL COMMENT '价格单位' AFTER `price`;
ALTER TABLE `scenic_spot` ADD COLUMN `image_url` VARCHAR(500) DEFAULT NULL COMMENT '配图URL' AFTER `price_unit`;
ALTER TABLE `scenic_spot` ADD COLUMN `address` VARCHAR(300) DEFAULT NULL COMMENT '地址/位置' AFTER `image_url`;
ALTER TABLE `scenic_spot` ADD COLUMN `rating` DECIMAL(2,1) DEFAULT 0.0 COMMENT '评分（1-5）' AFTER `address`;
ALTER TABLE `scenic_spot` ADD COLUMN `review_count` INT DEFAULT 0 COMMENT '评论数' AFTER `rating`;
ALTER TABLE `scenic_spot` ADD COLUMN `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`;

-- 给已有数据设置价格
UPDATE `scenic_spot` SET `price` = 30.00, `price_unit` = '元/人' WHERE `name` = '生态果蔬园';
UPDATE `scenic_spot` SET `price` = 25.00, `price_unit` = '元/人' WHERE `name` = '萌宠养殖乐园';
UPDATE `scenic_spot` SET `price` = 20.00, `price_unit` = '元/人' WHERE `name` = '农耕文化体验馆';
UPDATE `scenic_spot` SET `price` = 50.00, `price_unit` = '元/斤' WHERE `name` = '有机草莓';
UPDATE `scenic_spot` SET `price` = 2.00, `price_unit` = '元/枚' WHERE `name` = '散养土鸡蛋';
UPDATE `scenic_spot` SET `price` = 88.00, `price_unit` = '元/人' WHERE `name` = '春耕研学营';

-- 4. 预约订单表
ALTER TABLE `booking` ADD COLUMN `price` DECIMAL(10,2) DEFAULT NULL COMMENT '单价（元）' AFTER `phone`;
ALTER TABLE `booking` ADD COLUMN `total_amount` DECIMAL(10,2) DEFAULT NULL COMMENT '总金额（元）' AFTER `price`;
ALTER TABLE `booking` ADD COLUMN `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注' AFTER `total_amount`;
ALTER TABLE `booking` ADD COLUMN `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`;
ALTER TABLE `booking` MODIFY COLUMN `booking_date` DATE DEFAULT NULL COMMENT '预约日期';

-- 5. 问答表
ALTER TABLE `question` ADD COLUMN `category` VARCHAR(50) DEFAULT 'OTHER' COMMENT '分类：PLANTING/BREEDING/PEST_CONTROL/WATER_FERTILIZER/OTHER' AFTER `content`;
ALTER TABLE `question` ADD COLUMN `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`;

-- 6. 反馈表
ALTER TABLE `feedback` ADD COLUMN `category` VARCHAR(50) DEFAULT 'SUGGESTION' COMMENT '分类：SUGGESTION/COMPLAINT/PRAISE' AFTER `contact`;
ALTER TABLE `feedback` ADD COLUMN `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`;

-- 7. 新建评价表
CREATE TABLE IF NOT EXISTS `review` (
    `id`          BIGINT       AUTO_INCREMENT COMMENT '评价ID',
    `user_id`     BIGINT       NOT NULL COMMENT '用户ID',
    `spot_id`     BIGINT       NOT NULL COMMENT '文旅资源ID',
    `rating`      INT          NOT NULL COMMENT '评分（1-5星）',
    `content`     TEXT         DEFAULT NULL COMMENT '评价内容',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_spot_id` (`spot_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户评价表';

SET SQL_SAFE_UPDATES = 1;

SELECT '✅ 数据库迁移完成！' AS result;
