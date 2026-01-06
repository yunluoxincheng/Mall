# Tasks: 丰富商品目录数据并实现主页分页

## 0. 准备工作（数据备份）
- [ ] 0.1 **重要**：备份当前数据库（可选但推荐）
- [ ] 0.2 停止后端应用

## 1. 清理旧数据文件
- [x] 1.1 删除 `mall-backend/src/main/resources/db/migration/test-data.sql`
- [x] 1.2 删除 `mall-backend/src/main/resources/db/migration/V10__Insert_default_category_data.sql`
- [x] 1.3 删除 `mall-backend/src/main/resources/db/migration/V11__Fix_product_category_ids.sql`
- [x] 1.4 删除 target 目录中的对应文件（如果存在）

## 2. 数据库迁移脚本开发
- [x] 2.1 创建 `mall-backend/src/main/resources/db/migration/V12__Rebuild_category_and_product_data.sql`
- [x] 2.2 在脚本开头添加清空数据语句（DELETE FROM product; DELETE FROM category;）
- [x] 2.3 重置自增ID（ALTER TABLE ... AUTO_INCREMENT = 1;）
- [x] 2.4 定义一级分类（ID 1-12）：电子产品、家用电器、服装服饰、食品饮料、美妆护肤、家居生活、母婴用品、运动户外、图书文娱、汽车用品、医疗保健、数码配件
- [x] 2.5 定义二级分类（ID 13-72）：每个一级分类下5-8个二级分类，ID连续分配
- [x] 2.6 定义三级分类（ID 73-152）：主要二级分类下包含3-5个三级分类，ID连续分配
- [x] 2.7 生成1000件商品数据（ID 1-1000），覆盖所有分类，使用真实品牌和合理价格
- [x] 2.8 确保分类ID与商品category_id正确关联

## 3. 前端分页功能实现
- [x] 3.1 在 `mall-frontend/src/pages/home.vue` 中添加分页响应式变量（`currentPage`, `pageSize`, `total`）
- [x] 3.2 修改 `loadProducts` 函数，使用 `currentPage` 和 `pageSize` 作为分页参数，并保存返回的total
- [x] 3.3 添加 Element Plus `<el-pagination>` 组件到商品列表下方
- [x] 3.4 配置分页组件属性：page-sizes=[12,24,36,48,72], layout="total, sizes, prev, pager, next, jumper", background=true
- [x] 3.5 添加 `handlePageChange` 事件处理函数（@current-change）
- [x] 3.6 添加 `handleSizeChange` 事件处理函数（@size-change）
- [x] 3.7 确保分类筛选与分页功能兼容（切换分类时重置currentPage=1）
- [x] 3.8 添加分页切换时的平滑滚动到商品区域顶部

## 4. API文档更新
- [x] 4.1 在 `mall-backend/docs/API.md` 中更新商品分页查询接口说明
- [x] 4.2 明确 pageNum 和 pageSize 参数的默认值和可选范围
- [x] 4.3 添加分页响应示例（包含 total, pages 等字段的说明）

## 5. 测试验证
- [ ] 5.1 运行 `mvn clean spring-boot:run` 启动后端，观察 Flyway 迁移日志
- [ ] 5.2 验证数据库中分类ID从1开始连续，商品ID从1开始连续
- [ ] 5.3 验证数据库中包含1000件商品数据
- [ ] 5.4 启动前端 `npm run dev`，访问主页
- [ ] 5.5 验证分页组件显示正常，总商品数为1000
- [ ] 5.6 测试页码切换功能，验证商品列表更新
- [ ] 5.7 测试每页数量调整功能
- [ ] 5.8 测试分类筛选与分页的兼容性
- [ ] 5.9 验证分页组件样式与主页风格一致
