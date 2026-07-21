-- ============================================
-- 农文旅基地信息服务平台 - 数据库初始化脚本
-- 使用方法：在MySQL中直接执行此脚本即可
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS agri_tourism
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE agri_tourism;

-- ==================== 1. 用户表 ====================
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT        AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)   NOT NULL COMMENT '用户名',
    `password`    VARCHAR(200)  NOT NULL COMMENT '密码（BCrypt加密）',
    `real_name`   VARCHAR(50)   DEFAULT NULL COMMENT '真实姓名',
    `phone`       VARCHAR(20)   DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(100)  DEFAULT NULL COMMENT '电子邮箱',
    `role`        VARCHAR(20)   NOT NULL DEFAULT 'USER' COMMENT '角色：USER普通用户, ADMIN管理员',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `updated_at`  DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ==================== 2. 农技知识表 ====================
CREATE TABLE IF NOT EXISTS `agri_article` (
    `id`          BIGINT        AUTO_INCREMENT COMMENT '文章ID',
    `title`       VARCHAR(200)  NOT NULL COMMENT '标题',
    `content`     TEXT          NOT NULL COMMENT '正文内容',
    `type`        VARCHAR(50)   NOT NULL COMMENT '类型：PLANTING种植, BREEDING养殖, PEST_CONTROL病虫害, WATER_FERTILIZER水肥, CALENDAR农事日历, WEATHER气象预警',
    `image_url`   VARCHAR(500)  DEFAULT NULL COMMENT '配图URL',
    `view_count`  INT           DEFAULT 0 COMMENT '浏览次数',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农技知识表';

-- ==================== 3. 景点/农产品/活动表（统一为文旅资源表）====================
CREATE TABLE IF NOT EXISTS `scenic_spot` (
    `id`           BIGINT        AUTO_INCREMENT COMMENT '资源ID',
    `name`         VARCHAR(200)  NOT NULL COMMENT '名称',
    `type`         VARCHAR(50)   NOT NULL COMMENT '类型：SCENIC景点, PRODUCT农产品, ACTIVITY研学活动',
    `description`  VARCHAR(500)  DEFAULT NULL COMMENT '简介描述',
    `detail`       TEXT          DEFAULT NULL COMMENT '详细内容（讲解文案/科普知识）',
    `price`        DECIMAL(10,2) DEFAULT NULL COMMENT '价格（元）',
    `price_unit`   VARCHAR(50)   DEFAULT NULL COMMENT '价格单位（如：元/人、元/斤、元/晚）',
    `image_url`    VARCHAR(500)  DEFAULT NULL COMMENT '配图URL',
    `address`      VARCHAR(300)  DEFAULT NULL COMMENT '地址/位置',
    `rating`       DECIMAL(2,1)  DEFAULT 0.0 COMMENT '评分（1-5）',
    `review_count` INT           DEFAULT 0 COMMENT '评论数',
    `create_time`  DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文旅资源表（景点/农产品/活动）';

-- ==================== 4. 预约订单表 ====================
CREATE TABLE IF NOT EXISTS `booking` (
    `id`           BIGINT         AUTO_INCREMENT COMMENT '订单ID',
    `user_id`      BIGINT         NOT NULL COMMENT '用户ID',
    `type`         VARCHAR(50)    NOT NULL COMMENT '类型：TICKET门票, PICKING采摘, HOMESTAY民宿, STUDY研学',
    `item_name`    VARCHAR(200)   NOT NULL COMMENT '预约项目名称',
    `booking_date` DATE           DEFAULT NULL COMMENT '预约日期',
    `person_count` INT            DEFAULT 1 COMMENT '人数',
    `phone`        VARCHAR(20)    DEFAULT NULL COMMENT '联系电话',
    `price`        DECIMAL(10,2)  DEFAULT NULL COMMENT '单价（元）',
    `total_amount` DECIMAL(10,2)  DEFAULT NULL COMMENT '总金额（元）',
    `remark`       VARCHAR(500)   DEFAULT NULL COMMENT '备注',
    `status`       VARCHAR(20)    NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待确认, CONFIRMED已确认, CANCELLED已取消',
    `create_time`  DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`   DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约订单表';

-- ==================== 5. 农技问答表 ====================
CREATE TABLE IF NOT EXISTS `question` (
    `id`          BIGINT       AUTO_INCREMENT COMMENT '问题ID',
    `user_id`     BIGINT       NOT NULL COMMENT '提问用户ID',
    `title`       VARCHAR(200) NOT NULL COMMENT '问题标题',
    `content`     TEXT         NOT NULL COMMENT '问题内容',
    `category`    VARCHAR(50)  DEFAULT 'OTHER' COMMENT '分类：PLANTING种植, BREEDING养殖, PEST_CONTROL病虫害, WATER_FERTILIZER水肥, OTHER其他',
    `answer`      TEXT         DEFAULT NULL COMMENT '管理员回复',
    `status`      VARCHAR(20)  NOT NULL DEFAULT 'OPEN' COMMENT '状态：OPEN待回复, CLOSED已回复',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='农技问答表';

-- ==================== 6. 用户反馈表 ====================
CREATE TABLE IF NOT EXISTS `feedback` (
    `id`          BIGINT       AUTO_INCREMENT COMMENT '反馈ID',
    `user_id`     BIGINT       NOT NULL COMMENT '用户ID',
    `content`     TEXT         NOT NULL COMMENT '反馈内容',
    `contact`     VARCHAR(100) DEFAULT NULL COMMENT '联系方式',
    `category`    VARCHAR(50)  DEFAULT 'SUGGESTION' COMMENT '分类：SUGGESTION建议, COMPLAINT投诉, PRAISE表扬',
    `reply`       TEXT         DEFAULT NULL COMMENT '管理员回复',
    `status`      VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待处理, PROCESSED已处理',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈表';

-- ==================== 7. 用户评价表 ====================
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

-- ==================== 插入测试数据 ====================

-- 管理员账号（密码 admin123，BCrypt 加密后）
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `email`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '系统管理员', '13800000000', 'admin@agritourism.com', 'ADMIN'),
('zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '张三', '13900001111', 'zhangsan@qq.com', 'USER'),
('lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '李四', '13900002222', 'lisi@163.com', 'USER');

-- 农技知识测试数据
INSERT INTO `agri_article` (`title`, `content`, `type`, `image_url`, `view_count`) VALUES
('番茄种植技术要点', '番茄是喜温作物，适宜生长温度为20-28℃。种植时需注意：\n1. 选择疏松肥沃、排水良好的土壤\n2. 定植前施足底肥，以有机肥为主\n3. 合理密植，每亩定植2500-3000株\n4. 及时整枝打杈，保持通风透光\n5. 花果期增施磷钾肥，促进坐果', 'PLANTING', '/images/agri/tomato.jpg', 128),
('土鸡养殖基础知识', '土鸡养殖是基地特色项目，养殖要点如下：\n1. 选择本地优良品种，适应性强\n2. 采用林下散养模式，活动空间充足\n3. 饲料以玉米、麦麸为主，搭配青绿饲料\n4. 做好疫病防控，定期接种疫苗\n5. 保持鸡舍干燥通风，定期消毒', 'BREEDING', '/images/agri/chicken.jpg', 95),
('水稻常见病虫害防治', '水稻三大病害防治方案：\n1. 稻瘟病：发病初期用三环唑喷雾防治，间隔7-10天喷一次\n2. 纹枯病：合理施肥避免偏氮，发病时用井冈霉素防治\n3. 稻飞虱：及时检查虫情，用吡虫啉喷雾，重点喷施稻株基部\n\n预防为主，综合防治，减少农药使用量。', 'PEST_CONTROL', '/images/agri/rice.jpg', 76),
('玉米水肥管理方案', '玉米不同生长阶段的水肥管理：\n1. 苗期（出苗-拔节）：控制浇水，蹲苗促根，追施苗肥10kg/亩\n2. 拔节期：浇透水，追施尿素15kg/亩\n3. 大喇叭口期：保证水分充足，追施穗肥20kg/亩\n4. 灌浆期：保持土壤湿润，叶面喷施磷酸二氢钾\n5. 成熟期：停止浇水，促进籽粒脱水', 'WATER_FERTILIZER', '/images/agri/corn.jpg', 63),
('六月农事日历', '六月份主要农事安排：\n- 上旬：完成水稻插秧，播种夏玉米\n- 中旬：果园套袋、蔬菜追肥、病虫害防治\n- 下旬：水稻追施分蘖肥，棉花整枝\n- 全月：注意防范暴雨、高温天气\n- 重点：加强田间排水，防止渍涝灾害', 'CALENDAR', '/images/agri/calendar.jpg', 142),
('本周气象预警', '【气象预警】根据气象部门预报：\n- 未来三天本地区将出现强降雨天气，局部有大到暴雨\n- 请各农户做好以下防范措施：\n  1. 及时清理田间沟渠，确保排水通畅\n  2. 设施大棚加固棚膜，防止大风掀膜\n  3. 已成熟作物抢晴收获，减少损失\n  4. 养殖区域做好防涝准备', 'WEATHER', '/images/agri/weather.jpg', 210);

-- 文旅资源测试数据（含价格）
INSERT INTO `scenic_spot` (`name`, `type`, `description`, `detail`, `price`, `price_unit`, `image_url`, `address`, `rating`, `review_count`) VALUES
-- ===== 景点（门票预订 TICKET）=====
('生态果蔬园', 'SCENIC', '占地200亩的生态果蔬种植区，种植各类时令果蔬，游客可近距离了解现代农业种植技术。', '生态果蔬园是基地的核心景点之一，采用有机种植方式，不施化肥、不打农药，种有番茄、黄瓜、辣椒、草莓等30余种果蔬。游客可以在这里了解从播种到收获的全过程，感受现代农业的魅力。开放时间：8:00-17:00', 30.00, '元/人', '/images/spots/garden.jpg', '基地东区A栋', 4.5, 28),
('萌宠养殖乐园', 'SCENIC', '集观赏、互动、科普于一体的特色养殖区，饲养各类畜禽动物，适合亲子游玩。', '萌宠乐园饲养有土鸡、鸭子、兔子、山羊、小香猪等温顺动物，游客可以近距离喂食互动。园内设有动物科普展板，介绍每种动物的生活习性和养殖知识。特别适合亲子家庭游玩，让孩子在玩乐中学习。开放时间：8:30-17:30', 25.00, '元/人', '/images/spots/pet-zoo.jpg', '基地西区B栋', 4.3, 35),
('农耕文化体验馆', 'SCENIC', '展示传统农耕工具和现代农业技术，可体验农事劳作，感受农耕文明魅力。', '馆内分为传统农具展区和现代农业展区。传统展区陈列了犁、耙、石磨、风车等老式农具；现代农业展区展示无土栽培、智能灌溉等先进技术。游客还可以亲手体验磨豆腐、打糍粑等传统农事活动。开放时间：9:00-17:00', 20.00, '元/人', '/images/spots/museum.jpg', '基地中心C栋', 4.7, 52),
('有机茶园', 'SCENIC', '百亩有机茶园，可体验采茶、制茶全过程，品味自然茶香。', '茶园采用有机种植，不施化肥农药，种植龙井、碧螺春等优良品种。游客可参与采茶、炒茶体验，了解茶文化历史，品尝现泡新茶。开放时间：8:00-17:00，采茶体验需提前预约。', 35.00, '元/人', '/images/spots/tea-garden.jpg', '基地北区D栋', 4.6, 41),
('花卉观赏园', 'SCENIC', '四季花海，种植上百种花卉，是拍照打卡、亲近自然的绝佳去处。', '园区占地50亩，按季节轮种郁金香、薰衣草、向日葵、波斯菊等花卉，确保四季有花可赏。设有花艺DIY体验区，可制作干花相框、花束等手作。开放时间：8:00-18:00', 28.00, '元/人', '/images/spots/flower-garden.jpg', '基地东区E栋', 4.4, 33),
('生态垂钓园', 'SCENIC', '天然鱼塘垂钓区，环境清幽，提供渔具租赁，适合休闲放松。', '垂钓园占地30亩，养殖有鲫鱼、草鱼、鲤鱼等常见鱼种。提供渔具租赁服务，现场可加工渔获。配套有林下烧烤区，可自带食材烧烤。开放时间：7:00-18:00', 40.00, '元/人', '/images/spots/fishing.jpg', '基地西区F栋', 4.2, 19),

-- ===== 民宿（民宿预订 HOMESTAY）=====
('田园民宿-大床房', 'SCENIC', '乡村田园风格精品民宿，环境清幽，设施齐全，体验田园生活。', '设施：独立卫浴、空调、WiFi、观景阳台\n面积：35㎡\n床型：1.8m大床\n含双人早餐\n特色：窗外即为农田景观，夜晚可看星空\n入住时间：14:00  退房时间：12:00', 288.00, '元/晚', '/images/spots/homestay.jpg', '基地南区别墅区', 4.4, 23),
('田园民宿-双床房', 'SCENIC', '适合家庭出游的双床房，宽敞舒适，推窗即是田园风光。', '设施：独立卫浴、空调、WiFi、儿童游乐区\n面积：45㎡\n床型：1.5m双床\n含三人早餐\n特色：带独立小院，可烧烤\n入住时间：14:00  退房时间：12:00', 388.00, '元/晚', '/images/spots/homestay2.jpg', '基地南区别墅区', 4.5, 18),
('田园民宿-家庭套房', 'SCENIC', '两室一厅家庭套房，独立庭院，适合三代同游，尽享天伦之乐。', '设施：独立卫浴×2、空调、WiFi、独立庭院、秋千\n面积：80㎡\n床型：1.8m大床 + 1.5m双床\n含四人早餐\n特色：独立厨房可自助做饭，庭院可烧烤\n入住时间：14:00  退房时间：12:00', 588.00, '元/晚', '/images/spots/homestay3.jpg', '基地南区别墅区', 4.8, 12),
('田园民宿-独栋木屋', 'SCENIC', '森林中的独栋木屋，私密浪漫，适合情侣度假，感受自然野趣。', '设施：独立卫浴、空调、壁炉、星空天窗\n面积：50㎡\n床型：1.8m大床\n含双人浪漫晚餐\n特色：林间温泉泡池、观星平台\n入住时间：15:00  退房时间：11:00', 688.00, '元/晚', '/images/spots/homestay4.jpg', '基地北区森林区', 4.9, 15),

-- ===== 农产品采摘（采摘预约 PICKING）=====
('有机草莓', 'PRODUCT', '基地特色农产品，采用有机种植，果大味甜，可现场采摘品尝。', '品种：红颜草莓\n种植方式：有机种植，蜜蜂授粉\n特点：果实饱满、色泽鲜艳、口感香甜\n最佳采摘期：12月-次年4月\n功效：富含维生素C，美容养颜\n采摘价格：50元/斤，购买成品40元/斤', 50.00, '元/斤', '/images/spots/strawberry.jpg', '基地东区大棚1号', 4.8, 67),
('散养土鸡蛋', 'PRODUCT', '基地林下散养土鸡所产，蛋黄饱满、营养丰富，健康之选。', '土鸡蛋特点：\n- 蛋黄颜色深、蛋清浓稠\n- 富含卵磷脂和多种微量元素\n- 全程无激素、无抗生素\n- 日产约200枚\n- 零售价：2元/枚，礼盒装60元/30枚', 2.00, '元/枚', '/images/spots/eggs.jpg', '基地西区养殖场', 4.6, 89),
('有机蓝莓', 'PRODUCT', '引进优质蓝莓品种，果粉饱满，花青素含量高，健康美味。', '品种：蓝丰、公爵\n种植方式：有机种植，人工除草\n特点：果粒大、甜度高、果粉厚\n最佳采摘期：5月-7月\n功效：富含花青素，护眼明目\n采摘价格：80元/斤', 80.00, '元/斤', '/images/spots/blueberry.jpg', '基地东区大棚2号', 4.7, 45),
('时令蔬菜礼包', 'PRODUCT', '当日采摘有机时蔬，品种随季节变化，新鲜直达餐桌。', '蔬菜品种随季节轮换：\n- 春季：菠菜、生菜、韭菜、小葱\n- 夏季：番茄、黄瓜、茄子、辣椒\n- 秋季：南瓜、萝卜、白菜、芹菜\n- 冬季：大白菜、胡萝卜、香菜、蒜苗\n每份礼包含5种时蔬，总重约5斤', 35.00, '元/份', '/images/spots/vegetables.jpg', '基地东区大棚3号', 4.3, 56),
('有机葡萄', 'PRODUCT', '引进阳光玫瑰、夏黑等优质品种，甜蜜多汁，可现场品尝采摘。', '品种：阳光玫瑰、夏黑、巨峰\n种植方式：大棚避雨栽培，有机种植\n特点：甜度高、果粒饱满、无核\n最佳采摘期：7月-9月\n价格含1斤自采葡萄，超出部分按斤计费', 60.00, '元/斤', '/images/spots/grape.jpg', '基地东区大棚5号', 4.6, 38),

-- ===== 研学活动（研学预约 STUDY）=====
('春耕研学营', 'ACTIVITY', '面向中小学生的春季农耕研学课程，包含播种体验、农技科普等内容。', '课程内容：\n1. 认识种子和农具（30分钟）\n2. 亲手播种体验（60分钟）\n3. 农技科普讲座（40分钟）\n4. DIY盆栽制作（30分钟）\n适合年龄：6-15岁\n成团人数：20人起\n费用：88元/人（含午餐和材料费）', 88.00, '元/人', '/images/spots/study-tour.jpg', '基地中心教学楼', 4.9, 41),
('夏耘体验营', 'ACTIVITY', '暑期特色农耕体验，田间管理、蔬果采摘、昆虫观察，寓教于乐。', '课程内容：\n1. 田间管理知识讲解（30分钟）\n2. 蔬果采摘实践（60分钟）\n3. 昆虫观察与科普（40分钟）\n4. 自然笔记创作（30分钟）\n适合年龄：6-15岁\n成团人数：15人起\n费用：98元/人（含午餐和材料费）', 98.00, '元/人', '/images/spots/study-summer.jpg', '基地中心教学楼', 4.7, 28),
('秋收研学营', 'ACTIVITY', '金色秋收季，体验收割、打谷、晒粮等传统农事，感受丰收喜悦。', '课程内容：\n1. 秋收文化讲解（20分钟）\n2. 水稻收割体验（60分钟）\n3. 传统打谷、碾米（40分钟）\n4. 稻草人DIY制作（30分钟）\n适合年龄：8-18岁\n成团人数：20人起\n费用：108元/人（含午餐和材料费）', 108.00, '元/人', '/images/spots/study-autumn.jpg', '基地中心教学楼', 4.8, 22),
('小小农夫一日营', 'ACTIVITY', '全天沉浸式农耕体验，从播种到收获，当一天快乐的小农夫。', '课程内容：\n1. 晨间农事劳作（60分钟）\n2. 动物喂养体验（40分钟）\n3. 田园午餐（含有机餐食）\n4. 手工磨豆腐（40分钟）\n5. 蔬菜采摘带回家（30分钟）\n适合年龄：6-12岁\n成团人数：10人起\n费用：168元/人（含午餐、材料费和1斤自采蔬菜）', 168.00, '元/人', '/images/spots/study-farmer.jpg', '基地中心教学楼', 4.9, 16);

-- 预约测试数据（含价格）
INSERT INTO `booking` (`user_id`, `type`, `item_name`, `booking_date`, `person_count`, `phone`, `price`, `total_amount`, `status`) VALUES
(2, 'TICKET', '基地游览门票', '2026-07-05', 3, '13900001111', 30.00, 90.00, 'CONFIRMED'),
(2, 'PICKING', '有机草莓采摘', '2026-07-10', 2, '13900001111', 50.00, 100.00, 'PENDING'),
(3, 'HOMESTAY', '田园民宿-大床房', '2026-07-15', 1, '13900002222', 288.00, 288.00, 'PENDING');

-- 问答测试数据
INSERT INTO `question` (`user_id`, `title`, `content`, `answer`, `status`) VALUES
(2, '番茄叶子发黄怎么办？', '我种的番茄最近下边叶子开始发黄，浇水也没好转，请问是什么原因？', '您好，番茄叶子发黄可能有以下几种原因：1. 缺氮会导致老叶黄化，可追施尿素；2. 浇水过多导致根部缺氧，需控制浇水量；3. 自然老化，下部老叶会逐渐黄化脱落。建议您先检查土壤湿度，如果土壤过湿则暂停浇水、加强通风。如有照片可上传以便进一步判断。', 'CLOSED');

-- 反馈测试数据
INSERT INTO `feedback` (`user_id`, `content`, `contact`, `category`, `status`) VALUES
(2, '基地的指示牌不够清晰，第一次来有点找不到路，建议增加路标。', '13900001111', 'SUGGESTION', 'PENDING');

-- 评价测试数据
INSERT INTO `review` (`user_id`, `spot_id`, `rating`, `content`) VALUES
(2, 1, 5, '果蔬园环境很好，带孩子们来玩了一天，学到了很多农业知识！'),
(3, 1, 4, '很不错，就是夏天有点晒，建议多搭一些遮阳棚。'),
(2, 11, 5, '草莓又大又甜，孩子们摘得很开心，比超市买的好吃多了！'),
(3, 16, 5, '研学课程设计得很好，孩子们边玩边学，老师讲解也很专业。');
