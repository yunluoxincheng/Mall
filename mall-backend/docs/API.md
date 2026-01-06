# EasyMall API 接口文档

## 概述

EasyMall 是一个基于 B2C 模式的电子商城系统，采用前后端分离架构。

### 基础信息

| 项目 | 说明 |
|------|------|
| **基础URL** | `http://localhost:8080` |
| **接口格式** | RESTful API |
| **数据格式** | JSON |
| **字符编码** | UTF-8 |

### 统一响应格式

所有接口返回统一的 JSON 格式：

**成功响应示例**：

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "timestamp": "2024-12-23T12:30:00.123",
  "traceId": "a1b2c3d4e5f6g7h8",
  "data": {}
}
```

**错误响应示例（参数校验失败）**：

```json
{
  "success": false,
  "code": "VALIDATION_ERROR",
  "message": "参数校验失败",
  "timestamp": "2024-12-23T12:30:00.123",
  "traceId": "a1b2c3d4e5f6g7h8",
  "errors": [
    {
      "field": "productId",
      "code": "REQUIRED",
      "message": "商品ID不能为空",
      "rejectedValue": null
    }
  ]
}
```

**字段说明**：

| 字段 | 类型 | 说明 |
|------|------|------|
| success | Boolean | true 表示成功，false 表示失败 |
| code | String | 业务状态码（如 "SUCCESS", "VALIDATION_ERROR", "PRODUCT_NOT_FOUND"） |
| message | String | 响应消息描述 |
| timestamp | LocalDateTime | 响应时间戳 |
| traceId | String | 请求追踪 ID，用于日志关联和问题追踪 |
| data | Object/Array | 业务数据（仅成功时存在） |
| errors | Array | 错误详情数组（仅错误时存在，用于参数校验等场景） |

### 分页响应格式

分页接口返回格式：

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "timestamp": "2024-12-23T12:30:00.123",
  "traceId": "a1b2c3d4e5f6g7h8",
  "data": {
    "total": 100,
    "records": [],
    "pageNum": 1,
    "pageSize": 10,
    "pages": 10
  }
}
```

**字段说明**：

| 字段 | 类型 | 说明 |
|------|------|------|
| total | Long | 总记录数 |
| records | Array | 当前页数据列表 |
| pageNum | Integer | 当前页码 |
| pageSize | Integer | 每页大小 |
| pages | Integer | 总页数 |

### 认证方式

系统使用 JWT Token 进行身份认证。

#### 获取 Token

调用登录接口获取 Token：

```http
POST /api/user/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "123456"
}
```

响应示例：

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "登录成功",
  "timestamp": "2024-12-23T12:30:00.123",
  "traceId": "a1b2c3d4e5f6g7h8",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": { "..." }
  }
}
```

#### 使用 Token

在需要认证的接口中，在请求头中携带 Token：

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

### 权限说明

| 权限类型 | 说明 | 示例接口 |
|----------|------|----------|
| 公开 | 无需认证即可访问 | 商品查询、分类查询 |
| 需认证 | 需要登录即可访问 | 购物车、订单 |
| 管理员 | 需要管理员角色 | 后台管理接口 |

### 错误码说明

| 业务状态码 | HTTP状态 | 说明 |
|-----------|----------|------|
| SUCCESS | 200 | 操作成功 |
| ERROR | 500 | 操作失败 |
| VALIDATION_ERROR | 400 | 参数校验失败 |
| NOT_FOUND | 404 | 资源不存在 |
| UNAUTHORIZED | 401 | 未授权，请先登录 |
| FORBIDDEN | 403 | 无权访问 |
| **用户相关** | | |
| USER_NOT_FOUND | 404 | 用户不存在 |
| USERNAME_EXISTS | 400 | 用户名已存在 |
| PASSWORD_ERROR | 400 | 密码错误 |
| **商品相关** | | |
| PRODUCT_NOT_FOUND | 404 | 商品不存在 |
| PRODUCT_OUT_OF_STOCK | 400 | 商品库存不足 |
| PRODUCT_SHELF_ERROR | 400 | 商品已下架 |
| STOCK_INVALID | 400 | 库存不能为负数 |
| **分类相关** | | |
| CATEGORY_NOT_FOUND | 404 | 分类不存在 |
| CATEGORY_HAS_CHILDREN | 400 | 分类下存在子分类，无法删除 |
| **订单相关** | | |
| ORDER_NOT_FOUND | 404 | 订单不存在 |
| ORDER_STATUS_ERROR | 400 | 订单状态不允许此操作 |
| ORDER_ALREADY_CANCELLED | 400 | 订单已取消 |
| CART_EMPTY | 400 | 购物车为空 |
| CART_ITEM_NOT_FOUND | 404 | 购物车商品不存在 |
| **评论相关** | | |
| COMMENT_NOT_FOUND | 404 | 评论不存在 |
| **会员等级相关** | | |
| MEMBER_LEVEL_NOT_FOUND | 404 | 会员等级不存在 |
| MEMBER_LEVEL_CONFLICT | 400 | 积分范围与其他等级冲突 |
| **积分相关** | | |
| POINTS_INSUFFICIENT | 400 | 积分不足 |
| POINTS_PRODUCT_NOT_FOUND | 404 | 积分兑换商品不存在 |
| POINTS_PRODUCT_OUT_OF_STOCK | 400 | 积分兑换商品库存不足 |
| **收藏相关** | | |
| FAVORITE_NOT_FOUND | 404 | 收藏记录不存在 |
| **签到相关** | | |
| SIGN_IN_ALREADY_DONE | 400 | 今日已签到 |
| **优惠券相关** | | |
| COUPON_NOT_FOUND | 404 | 优惠券不存在 |
| COUPON_TEMPLATE_NOT_FOUND | 404 | 优惠券模板不存在 |
| COUPON_ALREADY_RECEIVED | 400 | 已领取过该优惠券 |
| COUPON_OUT_OF_STOCK | 400 | 优惠券已领完 |
| COUPON_EXPIRED | 400 | 优惠券已过期 |
| COUPON_ALREADY_USED | 400 | 优惠券已使用 |
| COUPON_USAGE_LIMIT_EXCEEDED | 400 | 超过使用次数限制 |
| COUPON_AMOUNT_THRESHOLD_NOT_MET | 400 | 不满足使用门槛 |
| **图片上传相关** | | |
| FILE_EMPTY | 400 | 文件为空 |
| FILE_TOO_LARGE | 400 | 文件大小超过 5MB 限制 |
| INVALID_FILE_TYPE | 400 | 不支持的文件类型（仅支持 jpg/jpeg/png/gif） |
| INVALID_FILE_CONTENT | 400 | 文件内容不合法（不是真实的图片文件） |
| FILE_UPLOAD_FAILED | 500 | 文件上传失败 |
| FILE_NOT_FOUND | 404 | 文件不存在 |
| FILE_DELETE_FAILED | 500 | 文件删除失败 |

---

## 图片上传模块

图片上传模块提供商品图片和用户头像的上传、管理功能。

### 安全机制

- **文件类型限制**：仅支持 jpg、jpeg、png、gif 格式
- **文件大小限制**：单个文件不超过 5MB
- **文件内容验证**：通过魔数检查验证文件真实性
- **UUID 文件命名**：避免文件名冲突
- **目录组织**：按年月自动组织目录结构

### POST 单图上传

上传单张图片（商品图片或用户头像）。

**接口地址**：`POST /api/upload/image`

**权限要求**：需登录（JWT 认证）

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | 是 | 图片文件（form-data） |
| type | String | 是 | 图片类型：`product`（商品）或 `avatar`（头像） |

**请求示例**：

```bash
curl -X POST http://localhost:8080/api/upload/image \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "file=@product.jpg" \
  -F "type=product"
