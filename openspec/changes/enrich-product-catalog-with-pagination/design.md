# Design: 商品目录数据丰富与主页分页

## Context

### 当前状态
- 数据库已有 V10 迁移脚本，建立了三级分类结构（8个一级分类，约40个二级分类，约20个三级分类）
- test-data.sql 包含约50件商品，但分类ID与V10不匹配
- 主页 `home.vue` 硬编码 pageSize=12，只加载12个商品

### 技术约束
- 使用 Flyway 管理数据库迁移，脚本必须幂等
- 分类ID必须与V10脚本中定义的分类ID一致
- 前端使用 Vue 3 + Element Plus，已有 Pagination 组件可用

## Goals / Non-Goals

### Goals
1. 创建1000件真实商品数据，分类结构符合电商逻辑
2. 主页实现分页功能，支持浏览所有商品
3. 保持分类筛选与分页功能的兼容性

### Non-Goals
- 不修改分类表结构（已有V10脚本定义）
- 不改变商品表 schema
- 不实现无限滚动（用户明确选择分页）

## Decisions

### 1. 分类结构设计
基于真实电商分类，扩充V10的分类结构：

**一级分类（12个）**：
- 电子产品 (id=1)
- 家用电器 (id=2)
- 服装服饰 (id=3)
- 食品饮料 (id=4)
- 美妆护肤 (id=5)
- 家居生活 (id=6)
- 母婴用品 (id=7)
- 运动户外 (id=8)
- **图书文娱** (id=9) - 新增
- **汽车用品** (id=10) - 新增
- **医疗保健** (id=11) - 新增
- **数码配件** (id=12) - 新增

**分类ID分配规则**：
- 一级分类: 1-12
- 二级分类: {一级分类ID}1-{一级分类ID}8 (例如: 电子产品二级分类为11-18)
- 三级分类: {二级分类ID}1-{二级分类ID}5 (例如: 智能手机三级分类为111-115)

### 2. 商品数据生成策略
- 每个三级分类分配 10-20 件商品
- 使用真实品牌（Apple、华为、小米、Nike、Adidas等）
- 价格范围：10元 - 20000元，符合商品类别
- 使用 picsum.photos 生成随机商品图片
- 商品名称格式："{品牌} {商品名} {规格/特征}"

### 3. 前端分页实现
- 使用 Element Plus `<el-pagination>` 组件
- 分页参数：
  - `page-size`: 每页显示数量（默认24，可选12/36/48/72）
  - `page-sizes`: [12, 24, 36, 48, 72]
  - `layout`: "total, sizes, prev, pager, next, jumper"
  - `background`: true
- 响应式：在 `watch` 中监听 `currentPage` 和 `pageSize` 变化
- 保持分类筛选：`loadProducts` 函数接收 categoryId 参数

### 4. 后端分页支持
- 后端已支持分页（`ProductController.page` 接受 pageNum 和 pageSize）
- 无需修改后端代码

## Risks / Trade-offs

### Risk: 数据库迁移执行时间
- **风险**: 插入1000条记录可能导致迁移执行时间较长
- **缓解**: 批量插入，每100条提交一次；使用 `INSERT ... VALUES (...), (...), ...` 语法

### Risk: 分类ID冲突
- **风险**: 新增分类ID可能与现有数据冲突
- **缓解**: 使用预留的ID段（9-12用于新的一级分类，91-98用于图书文娱二级分类等）

### Trade-off: 分页 vs 无限滚动
- **选择**: 分页（用户明确选择）
- **权衡**: 分页需要用户点击翻页，但提供更好的性能和可控性

## Migration Plan

### 步骤

1. **创建 V12 迁移脚本**
   ```bash
   mall-backend/src/main/resources/db/migration/V12__Insert_comprehensive_product_data.sql
   ```

2. **清空现有商品数据**（可选）
   ```sql
   DELETE FROM product WHERE id > 0;
   ```

3. **插入新的一级分类**（9-12）
   ```sql
   INSERT INTO category ... ON DUPLICATE KEY UPDATE ...
   ```

4. **插入二级分类**
   ```sql
   INSERT INTO category ... ON DUPLICATE KEY UPDATE ...
   ```

5. **插入三级分类**
   ```sql
   INSERT INTO category ... ON DUPLICATE KEY UPDATE ...
   ```

6. **插入1000件商品**
   ```sql
   INSERT INTO product ...;
   ```

7. **修改前端主页**
   - 修改 `mall-frontend/src/pages/home.vue`
   - 添加分页组件
   - 更新 `loadProducts` 函数

8. **重启应用**
   ```bash
   cd mall-backend && mvn spring-boot:run
   cd mall-frontend && npm run dev
   ```

### Rollback
```sql
-- 回滚迁移
DELETE FROM product WHERE id >= 1000;
DELETE FROM category WHERE id >= 9 AND id < 100;
```

## Open Questions

无。
