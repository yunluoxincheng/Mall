-- ============================================
-- 修复商品分类ID，使其与V10分类数据匹配
-- 版本: V11
-- ============================================

-- 更新手机类商品 category_id: 6 -> 11
UPDATE product SET category_id = 11 WHERE category_id = 6;

-- 更新电脑类商品 category_id: 7 -> 12 (电脑办公)
UPDATE product SET category_id = 12 WHERE category_id = 7;

-- 更新平板类商品 category_id: 8 -> 123 (平板电脑，三级分类)
UPDATE product SET category_id = 123 WHERE category_id = 8;

-- 更新耳机类商品 category_id: 9 -> 14 (智能设备)
UPDATE product SET category_id = 14 WHERE category_id = 9;

-- 更新智能手表类商品 category_id: 10 -> 14 (智能设备)
UPDATE product SET category_id = 14 WHERE category_id = 10;

-- 更新男装类商品 category_id: 11 -> 311 (T恤，三级分类)
UPDATE product SET category_id = 311 WHERE category_id = 11;

-- 更新女装类商品 category_id: 12 -> 321 (连衣裙，三级分类)
UPDATE product SET category_id = 321 WHERE category_id = 12;

-- 更新运动鞋类商品 category_id: 13 -> 82 (运动鞋，二级分类)
UPDATE product SET category_id = 82 WHERE category_id = 13;

-- 更新零食类商品 category_id: 15 -> 41 (零食，二级分类)
UPDATE product SET category_id = 41 WHERE category_id = 15;

-- 更新饮料类商品 category_id: 16 -> 43 (饮料，二级分类)
UPDATE product SET category_id = 43 WHERE category_id = 16;

-- 更新生鲜类商品 category_id: 17 -> 45 (生鲜，二级分类)
UPDATE product SET category_id = 45 WHERE category_id = 17;

-- 更新厨房用品类商品 category_id: 18 -> 62 (家纺，二级分类，或映射到更合适的)
UPDATE product SET category_id = 65 WHERE category_id = 18;

-- 更新护肤品类商品 category_id: 21 -> 51 (面部护理，二级分类)
UPDATE product SET category_id = 51 WHERE category_id = 21;

-- 验证更新结果
SELECT
    p.id,
    p.name,
    p.category_id,
    c.name as category_name,
    c.level as category_level
FROM product p
LEFT JOIN category c ON p.category_id = c.id
ORDER BY p.id
LIMIT 50;