```

**成功响应**：

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "上传成功",
  "timestamp": "2024-01-15T10:30:00.123",
  "traceId": "abc123",
  "data": {
    "url": "http://localhost:8080/uploads/products/2024/01/a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6.jpg",
    "filename": "product.jpg",
    "size": 102400,
    "relativePath": "products/2024/01/a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6.jpg"
  }
}
```

**字段说明**：

| 字段 | 类型 | 说明 |
|------|------|------|
| url | String | 图片访问 URL（可直接在浏览器中打开） |
| filename | String | 原始文件名 |
| size | Long | 文件大小（字节） |
| relativePath | String | 相对路径（用于删除图片） |

**错误响应**：

```json
{
  "success": false,
  "code": "FILE_TOO_LARGE",
  "message": "文件大小不能超过 5MB",
  "timestamp": "2024-01-15T10:30:00.123",
  "traceId": "abc123"
}
```

---

### POST 多图上传

上传多张商品图片（仅支持商品类型）。

**接口地址**：`POST /api/upload/images`

**权限要求**：需登录（JWT 认证）

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| files | File[] | 是 | 多个图片文件（form-data） |
| type | String | 是 | 图片类型：仅支持 `product` |

**请求示例**：

```bash
curl -X POST http://localhost:8080/api/upload/images \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "files=@image1.jpg" \
  -F "files=@image2.png" \
  -F "type=product"
```

**成功响应**：

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "成功上传 2 张图片",
  "timestamp": "2024-01-15T10:30:00.123",
  "traceId": "abc123",
  "data": {
    "urls": [
      "http://localhost:8080/uploads/products/2024/01/uuid1.jpg",
      "http://localhost:8080/uploads/products/2024/01/uuid2.png"
    ],
    "count": 2
  }
}
```

**字段说明**：

| 字段 | 类型 | 说明 |
|------|------|------|
| urls | String[] | 图片 URL 数组 |
| count | Integer | 成功上传的图片数量 |

---

### DELETE 删除图片

删除已上传的图片。

**接口地址**：`DELETE /api/upload/image?path={relativePath}`

**权限要求**：管理员（`ROLE_ADMIN`）

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| path | String | 是 | 图片相对路径（从上传接口响应的 `relativePath` 字段获取） |

**请求示例**：

```bash
curl -X DELETE "http://localhost:8080/api/upload/image?path=products/2024/01/uuid.jpg" \
  -H "Authorization: Bearer YOUR_ADMIN_JWT_TOKEN"
```

**成功响应**：

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "删除成功",
  "timestamp": "2024-01-15T10:30:00.123",
  "traceId": "abc123"
}
```

**错误响应**：

```json
{
  "success": false,
  "code": "FILE_NOT_FOUND",
  "message": "文件不存在",
  "timestamp": "2024-01-15T10:30:00.123",
  "traceId": "abc123"
}
```

---

### JavaScript/Axios 使用示例

```javascript
// 单图上传
const uploadSingleImage = async (file, type = 'product') => {
  const formData = new FormData();
  formData.append('file', file);
  formData.append('type', type);

  const response = await axios.post('/api/upload/image', formData, {
    headers: {
      'Authorization': `Bearer ${localStorage.getItem('token')}`,
      'Content-Type': 'multipart/form-data'
    }
  });

  if (response.data.success) {
    console.log('上传成功:', response.data.data.url);
    return response.data.data.url;
  }
};

// 多图上传
const uploadMultipleImages = async (files) => {
  const formData = new FormData();
  files.forEach(file => formData.append('files', file));
  formData.append('type', 'product');

  const response = await axios.post('/api/upload/images', formData, {
    headers: {
      'Authorization': `Bearer ${localStorage.getItem('token')}`,
      'Content-Type': 'multipart/form-data'
    }
  });

  if (response.data.success) {
    console.log('上传成功:', response.data.data.urls);
    return response.data.data.urls;
  }
};

// 删除图片（需管理员权限）
const deleteImage = async (relativePath) => {
  const response = await axios.delete('/api/upload/image', {
    params: { path: relativePath },
    headers: {
      'Authorization': `Bearer ${localStorage.getItem('token')}`
    }
  });

  if (response.data.success) {
    console.log('删除成功');
  }
};
```

---

## 用户模块

### 用户注册

**请求**: `POST /api/user/register`

**说明**: 用户账号注册

**权限**: 公开

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名（3-20字符） |
| password | String | 是 | 密码（6-20字符） |
| confirmPassword | String | 是 | 确认密码 |
| nickname | String | 是 | 昵称 |
| email | String | 否 | 邮箱 |
| phone | String | 否 | 手机号 |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "注册成功",
  "data": null
}
```

### 用户登录

**请求**: `POST /api/user/login`

**说明**: 用户登录获取 Token

**权限**: 公开

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjowLCJ1c2VySWQiOjEsInN1YiI6InRlc3R1c2VyIiwiaWF0IjoxNzY2NDU4MjI3LCJleHAiOjE3NjY1NDQ2Mjd9...",
    "user": {
      "id": 1,
      "username": "testuser",
      "nickname": "测试用户",
      "avatar": "https://example.com/avatar.jpg"
    }
  }
}
```

