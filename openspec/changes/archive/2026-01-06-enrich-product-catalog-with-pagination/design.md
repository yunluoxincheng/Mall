# Design: 商品目录数据完整重建与主页分页

## Context

### 当前状态
- 数据库已有 V10 迁移脚本，建立了三级分类结构（8个一级分类，约40个二级分类，约20个三级分类）
- `test-data.sql` 包含约50件商品，但分类ID与V10不匹配
- V11 脚本尝试修复分类ID冲突，但未解决根本问题
- 主页 `home.vue` 硬编码 pageSize=12，只加载12个商品

### 问题根源
- 多个数据源（test-data.sql, V10, V11）导致数据版本混乱
- 分类ID不连续、不清晰，难以维护
- `test-data.sql` 不在 Flyway 管理范围

### 技术约束
- 使用 Flyway 管理数据库迁移，脚本必须幂等
- 前端使用 Vue 3 + Element Plus，已有 Pagination 组件可用

## Goals / Non-Goals

### Goals
1. 统一数据源，只保留 Flyway 管理的迁移脚本
2. 重建分类和商品数据，ID从1开始，清晰连续
3. 创建200件真实商品数据，分类结构符合电商逻辑
4. 主页实现分页功能，支持浏览所有商品

### Non-Goals
- 不修改表结构（已有V1脚本定义）
- 不实现无限滚动（用户明确选择分页）

## Decisions

### 1. 数据清理策略
**删除以下文件**：
- `test-data.sql` - 不在 Flyway 管理，数据ID混乱
- `V10__Insert_default_category_data.sql` - 将由 V12 替代
- `V11__Fix_product_category_ids.sql` - 将由 V12 替代

**原因**：
- 消除多数据源混乱
- 避免ID冲突（V10使用ID 1-129，test-data使用不同ID段）
- 简化维护，单一数据源

### 2. 分类结构设计（ID从1开始）

**一级分类（12个，ID: 1-12）**：
1. 电子产品
2. 家用电器
3. 服装服饰
4. 食品饮料
5. 美妆护肤
6. 家居生活
7. 母婴用品
8. 运动户外
9. 图书文娱
10. 汽车用品
11. 医疗保健
12. 数码配件

**二级分类（约60个，ID: 13-72）**：
- 每个一级分类下5-8个二级分类
- ID连续分配，例如：电子产品二级分类为13-18，家用电器为19-25

**三级分类（约80个，ID: 73-152）**：
- 主要二级分类下包含3-5个三级分类
- ID连续分配，例如：手机下三级分类为73-77

**分类ID分配表**：
```
一级分类: 1 - 12
二级分类: 13 - 72
三级分类: 73 - 152
```

### 3. 商品数据生成策略
- 商品ID从1开始，连续到200
- 每个三级分类分配 2-5 件商品
- 使用真实品牌（Apple、华为、小米、Nike、Adidas、优衣库等）
- 价格范围：10元 - 20000元，符合商品类别
- 使用 picsum.photos 生成随机商品图片
- 商品名称格式："{品牌} {商品名} {规格/特征}"

### 4. V12 迁移脚本结构
```sql
-- V12__Rebuild_category_and_product_data.sql

-- 1. 清空现有数据
DELETE FROM product;
DELETE FROM category;
ALTER TABLE product AUTO_INCREMENT = 1;
ALTER TABLE category AUTO_INCREMENT = 1;

-- 2. 插入一级分类 (ID: 1-12)
INSERT INTO category (id, name, ...) VALUES
(1, '电子产品', ...),
(2, '家用电器', ...),
...

-- 3. 插入二级分类 (ID: 13-72)
INSERT INTO category (id, name, parent_id, ...) VALUES
(13, '手机', 1, ...),
(14, '电脑', 1, ...),
...

-- 4. 插入三级分类 (ID: 73-152)
INSERT INTO category (id, name, parent_id, ...) VALUES
(73, '智能手机', 13, ...),
...

-- 5. 插入200件商品 (ID: 1-200)
INSERT INTO product (id, name, category_id, ...) VALUES
(1, 'iPhone 15 Pro...', 73, ...),
(2, '华为 Mate 60...', 73, ...),
...
```

### 5. 前端分页实现
- 使用 Element Plus `<el-pagination>` 组件
- 分页参数：
  - `page-size`: 每页显示数量（默认24，可选12/36/48/72）
  - `page-sizes`: [12, 24, 36, 48, 72]
  - `layout`: "total, sizes, prev, pager, next, jumper"
  - `background`: true
- 响应式：在 `watch` 中监听 `currentPage` 和 `pageSize` 变化
- 保持分类筛选：`loadProducts` 函数接收 categoryId 参数

### 6. 后端分页支持
- 后端已支持分页（`ProductController.page` 接受 pageNum 和 pageSize）
- 无需修改后端代码

## Risks / Trade-offs

### Risk: 数据完全丢失
- **风险**: 删除现有数据无法恢复
- **缓解**: 在文档中明确说明，建议执行前备份数据库

### Risk: 数据库迁移执行时间
- **风险**: 插入200条记录可能导致迁移执行时间较长
- **缓解**: 批量插入，使用 `INSERT ... VALUES (...), (...), ...` 语法

### Trade-off: 数据完整性 vs 便捷性
- **选择**: 完全重建数据
- **权衡**: 丢失现有测试数据，但获得清晰连续的ID体系和单一数据源

## Migration Plan

### 步骤

1. **删除旧数据文件**（手动操作）
   ```bash
   rm mall-backend/src/main/resources/db/migration/test-data.sql
   rm mall-backend/src/main/resources/db/migration/V10__Insert_default_category_data.sql
   rm mall-backend/src/main/resources/db/migration/V11__Fix_product_category_ids.sql
   rm mall-backend/target/classes/db/migration/test-data.sql  # 如果存在
   rm mall-backend/target/classes/db/migration/V10__Insert_default_category_data.sql
   rm mall-backend/target/classes/db/migration/V11__Fix_product_category_ids.sql
   ```

2. **创建 V12 迁移脚本**
   ```bash
   touch mall-backend/src/main/resources/db/migration/V12__Rebuild_category_and_product_data.sql
   ```

3. **编辑 V12 脚本内容**
   - 清空数据
   - 插入分类（一级、二级、三级）
   - 插入200件商品

4. **修改前端主页**
   - 修改 `mall-frontend/src/pages/home.vue`
   - 添加分页组件
   - 更新 `loadProducts` 函数

5. **清理 Flyway 历史记录**（可选）
   ```sql
   -- 如果需要完全重置 Flyway
   DELETE FROM flyway_schema_history WHERE version IN ('10', '11');
   INSERT INTO flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success)
   VALUES (1, '12', 'Rebuild category and product data', 'SQL', 'V12__Rebuild_category_and_product_data.sql', ..., 'root', NOW(), 1000, 1);
   ```

6. **重启应用**
   ```bash
   cd mall-backend && mvn clean spring-boot:run
   cd mall-frontend && npm run dev
   ```

### Rollback
如需恢复旧数据：
1. 从备份恢复数据库
2. 恢复删除的迁移文件
3. 清理 Flyway 历史中的 V12 记录

## Open Questions

无。
