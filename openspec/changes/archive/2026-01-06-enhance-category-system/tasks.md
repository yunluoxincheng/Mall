# 实施任务清单

## 阶段1：后端API完善

### 任务1.1：实现分类面包屑查询接口
**描述**：在 `CategoryController` 中添加根据分类ID查询面包屑路径的接口

**文件**：
- `mall-backend/src/main/java/org/ruikun/controller/CategoryController.java`
- `mall-backend/src/main/java/org/ruikun/service/ICategoryService.java`
- `mall-backend/src/main/java/org/rukun/service/impl/CategoryServiceImpl.java`

**验收标准**：
- [x] 接口路径：`GET /api/category/breadcrumb/{id}`
- [x] 返回从一级分类到当前分类的完整路径
- [x] 按级别顺序返回：[{id:1,name:"电子产品"}, {id:11,name:"手机"}, {id:111,name:"智能手机"}]
- [x] 处理分类不存在的情况，返回404错误

**实施步骤**：
1. ✅ 在 `ICategoryService` 中添加方法签名：`List<CategoryVO> getCategoryBreadcrumb(Long id)`
2. ✅ 在 `CategoryServiceImpl` 中实现递归查询父分类的逻辑
3. ✅ 在 `CategoryController` 中添加接口端点
4. ✅ 更新 API 文档

---

### 任务1.2：验证现有分类接口
**描述**：确保现有分类查询接口正常工作

**文件**：
- `mall-backend/src/main/java/org/ruikun/controller/CategoryController.java`

**验收标准**：
- [x] `GET /api/category/tree` 返回完整三级分类树
- [x] `GET /api/category/{id}` 返回分类详情
- [x] `GET /api/category/level/{level}` 返回指定级别分类列表

---

## 阶段2：前端API实现

### 任务2.1：添加分类相关API函数
**描述**：在 `manager.js` 中添加所有分类相关的API函数

**文件**：
- `mall-frontend/src/api/manager.js`

**验收标准**：
- [x] 添加 `getCategoryTree()` 函数
- [x] 添加 `getCategoryDetail(id)` 函数
- [x] 添加 `getCategoryBreadcrumb(id)` 函数
- [x] 添加 `getCategoryProducts(id, params)` 函数（商品列表按分类筛选）

**代码示例**：
```javascript
// 分类模块 API
export function getCategoryTree() {
    return axios.get('/category/tree')
}

export function getCategoryDetail(id) {
    return axios.get(`/category/${id}`)
}

export function getCategoryBreadcrumb(id) {
    return axios.get(`/category/breadcrumb/${id}`)
}

export function getCategoryProducts(categoryId, params) {
    return axios.get('/product/page', {
        params: { ...params, categoryId }
    })
}
```

---

## 阶段3：前端组件集成

### 任务3.1：验证分类页面组件
**描述**：确保 `Category.vue` 页面能正常工作

**文件**：
- `mall-frontend/src/pages/Category.vue`
- `mall-frontend/src/router/index.js`

**验收标准**：
- [x] 访问 `/category/:id` 路由能正常显示页面
- [x] 分类面包屑正确显示
- [x] 商品列表按分类筛选
- [x] 分页功能正常

---

### 任务3.2：首页分类导航悬停式改造
**描述**：将首页硬编码分类替换为 `CategoryHoverNav` 组件，实现悬停展开三级分类的电商式导航

**文件**：
- `mall-frontend/src/pages/home.vue`
- `mall-frontend/src/components/CategoryHoverNav.vue`

**验收标准**：
- [x] 移除硬编码的 `categories` 数组（第337-347行）
- [x] 引入 `CategoryHoverNav` 组件替换现有的分类导航区域（第70-80行）
- [x] 鼠标悬停一级分类时，显示悬浮面板
- [x] 悬停面板左侧显示二级分类列表
- [x] 悬停二级分类时，右侧显示三级分类网格
- [x] 点击任意级别分类，跳转到 `/category/{id}` 页面
- [x] 保持首页现有左侧分类栏的宽度（200px）和布局
- [x] 悬停面板样式与首页设计风格一致
- [x] 鼠标移出后延迟200ms自动隐藏面板