### 获取用户信息

**请求**: `GET /api/user/info`

**说明**: 获取当前登录用户的信息

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "nickname": "测试用户",
    "email": "test@example.com",
    "phone": "13800138000",
    "avatar": "https://example.com/avatar.jpg",
    "gender": 1,
    "points": 100,
    "experience": 1500,
    "level": 1
  }
}
```

**字段说明**:

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 用户ID |
| username | String | 用户名 |
| nickname | String | 昵称 |
| email | String | 邮箱 |
| phone | String | 手机号 |
| avatar | String | 头像URL |
| gender | Integer | 性别（0-未知，1-男，2-女） |
| points | Integer | 积分（可用于兑换商品、优惠券等，可消耗） |
| experience | Integer | 经验值（用于会员等级提升，不会因兑换商品而减少） |
| level | Integer | 会员等级 |

### 修改用户信息

**请求**: `PUT /api/user/info`

**说明**: 修改当前用户信息

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| nickname | String | 否 | 昵称 |
| phone | String | 否 | 手机号 |
| email | String | 否 | 邮箱 |
| avatar | String | 否 | 头像URL |
| gender | Integer | 否 | 性别（0-未知，1-男，2-女） |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "更新成功",
  "data": null
}
```

### 修改密码

**请求**: `PUT /api/user/password`

**说明**: 修改当前用户密码

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| oldPassword | String | 是 | 原密码 |
| newPassword | String | 是 | 新密码（6-20字符） |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "密码修改成功",
  "data": null
}
```

### 用户登出

**请求**: `POST /api/user/logout`

**说明**: 用户退出登录

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "退出成功",
  "data": null
}
```

---

## 商品模块

### 分页查询商品列表

**请求**: `GET /api/product/page`

**说明**: 分页查询商品，支持关键字搜索和分类筛选

**权限**: 公开

**请求参数**:

| 参数名 | 类型 | 必填 | 默认值 | 可选范围 | 说明 |
|--------|------|------|--------|----------|------|
| pageNum | Integer | 否 | 1 | ≥1 | 页码，从1开始 |
| pageSize | Integer | 否 | 10 | 1-100 | 每页大小，主页默认使用40条 |
| keyword | String | 否 | - | - | 搜索关键字（商品名称模糊匹配） |
| categoryId | Long | 否 | - | - | 分类ID（精确匹配，包含子分类） |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "total": 100,
    "records": [
      {
        "id": 1,
        "name": "iPhone 15 Pro",
        "subtitle": "钛金属原色",
        "price": 7999.00,
        "image": "https://example.com/image.jpg",
        "stock": 100,
        "sales": 500
      }
    ],
    "pageNum": 1,
    "pageSize": 10,
    "pages": 10
  }
}
```

### 查询商品详情

**请求**: `GET /api/product/{id}`

**说明**: 根据ID查询商品详情

**权限**: 公开

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 商品ID |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "id": 1,
    "name": "iPhone 15 Pro",
    "subtitle": "钛金属原色",
    "description": "苹果最新旗舰手机",
    "price": 7999.00,
    "originalPrice": 8999.00,
    "stock": 100,
    "sales": 500,
    "image": "https://example.com/image.jpg",
    "images": ["image1.jpg", "image2.jpg"],
    "categoryId": 1,
    "categoryName": "手机",
    "brand": "Apple"
  }
}
```

### 查询热门商品

**请求**: `GET /api/product/hot`

**说明**: 查询热门商品列表

**权限**: 公开

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| limit | Integer | 否 | 返回数量，默认10 |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "iPhone 15 Pro",
      "price": 7999.00,
      "image": "https://example.com/image.jpg",
      "sales": 500
    }
  ]
}
```

### 查询新品

**请求**: `GET /api/product/new`

**说明**: 查询新品列表

**权限**: 公开

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| limit | Integer | 否 | 返回数量，默认10 |

### 查询相关商品

**请求**: `GET /api/product/related`

**说明**: 查询相关商品推荐

**权限**: 公开

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| categoryId | Long | 是 | 分类ID |
| productId | Long | 是 | 当前商品ID |
| limit | Integer | 否 | 返回数量，默认5 |

---

## 分类模块

### 获取分类树

**请求**: `GET /api/category/tree`

**说明**: 获取完整的分类树结构

**权限**: 公开

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "手机",
      "icon": "phone",
      "level": 1,
      "children": [
        {
          "id": 11,
          "name": "苹果",
          "icon": "apple",
          "level": 2
        }
      ]
    }
  ]
}
```

### 获取分类详情

**请求**: `GET /api/category/{id}`

**说明**: 根据ID查询分类详情

**权限**: 公开

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 分类ID |

### 按级别获取分类

**请求**: `GET /api/category/level/{level}`

**说明**: 按级别查询分类列表

**权限**: 公开

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| level | Integer | 分类级别（1,2,3...） |

### 获取分类面包屑

**请求**: `GET /api/category/breadcrumb/{id}`

**说明**: 获取从顶级分类到当前分类的完整路径（面包屑导航）

**权限**: 公开

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 分类ID |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "name": "电子产品",
      "level": 1,
      "icon": "electronics"
    },
    {
      "id": 11,
      "name": "手机",
      "level": 2,
      "parentId": 1
    },
    {
      "id": 111,
      "name": "智能手机",
      "level": 3,
      "parentId": 11
    }
  ]
}
```

**错误响应**:

```json
{
  "success": false,
  "code": "CATEGORY_NOT_FOUND",
  "message": "分类不存在",
  "data": null
}
```

---

## 购物车模块

### 获取购物车列表

**请求**: `GET /api/cart/list`

**说明**: 获取当前用户的购物车列表

**权限**: 需认证

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "productId": 1,
      "productName": "iPhone 15 Pro",
      "productImage": "https://example.com/image.jpg",
      "price": 7999.00,
      "quantity": 2,
      "selected": true,
      "stock": 100
    }
  ]
}
```

### 获取购物车商品数量

**请求**: `GET /api/cart/count`

**说明**: 获取购物车中商品的总数量

