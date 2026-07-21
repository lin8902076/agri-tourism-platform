-- ============================================
-- 数据库升级迁移脚本（v2.0 → v3.0）
-- 新增文旅资源数据：丰富景点、民宿、采摘、研学选项
-- 在 Navicat/DataGrip 中全选执行即可
-- 如遇 "Duplicate entry" 错误忽略即可（数据已存在）
-- ============================================

USE agri_tourism;

SET SQL_SAFE_UPDATES = 0;

-- 检查并插入新景点（门票预订 TICKET）
INSERT IGNORE INTO `scenic_spot` (`name`, `type`, `description`, `detail`, `price`, `price_unit`, `image_url`, `address`, `rating`, `review_count`) VALUES
('有机茶园', 'SCENIC', '百亩有机茶园，可体验采茶、制茶全过程，品味自然茶香。', '茶园采用有机种植，不施化肥农药，种植龙井、碧螺春等优良品种。游客可参与采茶、炒茶体验，了解茶文化历史，品尝现泡新茶。开放时间：8:00-17:00，采茶体验需提前预约。', 35.00, '元/人', '/images/spots/tea-garden.jpg', '基地北区D栋', 4.6, 41),
('花卉观赏园', 'SCENIC', '四季花海，种植上百种花卉，是拍照打卡、亲近自然的绝佳去处。', '园区占地50亩，按季节轮种郁金香、薰衣草、向日葵、波斯菊等花卉，确保四季有花可赏。设有花艺DIY体验区，可制作干花相框、花束等手作。开放时间：8:00-18:00', 28.00, '元/人', '/images/spots/flower-garden.jpg', '基地东区E栋', 4.4, 33),
('生态垂钓园', 'SCENIC', '天然鱼塘垂钓区，环境清幽，提供渔具租赁，适合休闲放松。', '垂钓园占地30亩，养殖有鲫鱼、草鱼、鲤鱼等常见鱼种。提供渔具租赁服务，现场可加工渔获。配套有林下烧烤区，可自带食材烧烤。开放时间：7:00-18:00', 40.00, '元/人', '/images/spots/fishing.jpg', '基地西区F栋', 4.2, 19);

-- 检查并插入民宿（民宿预订 HOMESTAY）
INSERT IGNORE INTO `scenic_spot` (`name`, `type`, `description`, `detail`, `price`, `price_unit`, `image_url`, `address`, `rating`, `review_count`) VALUES
('田园民宿-大床房', 'SCENIC', '乡村田园风格精品民宿，环境清幽，设施齐全，体验田园生活。', '设施：独立卫浴、空调、WiFi、观景阳台\n面积：35㎡\n床型：1.8m大床\n含双人早餐\n特色：窗外即为农田景观，夜晚可看星空\n入住时间：14:00  退房时间：12:00', 288.00, '元/晚', '/images/spots/homestay.jpg', '基地南区别墅区', 4.4, 23),
('田园民宿-双床房', 'SCENIC', '适合家庭出游的双床房，宽敞舒适，推窗即是田园风光。', '设施：独立卫浴、空调、WiFi、儿童游乐区\n面积：45㎡\n床型：1.5m双床\n含三人早餐\n特色：带独立小院，可烧烤\n入住时间：14:00  退房时间：12:00', 388.00, '元/晚', '/images/spots/homestay2.jpg', '基地南区别墅区', 4.5, 18),
('田园民宿-家庭套房', 'SCENIC', '两室一厅家庭套房，独立庭院，适合三代同游，尽享天伦之乐。', '设施：独立卫浴×2、空调、WiFi、独立庭院、秋千\n面积：80㎡\n床型：1.8m大床 + 1.5m双床\n含四人早餐\n特色：独立厨房可自助做饭，庭院可烧烤\n入住时间：14:00  退房时间：12:00', 588.00, '元/晚', '/images/spots/homestay3.jpg', '基地南区别墅区', 4.8, 12),
('田园民宿-独栋木屋', 'SCENIC', '森林中的独栋木屋，私密浪漫，适合情侣度假，感受自然野趣。', '设施：独立卫浴、空调、壁炉、星空天窗\n面积：50㎡\n床型：1.8m大床\n含双人浪漫晚餐\n特色：林间温泉泡池、观星平台\n入住时间：15:00  退房时间：11:00', 688.00, '元/晚', '/images/spots/homestay4.jpg', '基地北区森林区', 4.9, 15);

