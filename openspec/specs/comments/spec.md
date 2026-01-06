# comments Specification

## Purpose
TBD - created by archiving change complete-frontend-backend-integration. Update Purpose after archive.
## Requirements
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

Logged-in users MUST be able to submit comments for products they have purchased through completed orders.

#### Scenario: 用户从订单页面评价商品

**Given** 用户已登录
**And** 用户有一个已完成的订单 (status = completed)
**When** 用户在订单页面点击"评价"按钮
**Then** 系统应显示评价弹窗，包含订单中所有待评价的商品

**And** 用户为每个商品填写：
- 评论内容（5-500字符）
- 评分（1-5星）

**And** 用户点击"提交评价"按钮后：
- 调用 `POST /api/comment/create` API
- 请求体包含：
  - `productId`: 商品ID
  - `orderId`: 订单ID
  - `content`: 评论内容
  - `rating`: 评分（1-5）

**And** 成功后：
- 显示"评价成功"提示
- 关闭评价弹窗
- 标记该商品已评价

**And** 如果用户已评价过该订单的该商品：
- 隐藏该商品的评价输入框
- 显示"已评价"状态

#### Scenario: 商品详情页评价引导

**Given** 用户访问商品详情页
**And** 用户未登录
**When** 用户查看评价区域
**Then** 显示"登录后评价"提示按钮

**Given** 用户访问商品详情页
**And** 用户已登录
**When** 用户查看评价区域
**Then** 显示提示文字："请从订单页面评价已购买的商品"

**And** 提供"查看我的订单"链接，点击后跳转到订单页面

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

### Requirement: Order Review Status Tracking

The system SHALL track which products in an order have been reviewed by the user.

#### Scenario: 检查订单商品评价状态

**Given** 用户已登录
**And** 用户有一个已完成的订单
**When** 用户打开订单页面或点击评价按钮
**Then** 系统应检查每个订单商品的评价状态

**And** 对于已评价的商品：
- 显示"已评价"标签
- 不显示评价输入框
- 可显示已有的评价内容和评分（可选）

**And** 对于未评价的商品：
- 显示评价输入框
- 允许用户提交评价

### Requirement: Prevent Duplicate Comments

The system SHALL prevent users from submitting multiple comments for the same product in the same order.

#### Scenario: 防止重复评价

**Given** 用户已登录
**And** 用户已对某订单的某商品提交了评论
**When** 用户尝试再次为该订单的该商品提交评论
**Then** 系统应返回错误提示："您已评论过该商品"

**And** 前端应隐藏该商品的评价输入框