**权限**: 需认证

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": 5
}
```

### 添加商品到购物车

**请求**: `POST /api/cart/add`

**说明**: 添加商品到购物车

**权限**: 需认证

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| productId | Long | 是 | 商品ID |
| quantity | Integer | 是 | 数量 |

### 修改购物车商品数量

**请求**: `PUT /api/cart/{cartId}`

**说明**: 修改购物车中商品的数量

**权限**: 需认证

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| cartId | Long | 购物车项ID |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| quantity | Integer | 是 | 新数量 |

### 删除购物车商品

**请求**: `DELETE /api/cart/{cartId}`

**说明**: 删除购物车中的商品

**权限**: 需认证

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| cartId | Long | 购物车项ID |

### 批量删除购物车商品

**请求**: `DELETE /api/cart/batch`

**说明**: 批量删除购物车中的商品

**权限**: 需认证

**请求参数**:

```json
[1, 2, 3]
```

### 全选/取消全选购物车

**请求**: `PUT /api/cart/selectAll/{selected}`

**说明**: 全选或取消全选购物车商品

**权限**: 需认证

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| selected | Boolean | 是否选中 |

### 批量选中/取消购物车商品

**请求**: `PUT /api/cart/batchSelect/{selected}`

**说明**: 批量选中或取消购物车商品

**权限**: 需认证

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| selected | Boolean | 是否选中 |

**请求参数**:

```json
[1, 2, 3]
```

---

## 订单模块

### 创建订单

**请求**: `POST /api/order/create`

**说明**: 创建新订单

**权限**: 需认证

**请求参数**:

```json
{
  "receiverName": "张三",
  "receiverPhone": "13800138000",
  "receiverAddress": "北京市朝阳区xxx街道xxx号",
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ]
}
```

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "下单成功",
  "data": "ORD202412230001"
}
```

### 分页查询我的订单

**请求**: `GET /api/order/page`

**说明**: 分页查询当前用户的订单

**权限**: 需认证

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码，默认1 |
| pageSize | Integer | 否 | 每页大小，默认10 |

### 查询订单详情

**请求**: `GET /api/order/{orderId}`

**说明**: 查询订单详情

**权限**: 需认证

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| orderId | Long | 订单ID |

### 取消订单

**请求**: `PUT /api/order/{orderId}/cancel`

**说明**: 取消未完成的订单

**权限**: 需认证

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| orderId | Long | 订单ID |

### 支付订单

**请求**: `PUT /api/order/{orderId}/pay`

**说明**: 支付订单

**权限**: 需认证

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| orderId | Long | 订单ID |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| paymentMethod | String | 是 | 支付方式（alipay/wechat） |

### 确认收货

**请求**: `PUT /api/order/{orderId}/confirm`

**说明**: 确认收货

**权限**: 需认证

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| orderId | Long | 订单ID |

---

## 评论模块

### 创建商品评论

**请求**: `POST /api/comment/create`

**说明**: 对商品进行评论

**权限**: 需认证

**请求参数**:

```json
{
  "productId": 1,
  "orderId": 1,
  "content": "商品质量很好，物流很快！",
  "rating": 5,
  "images": "image1.jpg,image2.jpg"
}
```

### 分页查询商品评论

**请求**: `GET /api/comment/product/{productId}`

**说明**: 分页查询指定商品的评论

**权限**: 公开

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| productId | Long | 商品ID |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码，默认1 |
| pageSize | Integer | 否 | 每页大小，默认10 |

### 分页查询我的评论

**请求**: `GET /api/comment/user`

**说明**: 分页查询当前用户的评论

**权限**: 需认证

### 删除我的评论

**请求**: `DELETE /api/comment/{commentId}`

**说明**: 删除自己的评论

**权限**: 需认证

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| commentId | Long | 评论ID |

### 获取商品评论数量

**请求**: `GET /api/comment/count/{productId}`

**说明**: 获取指定商品的评论总数

**权限**: 公开

### 获取商品平均评分

**请求**: `GET /api/comment/rating/{productId}`

**说明**: 获取指定商品的平均评分

**权限**: 公开

---

## 收藏模块

### 添加收藏

**请求**: `POST /api/favorite/add/{productId}`

**说明**: 添加商品到收藏

**权限**: 需认证

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| productId | Long | 商品ID |

### 取消收藏

**请求**: `DELETE /api/favorite/remove/{productId}`

**说明**: 取消商品收藏

**权限**: 需认证

### 切换收藏状态

**请求**: `POST /api/favorite/toggle/{productId}`

**说明**: 切换商品的收藏状态

**权限**: 需认证

### 检查是否已收藏

**请求**: `GET /api/favorite/check/{productId}`

**说明**: 检查商品是否已收藏

**权限**: 需认证

### 分页查询我的收藏

**请求**: `GET /api/favorite/page`

**说明**: 分页查询收藏列表

**权限**: 需认证

---

## 会员模块

### 获取所有会员等级配置

**请求**: `GET /api/member/levels`

**说明**: 获取系统配置的所有会员等级

**权限**: 公开

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": [
    {
      "level": 1,
      "levelName": "普通会员",
      "minPoints": 0,
      "maxPoints": 999,
      "minExperience": 0,
      "maxExperience": 999,
      "discount": 1.0,
      "icon": "bronze",
      "benefits": "享受基础会员权益"
    }
  ]
}
```

**字段说明**:

| 字段 | 类型 | 说明 |
|------|------|------|
| level | Integer | 等级 |
| levelName | String | 等级名称 |
| minPoints | Integer | 所需最小积分（已废弃，仅供参考） |
| maxPoints | Integer | 所需最大积分（已废弃，仅供参考） |
| minExperience | Integer | 所需最小经验值 |
| maxExperience | Integer | 所需最大经验值（null表示最高等级） |
| discount | BigDecimal | 折扣率（0.85表示85折） |
| icon | String | 等级图标 |
| benefits | String | 会员权益描述 |

### 获取当前会员等级信息

**请求**: `GET /api/member/level`

**说明**: 获取当前用户的会员等级和经验进度

**权限**: 需认证

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "level": 2,
    "levelName": "铜牌会员",
    "minPoints": 1000,
    "maxPoints": 4999,
    "minExperience": 1000,
    "maxExperience": 4999,
    "discount": 0.98,
    "icon": "silver",
    "benefits": "享受98折优惠",
    "currentPoints": 500,
    "experience": 1500,
    "experienceToNextLevel": 3500,
    "isCurrentLevel": true
  }
}
```

**字段说明**:

