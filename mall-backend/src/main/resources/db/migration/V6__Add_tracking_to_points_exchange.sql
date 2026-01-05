-- ============================================
-- 添加积分兑换记录表的物流相关字段
-- ============================================
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;
SET character_set_results = utf8mb4;

-- 添加物流相关字段到积分兑换记录表
ALTER TABLE `points_exchange`
ADD COLUMN `tracking_number` VARCHAR(100) COMMENT '物流单号',
ADD COLUMN `ship_time` DATETIME COMMENT '发货时间',
ADD COLUMN `complete_time` DATETIME COMMENT '完成时间';
