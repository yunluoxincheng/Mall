# favorites Specification

## Purpose
TBD - created by archiving change complete-frontend-backend-integration. Update Purpose after archive.
## Requirements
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

### Requirement: Cross-Page Favorite Count Synchronization

The system SHALL synchronize favorite count across all pages in real-time when users add or remove favorites.

#### Scenario: 用户在商品详情页收藏商品后数量自动更新

**Given** 用户已登录并在商品详情页
**When** 用户点击"收藏"按钮并成功收藏
**Then** 应触发 `favorite:added` 事件
**And** 个人中心页面监听到事件后自动刷新收藏数量
**And** 收藏页面监听到事件后自动刷新收藏数量

#### Scenario: 用户在商品详情页取消收藏后数量自动更新

**Given** 用户已登录并在商品详情页
**And** 商品已被收藏（按钮显示"已收藏"）
**When** 用户点击"已收藏"按钮取消收藏
**Then** 应触发 `favorite:removed` 事件
**And** 个人中心页面监听到事件后自动刷新收藏数量
**And** 收藏页面监听到事件后自动刷新收藏数量

#### Scenario: 用户在收藏页面取消收藏后数量自动更新

**Given** 用户已登录并在收藏页面
**When** 用户点击某个商品的"取消收藏"按钮
**Then** 应调用 API 取消收藏
**And** 成功后触发 `favorite:removed` 事件
**And** 页面显示的商品数量和总数自动更新
**And** 个人中心的收藏数量也自动更新

#### Scenario: 用户返回个人中心时自动刷新收藏数量

**Given** 用户已在其他页面进行了收藏/取消收藏操作
**When** 用户返回个人中心页面
**Then** 页面应自动重新加载收藏数量
**And** 显示最新的收藏总数