| 字段 | 类型 | 说明 |
|------|------|------|
| level | Integer | 当前用户等级 |
| levelName | String | 等级名称 |
| minExperience | Integer | 当前等级最小经验值 |
| maxExperience | Integer | 当前等级最大经验值（null表示最高等级） |
| experience | Integer | 用户当前经验值 |
| experienceToNextLevel | Integer | 升级到下一等级所需经验值（0表示已是最高级） |
| currentPoints | Integer | 用户当前积分（可消耗） |
| isCurrentLevel | Boolean | 是否为当前用户的等级 |
| discount | BigDecimal | 折扣率 |

### 获取会员折扣率

**请求**: `GET /api/member/discount`

**说明**: 获取当前用户的会员折扣率（基于经验值等级）

**权限**: 需认证

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": 0.98
}
```

---

## 签到模块

### 用户签到

**请求**: `POST /api/signin/do`

**说明**: 执行每日签到

**权限**: 需认证

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "points": 10,
    "continuousDays": 5
  }
}
```

### 检查今日是否已签到

**请求**: `GET /api/signin/status`

**说明**: 检查今日是否已签到

**权限**: 需认证

### 获取连续签到天数

**请求**: `GET /api/signin/continuous`

**说明**: 获取当前连续签到天数

**权限**: 需认证

---

## 积分模块

### 分页查询积分记录

**请求**: `GET /api/points/records`

**说明**: 分页查询积分变动记录

**权限**: 需认证

---

## 积分兑换模块

### 获取可兑换的商品列表

**请求**: `GET /api/points/exchange/products`

**说明**: 获取可兑换的积分商品列表

**权限**: 需认证

### 兑换商品

**请求**: `POST /api/points/exchange/exchange`

**说明**: 使用积分兑换商品

**权限**: 需认证

**请求参数**:

```json
{
  "productId": 1,
  "quantity": 1
}
```

### 分页查询兑换记录

**请求**: `GET /api/points/exchange/records`

**说明**: 分页查询积分兑换记录

**权限**: 需认证

### 查询兑换详情

**请求**: `GET /api/points/exchange/detail/{exchangeId}`

**说明**: 查询兑换记录详情

**权限**: 需认证

---

## 优惠券模块（用户端）

### 获取可领取的优惠券列表

**请求**: `GET /api/coupon/templates`

**说明**: 获取当前用户可领取的优惠券模板列表（已上架、未过期、未达到领取上限）

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码，默认1 |
| pageSize | Integer | 否 | 每页大小，默认10 |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "total": 20,
    "records": [
      {
        "id": 1,
        "name": "新人专享券",
        "type": "FIXED_AMOUNT",
        "discountValue": 10.00,
        "minAmount": 100.00,
        "startTime": "2024-12-01T00:00:00",
        "endTime": "2024-12-31T23:59:59",
        "totalQuantity": 1000,
        "claimedQuantity": 500,
        "userLimit": 1,
        "userClaimed": 0,
        "description": "新用户专享，满100减10"
      }
    ],
    "pageNum": 1,
    "pageSize": 10,
    "pages": 2
  }
}
```

**字段说明**:

| 字段 | 类型 | 说明 |
|------|------|------|
| type | String | 优惠券类型：FIXED_AMOUNT-固定金额，PERCENTAGE-百分比折扣 |
| discountValue | BigDecimal | 优惠值（固定金额券为金额，折扣券为折扣比例，如0.85表示85折） |
| minAmount | BigDecimal | 使用门槛（最低消费金额） |
| userClaimed | Integer | 当前用户已领取数量 |

**调用示例**:

```bash
# 使用 curl 调用
curl -X GET "http://localhost:8080/api/coupon/templates?pageNum=1&pageSize=10" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."

# 使用 JavaScript fetch
fetch('http://localhost:8080/api/coupon/templates?pageNum=1&pageSize=10', {
  headers: {
    'Authorization': 'Bearer ' + token
  }
})
```

---

### 领取优惠券

**请求**: `POST /api/coupon/receive/{templateId}`

**说明**: 领取指定的优惠券

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| templateId | Long | 优惠券模板ID |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "领取成功",
  "data": {
    "id": 100,
    "couponName": "新人专享券",
    "type": "FIXED_AMOUNT",
    "discountValue": 10.00,
    "minAmount": 100.00,
    "startTime": "2024-12-01T00:00:00",
    "endTime": "2024-12-31T23:59:59",
    "status": "UNUSED"
  }
}
```

**错误响应**:

```json
{
  "success": false,
  "code": "COUPON_OUT_OF_STOCK",
  "message": "优惠券已领完",
  "errors": null
}
```

```json
{
  "success": false,
  "code": "COUPON_ALREADY_RECEIVED",
  "message": "已领取过该优惠券",
  "errors": null
}
```

**调用示例**:

```bash
# 使用 curl 调用
curl -X POST "http://localhost:8080/api/coupon/receive/1" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."

# 使用 JavaScript fetch
fetch('http://localhost:8080/api/coupon/receive/1', {
  method: 'POST',
  headers: {
    'Authorization': 'Bearer ' + token
  }
})
```

---

### 查看我的优惠券列表

**请求**: `GET /api/coupon/my`

**说明**: 查看当前用户的优惠券列表，支持按状态筛选

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | String | 否 | 状态筛选：UNUSED-未使用，USED-已使用，EXPIRED-已过期 |
| pageNum | Integer | 否 | 页码，默认1 |
| pageSize | Integer | 否 | 每页大小，默认10 |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "total": 5,
    "records": [
      {
        "id": 100,
        "couponName": "新人专享券",
        "type": "FIXED_AMOUNT",
        "discountValue": 10.00,
        "minAmount": 100.00,
        "startTime": "2024-12-01T00:00:00",
        "endTime": "2024-12-31T23:59:59",
        "status": "UNUSED",
        "receiveTime": "2024-12-23T12:00:00"
      }
    ],
    "pageNum": 1,
    "pageSize": 10,
    "pages": 1
  }
}
```

**调用示例**:

```bash
# 查看未使用的优惠券
curl -X GET "http://localhost:8080/api/coupon/my?status=UNUSED&pageNum=1&pageSize=10" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."

# 查看已使用的优惠券
curl -X GET "http://localhost:8080/api/coupon/my?status=USED" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

---

### 获取可用优惠券（下单时）

**请求**: `GET /api/coupon/available`