-- 修复旧数据中价格为空的问题
UPDATE `scenic_spot` SET `price` = 30.00, `price_unit` = '元/人' WHERE `name` = '生态果蔬园' AND `price` IS NULL;
UPDATE `scenic_spot` SET `price` = 25.00, `price_unit` = '元/人' WHERE `name` = '萌宠养殖乐园' AND `price` IS NULL;
UPDATE `scenic_spot` SET `price` = 20.00, `price_unit` = '元/人' WHERE `name` = '农耕文化体验馆' AND `price` IS NULL;
UPDATE `scenic_spot` SET `price` = 50.00, `price_unit` = '元/斤' WHERE `name` = '有机草莓' AND `price` IS NULL;
UPDATE `scenic_spot` SET `price` = 2.00,  `price_unit` = '元/枚' WHERE `name` = '散养土鸡蛋' AND `price` IS NULL;
UPDATE `scenic_spot` SET `price` = 88.00, `price_unit` = '元/人' WHERE `name` = '春耕研学营' AND `price` IS NULL;

-- 检查并插入新农产品（采摘预约 PICKING）
INSERT IGNORE INTO `scenic_spot` (`name`, `type`, `description`, `detail`, `price`, `price_unit`, `image_url`, `address`, `rating`, `review_count`) VALUES
('有机蓝莓', 'PRODUCT', '引进优质蓝莓品种，果粉饱满，花青素含量高，健康美味。', '品种：蓝丰、公爵\n种植方式：有机种植，人工除草\n特点：果粒大、甜度高、果粉厚\n最佳采摘期：5月-7月\n功效：富含花青素，护眼明目\n采摘价格：80元/斤', 80.00, '元/斤', '/images/spots/blueberry.jpg', '基地东区大棚2号', 4.7, 45),
('时令蔬菜礼包', 'PRODUCT', '当日采摘有机时蔬，品种随季节变化，新鲜直达餐桌。', '蔬菜品种随季节轮换：\n- 春季：菠菜、生菜、韭菜、小葱\n- 夏季：番茄、黄瓜、茄子、辣椒\n- 秋季：南瓜、萝卜、白菜、芹菜\n- 冬季：大白菜、胡萝卜、香菜、蒜苗\n每份礼包含5种时蔬，总重约5斤', 35.00, '元/份', '/images/spots/vegetables.jpg', '基地东区大棚3号', 4.3, 56),
('有机葡萄', 'PRODUCT', '引进阳光玫瑰、夏黑等优质品种，甜蜜多汁，可现场品尝采摘。', '品种：阳光玫瑰、夏黑、巨峰\n种植方式：大棚避雨栽培，有机种植\n特点：甜度高、果粒饱满、无核\n最佳采摘期：7月-9月\n价格含1斤自采葡萄，超出部分按斤计费', 60.00, '元/斤', '/images/spots/grape.jpg', '基地东区大棚5号', 4.6, 38);

-- 检查并插入新研学活动（研学预约 STUDY）
INSERT IGNORE INTO `scenic_spot` (`name`, `type`, `description`, `detail`, `price`, `price_unit`, `image_url`, `address`, `rating`, `review_count`) VALUES
('夏耘体验营', 'ACTIVITY', '暑期特色农耕体验，田间管理、蔬果采摘、昆虫观察，寓教于乐。', '课程内容：\n1. 田间管理知识讲解（30分钟）\n2. 蔬果采摘实践（60分钟）\n3. 昆虫观察与科普（40分钟）\n4. 自然笔记创作（30分钟）\n适合年龄：6-15岁\n成团人数：15人起\n费用：98元/人（含午餐和材料费）', 98.00, '元/人', '/images/spots/study-summer.jpg', '基地中心教学楼', 4.7, 28),
('秋收研学营', 'ACTIVITY', '金色秋收季，体验收割、打谷、晒粮等传统农事，感受丰收喜悦。', '课程内容：\n1. 秋收文化讲解（20分钟）\n2. 水稻收割体验（60分钟）\n3. 传统打谷、碾米（40分钟）\n4. 稻草人DIY制作（30分钟）\n适合年龄：8-18岁\n成团人数：20人起\n费用：108元/人（含午餐和材料费）', 108.00, '元/人', '/images/spots/study-autumn.jpg', '基地中心教学楼', 4.8, 22),
('小小农夫一日营', 'ACTIVITY', '全天沉浸式农耕体验，从播种到收获，当一天快乐的小农夫。', '课程内容：\n1. 晨间农事劳作（60分钟）\n2. 动物喂养体验（40分钟）\n3. 田园午餐（含有机餐食）\n4. 手工磨豆腐（40分钟）\n5. 蔬菜采摘带回家（30分钟）\n适合年龄：6-12岁\n成团人数：10人起\n费用：168元/人（含午餐、材料费和1斤自采蔬菜）', 168.00, '元/人', '/images/spots/study-farmer.jpg', '基地中心教学楼', 4.9, 16);

SET SQL_SAFE_UPDATES = 1;

SELECT '✅ 数据库迁移 v2→v3 完成！新增 3个景点 + 2个民宿 + 3个采摘 + 3个研学活动' AS result;
