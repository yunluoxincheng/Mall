# Spec: Category Frontend APIs

## ADDED Requirements

### Requirement: 前端分类API函数集
`src/api/manager.js` SHALL 提供完整的分类相关API函数，支持前端组件正常调用。

#### Scenario: 获取分类树数据
**GIVEN** 后端接口 `GET /api/category/tree` 正常工作

**WHEN** 前端组件调用 `getCategoryTree()` 函数

**THEN** 系统 SHALL 返回 Promise 对象，解析后包含：
```javascript
{
  success: true,
  data: [
    {
      id: 1,
      name: "电子产品",
      icon: "...",
      level: 1,
      children: [
        {
          id: 11,
          name: "手机",
          level: 2,
          children: [...]
        }
      ]
    }
  ]
}
```

#### Scenario: 获取分类详情
**GIVEN** 后端接口 `GET /api/category/{id}` 正常工作

**WHEN** 前端组件调用 `getCategoryDetail(111)` 函数

**THEN** 系统 SHALL 返回包含分类ID 111 的详细信息的 Promise

#### Scenario: 获取分类面包屑
**GIVEN** 后端接口 `GET /api/category/breadcrumb/{id}` 正常工作

**WHEN** 前端组件调用 `getCategoryBreadcrumb(111)` 函数

**THEN** 系统 SHALL 返回从顶级到当前分类路径的 Promise

#### Scenario: 按分类获取商品列表
**GIVEN** 后端接口 `GET /api/product/page?categoryId=111` 正常工作

**WHEN** 前端组件调用 `getCategoryProducts(111, { pageNum: 1, pageSize: 20 })` 函数

**THEN** 系统 SHALL 返回指定分类下商品列表的 Promise

---

### Requirement: API函数命名规范
所有新增的API函数 SHALL 遵循现有的命名规范，使用 camelCase 格式。

#### Scenario: 验证函数命名
**WHEN** 查看 `manager.js` 中的分类相关函数

**THEN** 所有函数名称 SHALL 符合以下模式：
- `getCategoryTree()` - 获取分类树
- `getCategoryDetail(id)` - 获取分类详情
- `getCategoryBreadcrumb(id)` - 获取分类面包屑
- `getCategoryProducts(id, params)` - 按分类获取商品

---

### Requirement: API函数一致性
新增的分类API函数 SHALL 与现有API函数保持一致的实现模式。

#### Scenario: 验证函数实现一致性
**GIVEN** 现有的API函数如 `getUserInfo()`, `getCartList()` 等

**WHEN** 对比新增的分类API函数

**THEN** 新增函数 SHALL：
- 使用 `axios` 实例进行HTTP请求
- 路径以 `/` 开头（baseURL已在axios配置）
- 返回 Promise 对象
- 不包含错误处理逻辑（由axios拦截器统一处理）

---

## MODIFIED Requirements

### Requirement: 扩展前端API模块
`src/api/manager.js` SHALL 在现有代码基础上添加分类相关API函数，不影响现有功能。

#### Scenario: 验证向后兼容性
**GIVEN** 修改前的 `manager.js` 包含所有现有的API函数

**WHEN** 添加新的分类API函数

**THEN** 所有现有API调用 SHALL 继续正常工作，不受影响

---

## 实施说明

### 代码实现位置

**文件**: `mall-frontend/src/api/manager.js`

**插入位置**: 在现有API函数之后，建议在文件末尾添加分类模块

### 参考代码

```javascript
// ==================== 分类模块 API ====================

/**
 * 获取分类树
 * @returns {Promise} 返回包含完整三级分类树的数据
 */
export function getCategoryTree() {
    return axios.get('/category/tree')
}

/**
 * 获取分类详情
 * @param {number} id - 分类ID
 * @returns {Promise} 返回分类详细信息
 */
export function getCategoryDetail(id) {
    return axios.get(`/category/${id}`)
}

/**
 * 获取分类面包屑路径
 * @param {number} id - 分类ID
 * @returns {Promise} 返回从顶级到当前分类的路径数组
 */
export function getCategoryBreadcrumb(id) {
    return axios.get(`/category/breadcrumb/${id}`)
}

/**
 * 按分类获取商品列表
 * @param {number} categoryId - 分类ID
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页大小
 * @returns {Promise} 返回分页商品列表
 */
export function getCategoryProducts(categoryId, params = {}) {
    return axios.get('/product/page', {
        params: { ...params, categoryId }
    })
}
```

### 前端组件调用验证

**CategoryHoverNav.vue**:
```vue
<script setup>
import { getCategoryTree } from '../api/manager'

const loadCategoryTree = async () => {
  const res = await getCategoryTree()
  // ...
}
</script>
```

**CategoryBreadcrumb.vue**:
```vue
<script setup>
import { getCategoryBreadcrumb } from '../api/manager'

const loadBreadcrumb = async () => {
  const res = await getCategoryBreadcrumb(props.categoryId)
  // ...
}
</script>
```

**Category.vue**:
```vue
<script setup>
import { getCategoryDetail, getCategoryProducts } from '../api/manager'

const loadCategoryInfo = async () => {
  const res = await getCategoryDetail(categoryId.value)
  // ...
}

const loadProducts = async () => {
  const res = await getCategoryProducts(categoryId.value, {
    pageNum: currentPage.value,
    pageSize: pageSize.value
  })
  // ...
}
</script>
```
