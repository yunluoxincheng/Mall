-- V13: 修复分类表的 status 字段
-- V12 迁移脚本没有设置 status 值，导致默认为 NULL
-- 本脚本将所有现有分类的 status 设置为 1（启用状态）

-- 更新所有分类的 status 为 1（启用）
UPDATE category SET status = 1 WHERE status IS NULL;

-- 确保 status 字段有默认值
ALTER TABLE category MODIFY COLUMN status INT DEFAULT 1 COMMENT '状态：0-禁用 1-启用';
