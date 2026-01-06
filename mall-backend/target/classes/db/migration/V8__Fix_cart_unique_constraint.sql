-- ============================================
-- 修复购物车表唯一键约束问题
-- 问题：逻辑删除场景下，uk_user_product (user_id, product_id, deleted) 会导致冲突
-- 解决方案：移除 deleted 字段，改为只使用 (user_id, product_id)
-- ============================================

-- 1. 合并重复的活跃记录（如果有同一用户+商品的多个未删除记录）
-- 将数量累加到ID最大的记录上
UPDATE cart c1
INNER JOIN cart c2 ON c1.user_id = c2.user_id AND c1.product_id = c2.product_id AND c1.id < c2.id AND c1.deleted = 0 AND c2.deleted = 0
SET c2.quantity = c2.quantity + c1.quantity,
    c2.total_price = c2.product_price * (c2.quantity + c1.quantity);

-- 2. 删除重复的活跃记录（保留ID最大的）
DELETE c1 FROM cart c1
INNER JOIN cart c2
WHERE c1.user_id = c2.user_id
  AND c1.product_id = c2.product_id
  AND c1.id < c2.id
  AND c1.deleted = 0;

-- 3. 清理已删除的历史记录
DELETE FROM cart WHERE deleted = 1;

-- 4. 先删除旧的可能存在的唯一键约束（包含 deleted 字段的版本）
SET @sql = 'ALTER TABLE `cart` DROP INDEX `uk_user_product`';
SET @check = (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'cart' AND index_name = 'uk_user_product');
SET @sql = IF(@check > 0, @sql, 'SELECT ''Old index does not exist'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 5. 创建新的唯一键约束（不包含 deleted 字段）
SET @sql = 'ALTER TABLE `cart` ADD UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)';
SET @check = (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'cart' AND index_name = 'uk_user_product');
SET @sql = IF(@check = 0, @sql, 'SELECT ''New index already exists'' AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
