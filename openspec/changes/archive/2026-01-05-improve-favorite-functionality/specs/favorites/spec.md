## ADDED Requirements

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
