# Capability Spec: Product Favorites

## Overview

用户可以收藏喜欢的商品，并在个人中心查看收藏列表。

## ADDED Requirements

### Requirement: Add to Favorites

Users SHALL be able to add products to their favorites list.

#### Scenario: 用户收藏商品

**Given** 用户已登录
**And** 用户在商品详情页或商品列表页
**When** 用户点击"收藏"按钮
**Then** 应调用 `POST /api/favorite/add/{productId}` API

**And** 成功后：
- 显示"收藏成功"提示
- 按钮状态变为"已收藏"

### Requirement: Remove from Favorites

Users SHALL be able to remove products from their favorites list.

#### Scenario: 用户取消收藏

**Given** 用户已登录
**And** 用户在收藏列表或商品详情页
**When** 用户点击"取消收藏"按钮
**Then** 应调用 `DELETE /api/favorite/remove/{productId}` API

**And** 成功后：
- 显示"取消收藏成功"提示
- 如果在收藏列表，商品从列表中移除

### Requirement: View Favorites List

The system SHALL allow users to view all their favorited products.

#### Scenario: 用户访问收藏页面

**Given** 用户已登录
**When** 用户访问收藏页面 (`/favorites`)
**Then** 应调用 `GET /api/favorite/page?pageNum=1&pageSize=10` API

**And** 页面应显示：
- 商品图片
- 商品名称
- 商品价格
- 收藏时间
- 取消收藏按钮

**And** 如果收藏为空，显示空状态提示

### Requirement: Check Favorite Status

The system SHALL indicate whether a product is in the user's favorites list.

#### Scenario: 加载商品详情时检查收藏状态

**Given** 用户已登录
**When** 用户访问商品详情页
**Then** 应调用 `GET /api/favorite/check/{productId}` API

**And** 根据返回结果显示收藏按钮状态

## API Specifications

### Add Favorite
```
POST /api/favorite/add/{productId}
```

### Remove Favorite
```
DELETE /api/favorite/remove/{productId}
```

### Toggle Favorite
```
POST /api/favorite/toggle/{productId}

Response:
{
  "success": true,
  "data": true  // true: 已收藏, false: 未收藏
}
```

### Check Favorite Status
```
GET /api/favorite/check/{productId}

Response:
{
  "success": true,
  "data": true  // true: 已收藏, false: 未收藏
}
```

### Get Favorites Page
```
GET /api/favorite/page?pageNum=1&pageSize=10

Response:
{
  "success": true,
  "data": {
    "records": [
      {
        "id": 1,
        "productId": 1,
        "productName": "商品名称",
        "productImage": "图片URL",
        "productPrice": 99.00,
        "createTime": "2026-01-05 10:00:00"
      }
    ],
    "total": 10
  }
}
```

## UI Changes

### New Page: Favorites.vue
- 创建 `src/pages/Favorites.vue` 收藏页面
- 实现收藏列表展示（网格布局）
- 实现取消收藏功能
- 添加空状态和加载状态

### ProductDetail.vue (Optional Enhancement)
- 添加收藏按钮
- 显示收藏状态

### Router
- 添加 `/favorites` 路由
