-- ============================================
-- 经验值升级系统重构
-- 变更ID: refactor-member-experience-system
-- ============================================
-- 设置字符集为 utf8mb4，避免中文乱码
-- ============================================
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;

-- ============================================
-- 1. 修改 user 表，添加 experience 字段
-- ============================================
SET @sql = CONCAT('ALTER TABLE `user` ADD COLUMN `experience` INT NOT NULL DEFAULT 0 COMMENT ''经验值（用于会员等级提升，不会因兑换商品而减少）'' AFTER `points`');
SET @check = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'experience');
SET @sql = IF(@check = 0, @sql, 'SELECT ''Column experience already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 为 experience 字段添加索引以优化查询性能
SET @sql = 'CREATE INDEX idx_experience ON `user`(`experience`)';
SET @check = (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'user' AND index_name = 'idx_experience');
SET @sql = IF(@check = 0, @sql, 'SELECT ''Index idx_experience already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ============================================
-- 2. 初始化现有用户的经验值
-- 策略：将用户当前等级所需的最小积分设为初始经验值
-- 这样可以确保用户等级不会因数据迁移而下降
-- ============================================
UPDATE `user` u
SET `experience` = (
    SELECT COALESCE(ml.`min_points`, 0)
    FROM `member_level` ml
    WHERE ml.`level` = u.`level`
)
WHERE `experience` = 0;

-- ============================================
-- 3. 修改 member_level 表，添加经验区间字段
-- ============================================
SET @sql = CONCAT('ALTER TABLE `member_level` ADD COLUMN `min_experience` INT NOT NULL DEFAULT 0 COMMENT ''所需最小经验值'' AFTER `max_points`');
SET @check = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_level' AND column_name = 'min_experience');
SET @sql = IF(@check = 0, @sql, 'SELECT ''Column min_experience already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = CONCAT('ALTER TABLE `member_level` ADD COLUMN `max_experience` INT DEFAULT NULL COMMENT ''所需最大经验值（NULL表示最高等级）'' AFTER `min_experience`');
SET @check = (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'member_level' AND column_name = 'max_experience');
SET @sql = IF(@check = 0, @sql, 'SELECT ''Column max_experience already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 为经验区间字段添加索引
SET @sql = 'CREATE INDEX idx_experience_range ON `member_level`(`min_experience`, `max_experience`)';
SET @check = (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'member_level' AND index_name = 'idx_experience_range');
SET @sql = IF(@check = 0, @sql, 'SELECT ''Index idx_experience_range already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ============================================
-- 4. 迁移现有等级配置数据
-- 将积分区间复制到经验区间
-- ============================================
UPDATE `member_level` SET
    `min_experience` = `min_points`,
    `max_experience` = `max_points`;
