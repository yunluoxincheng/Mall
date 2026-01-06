# Spec: Category Breadcrumb API

## ADDED Requirements

### Requirement: 分类面包屑查询接口
系统 SHALL 提供根据分类ID查询面包屑路径的API接口，用于前端页面导航展示。

#### Scenario: 查询三级分类的面包屑路径
**GIVEN** 数据库中存在分类数据：
- 一级分类：电子产品（id=1）
- 二级分类：手机（id=11, parent_id=1）
- 三级分类：智能手机（id=111, parent_id=11）

**WHEN** 用户请求 `GET /api/category/breadcrumb/111`

**THEN** 系统 SHALL 返回：
```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "电子产品",
      "level": 1
    },
    {
      "id": 11,
      "name": "手机",
      "level": 2
    },
    {
      "id": 111,
      "name": "智能手机",
      "level": 3
    }
  ]
}
```

#### Scenario: 查询二级分类的面包屑路径
**GIVEN** 数据库中存在分类数据：
- 一级分类：电子产品（id=1）
- 二级分类：手机（id=11, parent_id=1）

**WHEN** 用户请求 `GET /api/category/breadcrumb/11`

**THEN** 系统 SHALL 返回：
```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "电子产品",
      "level": 1
    },
    {
      "id": 11,
      "name": "手机",
      "level": 2
    }
  ]
}
```

#### Scenario: 查询一级分类的面包屑路径
**GIVEN** 数据库中存在一级分类：电子产品（id=1, parent_id=0）

**WHEN** 用户请求 `GET /api/category/breadcrumb/1`

**THEN** 系统 SHALL 返回：
```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "电子产品",
      "level": 1
    }
  ]
}
```

#### Scenario: 查询不存在的分类
**WHEN** 用户请求 `GET /api/category/breadcrumb/99999`

**THEN** 系统 SHALL 返回：
```json
{
  "success": false,
  "code": "CATEGORY_NOT_FOUND",
  "message": "分类不存在",
  "data": null
}
```

---

### Requirement: 面包屑路径顺序性
面包屑数据 SHALL 按照从顶级分类到当前分类的顺序返回，确保前端可以正确渲染导航路径。

#### Scenario: 验证面包屑顺序
**GIVEN** 存在四级分类嵌套结构（如果未来支持）

**WHEN** 查询任意子分类的面包屑

**THEN** 返回的数组 SHALL 满足：
- 第一个元素是 level=1 的分类
- 最后一个元素是当前查询的分类
- level 值严格递增

---

### Requirement: 公开访问权限
分类面包屑查询接口 SHALL 无需身份认证即可访问，支持游客浏览商品分类。

#### Scenario: 未登录用户访问面包屑接口
**GIVEN** 用户未登录，没有 JWT Token

**WHEN** 请求 `GET /api/category/breadcrumb/111`

**THEN** 系统 SHALL 正常返回面包屑数据，不要求认证

---

### Requirement: 错误处理
系统 SHALL 对无效的分类ID返回适当的错误响应。

#### Scenario: 处理已删除的分类
**GIVEN** 分类ID对应的记录 deleted=1（逻辑删除）

**WHEN** 请求该分类的面包屑

**THEN** 系统 SHALL 返回 `CATEGORY_NOT_FOUND` 错误

#### Scenario: 处理被禁用的分类
**GIVEN** 分类ID对应的记录 status=0（禁用）

**WHEN** 请求该分类的面包屑

**THEN** 系统 SHALL 正常返回面包屑数据（分类禁用不影响路径查询）

---

## 实施说明

### 后端实现要点

1. **Service层方法签名**：
   ```java
   List<CategoryVO> getCategoryBreadcrumb(Long categoryId);
   ```

2. **实现逻辑**：
   - 首先验证分类是否存在
   - 递归查询父分类，直到 parent_id=0
   - 反转列表，使顶级分类在前
   - 转换为 CategoryVO 返回

3. **Controller层接口**：
   ```java
   @GetMapping("/breadcrumb/{id}")
   public Result<List<CategoryVO>> getCategoryBreadcrumb(@PathVariable Long id)
   ```

### 前端集成要点

1. **API函数**（`manager.js`）：
   ```javascript
   export function getCategoryBreadcrumb(id) {
       return axios.get(`/category/breadcrumb/${id}`)
   }
   ```

2. **组件使用**（`CategoryBreadcrumb.vue`）：
   - 调用 `getCategoryBreadcrumb(categoryId)`
   - 使用 `el-breadcrumb` 组件渲染
   - 支持点击上级分类跳转