**说明**: 获取下单时可用的优惠券列表（根据订单金额和会员等级筛选）

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderAmount | BigDecimal | 是 | 订单金额 |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": [
    {
      "id": 100,
      "couponName": "满100减10券",
      "type": "FIXED_AMOUNT",
      "discountValue": 10.00,
      "minAmount": 100.00,
      "endTime": "2024-12-31T23:59:59",
      "discountAmount": 10.00
    },
    {
      "id": 101,
      "couponName": "85折优惠券",
      "type": "PERCENTAGE",
      "discountValue": 0.85,
      "minAmount": 50.00,
      "endTime": "2024-12-31T23:59:59",
      "discountAmount": 15.00
    }
  ]
}
```

**调用示例**:

```bash
# 查询订单金额200元可用的优惠券
curl -X GET "http://localhost:8080/api/coupon/available?orderAmount=200" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

---

### 计算优惠金额

**请求**: `POST /api/coupon/calculate`

**说明**: 计算使用指定优惠券后的优惠金额和最终金额

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

```json
{
  "userCouponId": 100,
  "orderAmount": 200.00
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userCouponId | Long | 是 | 用户优惠券ID |
| orderAmount | BigDecimal | 是 | 订单金额（已应用会员折扣后的金额） |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "canUse": true,
    "discountAmount": 10.00,
    "finalAmount": 190.00,
    "message": "可以使用该优惠券"
  }
}
```

**错误响应**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "data": {
    "canUse": false,
    "discountAmount": 0,
    "finalAmount": 200.00,
    "message": "不满足使用门槛：订单金额需满100元"
  }
}
```

**调用示例**:

```bash
curl -X POST "http://localhost:8080/api/coupon/calculate" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "userCouponId": 100,
    "amount": 200.00
  }'
```

---

## 后台管理模块

> 后台管理接口需要管理员权限，请在请求头中携带管理员 Token：
> ```
> Authorization: Bearer {adminToken}
> ```

### 优惠券管理

#### 分页查询优惠券模板列表

**请求**: `GET /api/admin/coupon/templates`

**权限**: 管理员

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页大小 |
| name | String | 否 | 优惠券名称 |
| type | String | 否 | 优惠券类型 |
| status | Integer | 否 | 状态 |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "total": 10,
    "records": [
      {
        "id": 1,
        "name": "新人专享券",
        "type": "FIXED_AMOUNT",
        "discountValue": 10.00,
        "minAmount": 100.00,
        "totalQuantity": 1000,
        "claimedQuantity": 500,
        "usedQuantity": 200,
        "startTime": "2024-12-01T00:00:00",
        "endTime": "2024-12-31T23:59:59",
        "status": 1,
        "userLimit": 1,
        "minLevel": 1
      }
    ],
    "pageNum": 1,
    "pageSize": 10,
    "pages": 1
  }
}
```

**调用示例**:

```bash
curl -X GET "http://localhost:8080/api/admin/coupon/templates?pageNum=1&pageSize=10" \
  -H "Authorization: Bearer {adminToken}"
```

#### 查询优惠券模板详情

**请求**: `GET /api/admin/coupon/template/{id}`

**权限**: 管理员

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 优惠券模板ID |

#### 创建优惠券模板

**请求**: `POST /api/admin/coupon/template`

**权限**: 管理员

**请求参数**:

```json
{
  "name": "新人专享券",
  "type": "FIXED_AMOUNT",
  "discountValue": 10.00,
  "minAmount": 100.00,
  "totalQuantity": 1000,
  "userLimit": 1,
  "startTime": "2024-12-01T00:00:00",
  "endTime": "2024-12-31T23:59:59",
  "minLevel": 1,
  "description": "新用户专享优惠券"
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| name | String | 是 | 优惠券名称 |
| type | String | 是 | 类型：FIXED_AMOUNT-固定金额，PERCENTAGE-百分比折扣 |
| discountValue | BigDecimal | 是 | 优惠值 |
| minAmount | BigDecimal | 否 | 使用门槛，默认0 |
| totalQuantity | Integer | 是 | 发行数量 |
| userLimit | Integer | 否 | 每人限领数量，默认1 |
| startTime | LocalDateTime | 是 | 有效期开始时间 |
| endTime | LocalDateTime | 是 | 有效期结束时间 |
| minLevel | Integer | 否 | 最低会员等级限制，默认1 |
| description | String | 否 | 使用说明 |

**调用示例**:

```bash
curl -X POST "http://localhost:8080/api/admin/coupon/template" \
  -H "Authorization: Bearer {adminToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "新人专享券",
    "type": "FIXED_AMOUNT",
    "discountValue": 10.00,
    "minAmount": 100.00,
    "totalQuantity": 1000,
    "userLimit": 1,
    "startTime": "2024-12-01T00:00:00",
    "endTime": "2024-12-31T23:59:59",
    "minLevel": 1,
    "description": "新用户专享优惠券"
  }'
```

#### 更新优惠券模板

**请求**: `PUT /api/admin/coupon/template`

**权限**: 管理员

**请求参数**: 同创建优惠券模板

**说明**:
- 未被领取的优惠券可修改所有字段
- 已被领取的优惠券只能修改名称和上下架状态

#### 上下架优惠券

**请求**: `PUT /api/admin/coupon/template/{id}/status`

**权限**: 管理员

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 优惠券模板ID |

**请求参数**:

```json
{
  "status": 0
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | Integer | 是 | 状态：0-下架，1-上架 |

#### 删除优惠券模板

**请求**: `DELETE /api/admin/coupon/template/{id}`

**权限**: 管理员

**说明**: 只能删除未被领取的优惠券模板

#### 查询优惠券使用记录

**请求**: `GET /api/admin/coupon/usage-logs`

**权限**: 管理员

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页大小 |
| templateId | Long | 否 | 优惠券模板ID |
| userId | Long | 否 | 用户ID |
| status | String | 否 | 使用状态 |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "total": 100,
    "records": [
      {
        "id": 1,
        "userName": "testuser",
        "couponName": "新人专享券",
        "type": "FIXED_AMOUNT",
        "discountAmount": 10.00,
        "orderNo": "ORD202412230001",
        "useTime": "2024-12-23T15:30:00",
        "status": "USED"
      }
    ],
    "pageNum": 1,
    "pageSize": 10,
    "pages": 10
  }
}
```

#### 获取优惠券统计数据

**请求**: `GET /api/admin/coupon/statistics`

**权限**: 管理员

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "totalTemplates": 10,
    "totalClaimed": 5000,
    "totalUsed": 2000,
    "claimRate": 50.00,
    "useRate": 40.00,
    "totalDiscountAmount": 20000.00
  }
}
```

