-- ============================================
-- 插入默认商品分类数据
-- 版本: V10
-- 说明: 预置电商常用分类，包括三级分类结构
--       使用幂等性操作，支持重复执行
-- ============================================

-- 一级分类数据（8个大类）
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(1, '电子产品', 'https://example.com/icons/electronics.png', 0, 1, 1, 1, NOW(), NOW(), 0),
(2, '家用电器', 'https://example.com/icons/appliances.png', 0, 1, 2, 1, NOW(), NOW(), 0),
(3, '服装服饰', 'https://example.com/icons/clothing.png', 0, 1, 3, 1, NOW(), NOW(), 0),
(4, '食品饮料', 'https://example.com/icons/food.png', 0, 1, 4, 1, NOW(), NOW(), 0),
(5, '美妆护肤', 'https://example.com/icons/beauty.png', 0, 1, 5, 1, NOW(), NOW(), 0),
(6, '家居生活', 'https://example.com/icons/home.png', 0, 1, 6, 1, NOW(), NOW(), 0),
(7, '母婴用品', 'https://example.com/icons/baby.png', 0, 1, 7, 1, NOW(), NOW(), 0),
(8, '运动户外', 'https://example.com/icons/sports.png', 0, 1, 8, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 二级分类数据 - 电子产品
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(11, '手机', NULL, 1, 2, 1, 1, NOW(), NOW(), 0),
(12, '电脑办公', NULL, 1, 2, 2, 1, NOW(), NOW(), 0),
(13, '摄影摄像', NULL, 1, 2, 3, 1, NOW(), NOW(), 0),
(14, '智能设备', NULL, 1, 2, 4, 1, NOW(), NOW(), 0),
(15, '影音娱乐', NULL, 1, 2, 5, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 二级分类数据 - 家用电器
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(21, '大家电', NULL, 2, 2, 1, 1, NOW(), NOW(), 0),
(22, '小家电', NULL, 2, 2, 2, 1, NOW(), NOW(), 0),
(23, '厨房电器', NULL, 2, 2, 3, 1, NOW(), NOW(), 0),
(24, '生活电器', NULL, 2, 2, 4, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 二级分类数据 - 服装服饰
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(31, '男装', NULL, 3, 2, 1, 1, NOW(), NOW(), 0),
(32, '女装', NULL, 3, 2, 2, 1, NOW(), NOW(), 0),
(33, '内衣', NULL, 3, 2, 3, 1, NOW(), NOW(), 0),
(34, '鞋靴', NULL, 3, 2, 4, 1, NOW(), NOW(), 0),
(35, '箱包', NULL, 3, 2, 5, 1, NOW(), NOW(), 0),
(36, '配件', NULL, 3, 2, 6, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 二级分类数据 - 食品饮料
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(41, '零食', NULL, 4, 2, 1, 1, NOW(), NOW(), 0),
(42, '酒水', NULL, 4, 2, 2, 1, NOW(), NOW(), 0),
(43, '饮料', NULL, 4, 2, 3, 1, NOW(), NOW(), 0),
(44, '茶叶', NULL, 4, 2, 4, 1, NOW(), NOW(), 0),
(45, '生鲜', NULL, 4, 2, 5, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 二级分类数据 - 美妆护肤
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(51, '面部护理', NULL, 5, 2, 1, 1, NOW(), NOW(), 0),
(52, '彩妆', NULL, 5, 2, 2, 1, NOW(), NOW(), 0),
(53, '香水', NULL, 5, 2, 3, 1, NOW(), NOW(), 0),
(54, '男士护理', NULL, 5, 2, 4, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 二级分类数据 - 家居生活
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(61, '家具', NULL, 6, 2, 1, 1, NOW(), NOW(), 0),
(62, '家纺', NULL, 6, 2, 2, 1, NOW(), NOW(), 0),
(63, '灯具', NULL, 6, 2, 3, 1, NOW(), NOW(), 0),
(64, '生活日用', NULL, 6, 2, 4, 1, NOW(), NOW(), 0),
(65, '清洁用品', NULL, 6, 2, 5, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 二级分类数据 - 母婴用品
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(71, '奶粉', NULL, 7, 2, 1, 1, NOW(), NOW(), 0),
(72, '喂养用品', NULL, 7, 2, 2, 1, NOW(), NOW(), 0),
(73, '尿裤湿巾', NULL, 7, 2, 3, 1, NOW(), NOW(), 0),
(74, '婴童服饰', NULL, 7, 2, 4, 1, NOW(), NOW(), 0),
(75, '玩具', NULL, 7, 2, 5, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 二级分类数据 - 运动户外
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(81, '运动服饰', NULL, 8, 2, 1, 1, NOW(), NOW(), 0),
(82, '运动鞋', NULL, 8, 2, 2, 1, NOW(), NOW(), 0),
(83, '户外装备', NULL, 8, 2, 3, 1, NOW(), NOW(), 0),
(84, '健身器材', NULL, 8, 2, 4, 1, NOW(), NOW(), 0),
(85, '体育用品', NULL, 8, 2, 5, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 三级分类数据 - 手机
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(111, '智能手机', NULL, 11, 3, 1, 1, NOW(), NOW(), 0),
(112, '功能手机', NULL, 11, 3, 2, 1, NOW(), NOW(), 0),
(113, '手机配件', NULL, 11, 3, 3, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 三级分类数据 - 电脑办公
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(121, '笔记本', NULL, 12, 3, 1, 1, NOW(), NOW(), 0),
(122, '台式机', NULL, 12, 3, 2, 1, NOW(), NOW(), 0),
(123, '平板电脑', NULL, 12, 3, 3, 1, NOW(), NOW(), 0),
(124, '外设产品', NULL, 12, 3, 4, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 三级分类数据 - 大家电
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(211, '冰箱', NULL, 21, 3, 1, 1, NOW(), NOW(), 0),
(212, '洗衣机', NULL, 21, 3, 2, 1, NOW(), NOW(), 0),
(213, '空调', NULL, 21, 3, 3, 1, NOW(), NOW(), 0),
(214, '电视', NULL, 21, 3, 4, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 三级分类数据 - 男装
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(311, 'T恤', NULL, 31, 3, 1, 1, NOW(), NOW(), 0),
(312, '衬衫', NULL, 31, 3, 2, 1, NOW(), NOW(), 0),
(313, '裤子', NULL, 31, 3, 3, 1, NOW(), NOW(), 0),
(314, '夹克', NULL, 31, 3, 4, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);

-- 三级分类数据 - 女装
INSERT INTO `category` (`id`, `name`, `icon`, `parent_id`, `level`, `sort`, `status`, `create_time`, `update_time`, `deleted`) VALUES
(321, '连衣裙', NULL, 32, 3, 1, 1, NOW(), NOW(), 0),
(322, '上衣', NULL, 32, 3, 2, 1, NOW(), NOW(), 0),
(323, '裤子', NULL, 32, 3, 3, 1, NOW(), NOW(), 0),
(324, '裙子', NULL, 32, 3, 4, 1, NOW(), NOW(), 0)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`), `sort` = VALUES(`sort`);
