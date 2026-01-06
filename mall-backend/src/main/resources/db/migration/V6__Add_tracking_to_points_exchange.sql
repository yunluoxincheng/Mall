-- ============================================
-- 添加积分兑换记录表的物流相关字段
-- ============================================
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;

-- 添加物流相关字段到积分兑换记录表
-- 使用预处理语句实现幂等性，无需 DELIMITER
SET @sql = CONCAT('ALTER TABLE `points_exchange` ADD COLUMN `tracking_number` VARCHAR(100) COMMENT ''物流单号''');
SET @check = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'points_exchange' AND column_name = 'tracking_number');
SET @sql = IF(@check = 0, @sql, 'SELECT ''Column tracking_number already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = CONCAT('ALTER TABLE `points_exchange` ADD COLUMN `ship_time` DATETIME COMMENT ''发货时间''');
SET @check = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'points_exchange' AND column_name = 'ship_time');
SET @sql = IF(@check = 0, @sql, 'SELECT ''Column ship_time already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = CONCAT('ALTER TABLE `points_exchange` ADD COLUMN `complete_time` DATETIME COMMENT ''完成时间''');
SET @check = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'points_exchange' AND column_name = 'complete_time');
SET @sql = IF(@check = 0, @sql, 'SELECT ''Column complete_time already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