**调用示例**:

```bash
curl -X GET "http://localhost:8080/api/admin/coupon/statistics" \
  -H "Authorization: Bearer {adminToken}"
```

---

### 商品管理

#### 分页查询商品列表

**请求**: `GET /api/admin/products`

**权限**: 管理员

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页大小 |
| name | String | 否 | 商品名称 |
| categoryId | Long | 否 | 分类ID |
| status | Integer | 否 | 状态 |

#### 查询商品详情

**请求**: `GET /api/admin/products/{id}`

**权限**: 管理员

#### 新增商品

**请求**: `POST /api/admin/products`

**权限**: 管理员

**请求参数**:

```json
{
  "name": "iPhone 15 Pro",
  "subtitle": "钛金属原色",
  "description": "苹果最新旗舰手机",
  "originalPrice": 8999.00,
  "price": 7999.00,
  "stock": 100,
  "image": "https://example.com/image.jpg",
  "images": "image1.jpg,image2.jpg",
  "categoryId": 1,
  "brand": "Apple"
}
```

#### 修改商品

**请求**: `PUT /api/admin/products/{id}`

**权限**: 管理员

#### 修改商品状态

**请求**: `PUT /api/admin/products/{id}/status`

**权限**: 管理员

#### 修改商品库存

**请求**: `PUT /api/admin/products/{id}/stock`

**权限**: 管理员

#### 删除商品

**请求**: `DELETE /api/admin/products/{id}`

**权限**: 管理员

### 订单管理

#### 分页查询订单列表

**请求**: `GET /api/admin/orders`

**权限**: 管理员

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页大小 |
| orderNo | String | 否 | 订单号 |
| userId | Long | 否 | 用户ID |
| status | Integer | 否 | 订单状态 |

#### 查询订单详情

**请求**: `GET /api/admin/orders/{id}`

**权限**: 管理员

#### 修改订单状态

**请求**: `PUT /api/admin/orders/{id}/status`

**权限**: 管理员

#### 取消订单

**请求**: `PUT /api/admin/orders/{id}/cancel`

**权限**: 管理员

### 用户管理

#### 分页查询用户列表

**请求**: `GET /api/admin/users`

**权限**: 管理员

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页大小 |
| username | String | 否 | 用户名 |
| phone | String | 否 | 手机号 |
| status | Integer | 否 | 状态 |
| role | Integer | 否 | 角色 |

#### 查询用户详情

**请求**: `GET /api/admin/users/{id}`

**权限**: 管理员

#### 修改用户状态

**请求**: `PUT /api/admin/users/{id}/status`

**权限**: 管理员

#### 修改用户角色

**请求**: `PUT /api/admin/users/{id}/role`

**权限**: 管理员

#### 调整用户积分

**请求**: `PUT /api/admin/users/{id}/points`

**权限**: 管理员

### 评论审核

#### 分页查询评论列表

**请求**: `GET /api/admin/comments`

**权限**: 管理员

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页大小 |
| productId | Long | 否 | 商品ID |
| userId | Long | 否 | 用户ID |
| showStatus | Integer | 否 | 显示状态 |
| rating | Integer | 否 | 评分 |

#### 查询评论详情

**请求**: `GET /api/admin/comments/{id}`

**权限**: 管理员

#### 审核通过评论

**请求**: `PUT /api/admin/comments/{id}/approve`

**权限**: 管理员

#### 审核拒绝评论

**请求**: `PUT /api/admin/comments/{id}/reject`

**权限**: 管理员

#### 商家回复评论

**请求**: `PUT /api/admin/comments/{id}/reply`

**权限**: 管理员

**请求参数**:

```json
{
  "reply": "感谢您的评价，我们会继续努力！"
}
```

#### 删除评论

**请求**: `DELETE /api/admin/comments/{id}`

**权限**: 管理员

### 会员等级管理

#### 查询所有会员等级

**请求**: `GET /api/admin/member-levels`

**权限**: 管理员

#### 查询会员等级详情

**请求**: `GET /api/admin/member-levels/{id}`

**权限**: 管理员

#### 新增会员等级

**请求**: `POST /api/admin/member-levels`

**权限**: 管理员

**请求参数**:

```json
{
  "level": 1,
  "levelName": "普通会员",
  "minPoints": 0,
  "maxPoints": 999,
  "discount": 1.0,
  "icon": "bronze",
  "benefits": "享受基础会员权益",
  "sortOrder": 1
}
```

#### 修改会员等级

**请求**: `PUT /api/admin/member-levels/{id}`

**权限**: 管理员

#### 修改会员等级状态

**请求**: `PUT /api/admin/member-levels/{id}/status`

**权限**: 管理员

#### 删除会员等级

**请求**: `DELETE /api/admin/member-levels/{id}`

**权限**: 管理员

### 分类管理

#### 分页查询分类列表

**请求**: `GET /api/admin/categories`

**权限**: 管理员

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页大小 |
| name | String | 否 | 分类名称 |
| parentId | Long | 否 | 父分类ID |
| level | Integer | 否 | 级别 |
| status | Integer | 否 | 状态 |

#### 查询分类详情

**请求**: `GET /api/admin/categories/{id}`

**权限**: 管理员

#### 新增分类

**请求**: `POST /api/admin/categories`

**权限**: 管理员

**请求参数**:

```json
{
  "name": "数码产品",
  "icon": "digital",
  "parentId": 0,
  "level": 1,
  "sort": 1,
  "status": 1
}
```

#### 修改分类

**请求**: `PUT /api/admin/categories/{id}`

**权限**: 管理员

#### 修改分类状态

**请求**: `PUT /api/admin/categories/{id}/status`

**权限**: 管理员

#### 删除分类

**请求**: `DELETE /api/admin/categories/{id}`

**权限**: 管理员

### 积分兑换商品管理

#### 分页查询积分兑换商品

**请求**: `GET /api/admin/points-products`

**权限**: 管理员

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码 |
| pageSize | Integer | 否 | 每页大小 |
| name | String | 否 | 商品名称 |
| status | Integer | 否 | 状态 |

#### 查询积分兑换商品详情

**请求**: `GET /api/admin/points-products/{id}`

**权限**: 管理员

#### 新增积分兑换商品

**请求**: `POST /api/admin/points-products`

**权限**: 管理员

**请求参数**:

```json
{
  "name": "100元优惠券",
  "description": "全场通用，无门槛使用",
  "image": "https://example.com/coupon.jpg",
  "pointsRequired": 1000,
  "stock": 50,
  "sortOrder": 1
}
```