**实施步骤**：
1. 在 `home.vue` 中导入 `CategoryHoverNav` 组件
2. 替换现有的 `.category-nav` 区域为 `<CategoryHoverNav>` 组件
3. 添加 `@select` 事件处理，跳转到分类页面
4. 调整组件样式，匹配首页现有设计：
   - 分类项高度、字体大小、颜色与原设计一致
   - 悬停面板定位在分类栏右侧
   - 使用毛玻璃背景和阴影效果
5. 测试悬停交互和点击跳转功能

**代码修改示例**：

**原代码（第70-80行）**：
```vue
<div class="category-nav">
  <div
    class="category-item"
    v-for="(cat, index) in categories"
    :key="index"
    @click="handleCategoryClick(cat)"
  >
    {{ cat }}
  </div>
</div>
```

**新代码**：
```vue
<div class="category-nav">
  <CategoryHoverNav
    mode="navigation"
    @select="handleCategorySelect"
  />
</div>
```

**脚本部分添加**：
```javascript
import CategoryHoverNav from '@/components/CategoryHoverNav.vue'

const handleCategorySelect = (category) => {
  router.push(`/category/${category.id}`)
}
```

**样式调整**：
```css
/* 调整 CategoryHoverNav 的容器样式 */
.category-nav :deep(.category-hover-nav) {
  width: 100%;
  height: 100%;
}

/* 悬停面板定位在分类栏右侧 */
.category-nav :deep(.category-float-panel) {
  left: 100%;
  top: 0;
  margin-left: 5px;
  max-height: 400px;
  overflow-y: auto;
}

/* 保持分类项原有样式 */
.category-nav :deep(.category-item) {
  flex: 1;
  display: flex;
  align-items: center;
  padding: 0 20px;
  font-size: 14px;
  color: #303133;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 3px solid transparent;
}

.category-nav :deep(.category-item:hover) {
  background: linear-gradient(90deg, #fff5f0 0%, #fff 100%);
  color: #ff6a00;
  border-left-color: #ff6a00;
}
```

---

## 阶段4：文档更新

### 任务4.1：更新API文档
**描述**：在 `API.md` 中补充新增的分类接口文档

**文件**：
- `mall-backend/docs/API.md`

**验收标准**：
- [x] 添加 `GET /api/category/breadcrumb/{id}` 接口文档
- [x] 包含请求参数、响应示例、错误处理说明

---

## 阶段5：测试验证

### 任务5.1：功能测试
**描述**：端到端测试分类功能

**验收标准**：
- [ ] 浏览器访问首页，分类导航正常显示
- [ ] 鼠标悬停分类，能看到完整的二级、三级分类
- [ ] 点击某个三级分类，跳转到商品列表页
- [ ] 商品列表页顶部显示正确的面包屑导航
- [ ] 商品列表只显示该分类下的商品
- [ ] 点击面包屑的上级分类，能正确跳转

---

### 任务5.2：数据验证
**描述**：验证现有商品数据与分类的关联

**验收标准**：
- [ ] 检查数据库中商品的 `category_id` 字段
- [ ] 确认 `category_id` 对应的分类存在
- [ ] 对于无效的 `category_id`，更新为有效的分类ID或NULL

---

## 依赖关系图

```
任务1.1 (后端面包屑接口)
    ↓
任务2.1 (前端API函数) ← 任务1.2 (验证现有接口)
    ↓
任务3.1 (验证分类页面)
    ↓
任务3.2 (首页分类悬停式改造) [核心任务]
    ↓
任务5.1 (功能测试)
    ↑
任务4.1 (更新API文档) ← 任务5.2 (数据验证)
```

## 预计工作量

| 阶段 | 任务数 | 预计工作量 |
|------|--------|------------|
| 阶段1：后端API完善 | 2 | 30分钟 |
| 阶段2：前端API实现 | 1 | 15分钟 |
| 阶段3：前端组件集成 | 2 | 75分钟 |
| 阶段4：文档更新 | 1 | 15分钟 |
| 阶段5：测试验证 | 2 | 30分钟 |
| **总计** | **8** | **约2.75小时** |

**注意**：任务3.2（首页分类悬停式改造）从可选任务升级为核心任务，预计工作量增加到60分钟

## 回滚计划

如果实施过程中出现问题：
1. 后端接口问题：回退到原有接口，不影响现有功能
2. 前端API问题：从 git 版本控制恢复 `manager.js` 文件
3. 首页集成问题：移除 `CategoryHoverNav` 组件引用
