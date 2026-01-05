# Capability Spec: Product Comments

## Overview

商品详情页的评论功能需要对接真实后端 API，替换现有的模拟数据实现。

## ADDED Requirements

### Requirement: Display Product Comments

The system SHALL display all comments for a product when the user views the product detail page.

#### Scenario: 用户查看商品评论

**Given** 用户访问商品详情页 (`/product/:id`)
**When** 页面加载完成
**Then** the system SHALL display 该商品的所有评论，包括：
- 评论内容
- 评论者昵称
- 评论者头像
- 评分（1-5星）
- 评论时间
- 评论按时间倒序排列

**And** 如果没有评论，显示"暂无评价"提示

### Requirement: Submit Product Comment

Logged-in users MUST be able to submit comments for products they have purchased.

#### Scenario: 用户提交商品评论

**Given** 用户已登录
**And** 用户访问商品详情页
**And** 用户填写了评论内容和评分
**When** 用户点击"发表评价"按钮
**Then** 应调用 `POST /api/comment/create` API
**And** 请求体包含：
- `productId`: 商品ID
- `content`: 评论内容
- `rating`: 评分（1-5）

**And** 成功后：
- 显示"评价成功"提示
- 刷新评论列表
- 清空评论输入框

**And** 失败时显示错误提示

### Requirement: Delete Own Comment

Users MUST be able to delete their own submitted comments.

#### Scenario: 用户删除自己的评论

**Given** 用户已登录
**And** 评论区显示用户自己发表的评论
**When** 用户点击删除按钮
**Then** 应调用 `DELETE /api/comment/{commentId}` API

**And** 成功后：
- 显示"删除成功"提示
- 从评论列表中移除该评论

## API Specifications

### Get Comments by Product ID
```
GET /api/comment/product/{productId}?pageNum=1&pageSize=10
```

### Create Comment
```
POST /api/comment/create
Content-Type: application/json

{
  "productId": 1,
  "content": "商品很好",
  "rating": 5
}
```

### Delete Comment
```
DELETE /api/comment/{commentId}
```

## UI Changes

### ProductDetail.vue
- 移除模拟数据 `loadComments()` 函数
- 添加 API 调用逻辑
- 添加加载状态和错误处理