#### 修改积分兑换商品

**请求**: `PUT /api/admin/points-products/{id}`

**权限**: 管理员

#### 修改商品状态

**请求**: `PUT /api/admin/points-products/{id}/status`

**权限**: 管理员

#### 修改商品库存

**请求**: `PUT /api/admin/points-products/{id}/stock`

**权限**: 管理员

#### 删除积分兑换商品

**请求**: `DELETE /api/admin/points-products/{id}`

**权限**: 管理员

### 积分兑换订单管理

#### 分页查询积分兑换订单

**请求**: `GET /api/admin/points-exchange`

**权限**: 管理员

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| pageNum | Integer | 否 | 页码，默认1 |
| pageSize | Integer | 否 | 每页大小，默认10 |
| exchangeNo | String | 否 | 兑换单号（模糊查询） |
| userId | Long | 否 | 用户ID |
| productName | String | 否 | 商品名称（模糊查询） |
| status | Integer | 否 | 兑换状态（0-待发货，1-已发货，2-已完成） |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "total": 50,
    "records": [
      {
        "id": 1,
        "exchangeNo": "EXG1734567890123",
        "userId": 2,
        "username": "user123",
        "productName": "100元优惠券",
        "pointsUsed": 1000,
        "status": 0,
        "statusText": "待发货",
        "receiverName": "张三",
        "receiverPhone": "13800138000",
        "receiverAddress": "北京市朝阳区xxx",
        "createTime": "2024-12-23 12:30:00"
      }
    ],
    "pageNum": 1,
    "pageSize": 10
  }
}
```

#### 查询积分兑换订单详情

**请求**: `GET /api/admin/points-exchange/{exchangeId}`

**权限**: 管理员

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| exchangeId | Long | 是 | 兑换记录ID |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "data": {
    "id": 1,
    "exchangeNo": "EXG1734567890123",
    "userId": 2,
    "username": "user123",
    "productId": 10,
    "productName": "100元优惠券",
    "pointsUsed": 1000,
    "status": 1,
    "statusText": "已发货",
    "receiverName": "张三",
    "receiverPhone": "13800138000",
    "receiverAddress": "北京市朝阳区xxx",
    "remark": "请尽快发货",
    "trackingNumber": "SF1234567890",
    "shipTime": "2024-12-23 14:00:00",
    "completeTime": null,
    "createTime": "2024-12-23 12:30:00",
    "updateTime": "2024-12-23 14:00:00"
  }
}
```

#### 积分兑换订单发货

**请求**: `PUT /api/admin/points-exchange/ship`

**权限**: 管理员

**请求参数**:

```json
{
  "exchangeId": 1,
  "trackingNumber": "SF1234567890"
}
```

**字段说明**:

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| exchangeId | Long | 是 | 兑换记录ID |
| trackingNumber | String | 否 | 物流单号 |

**响应**: 成功

#### 完成积分兑换订单

**请求**: `PUT /api/admin/points-exchange/{exchangeId}/complete`

**权限**: 管理员

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| exchangeId | Long | 是 | 兑换记录ID |

**说明**: 将已发货的订单标记为已完成

**响应**: 成功

---

## 开发工具接口

### 生成 BCrypt 密码哈希

**请求**: `GET /api/dev/hash?password=admin123`

**说明**: 生成 BCrypt 密码哈希，用于数据库插入用户

**权限**: 公开（仅开发环境）

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": {
    "password": "admin123",
    "hash": "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EHdHmAjQJtQ2ux4yWNTA5i",
    "sql": "INSERT INTO user (username, password, nickname, role, status, points, level, create_time, update_time, deleted) VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z2EHdHmAjQJtQ2ux4yWNTA5i', '管理员', 1, 1, 0, 1, NOW(), NOW(), 0);"
  }
}
```

---

## 收货地址模块

### 添加收货地址

**请求**: `POST /api/address`

**说明**: 添加新的收货地址

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**请求参数**:

```json
{
  "receiverName": "张三",
  "receiverPhone": "13800138000",
  "province": "北京市",
  "city": "北京市",
  "district": "朝阳区",
  "detailAddress": "某某街道某某号",
  "isDefault": 1
}
```

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| receiverName | String | 是 | 收货人姓名 |
| receiverPhone | String | 是 | 收货人电话（11位手机号） |
| province | String | 否 | 省份 |
| city | String | 否 | 城市 |
| district | String | 否 | 区/县 |
| detailAddress | String | 是 | 详细地址 |
| isDefault | Integer | 否 | 是否默认地址（0-否，1-是），第一个地址自动设为默认 |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": 1
}
```

---

### 获取收货地址列表

**请求**: `GET /api/address/list`

**说明**: 获取当前用户的所有收货地址

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": [
    {
      "id": 1,
      "receiverName": "张三",
      "receiverPhone": "13800138000",
      "province": "北京市",
      "city": "北京市",
      "district": "朝阳区",
      "detailAddress": "某某街道某某号",
      "isDefault": 1,
      "createTime": "2024-12-23T12:00:00"
    }
  ]
}
```

**字段说明**:

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 地址ID |
| receiverName | String | 收货人姓名 |
| receiverPhone | String | 收货人电话 |
| province | String | 省份 |
| city | String | 城市 |
| district | String | 区/县 |
| detailAddress | String | 详细地址 |
| isDefault | Integer | 是否默认地址 |
| createTime | LocalDateTime | 创建时间 |

---

### 修改收货地址

**请求**: `PUT /api/address/{id}`

**说明**: 修改指定的收货地址

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 地址ID |

**请求参数**:

```json
{
  "receiverName": "李四",
  "receiverPhone": "13900139000",
  "province": "上海市",
  "city": "上海市",
  "district": "浦东新区",
  "detailAddress": "某某路某某号"
}
```

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": null
}
```

---

### 删除收货地址

**请求**: `DELETE /api/address/{id}`

**说明**: 删除指定的收货地址

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 地址ID |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": null
}
```

---

### 设置默认地址

**请求**: `PUT /api/address/{id}/default`

**说明**: 将指定地址设置为默认收货地址

**权限**: 需认证

**请求头**:

```
Authorization: Bearer {token}
```

**路径参数**:

| 参数名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 地址ID |

**响应示例**:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "操作成功",
  "data": null
}
```

---

*文档最后更新时间: 2025-12-29*
