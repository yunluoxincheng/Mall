# Change: Improve Favorite Functionality

## Why

当前收藏功能存在以下问题：
1. 商品详情页的收藏按钮已实现切换功能，但用户反馈希望在商品详情页也能点击已收藏按钮来取消收藏
2. 收藏商品后，个人中心和收藏页面显示的收藏数量不能正确更新，需要手动刷新页面才能看到最新数量
3. 跨页面的收藏状态同步问题：在商品详情页收藏/取消收藏后，其他页面（个人中心、收藏列表）的收藏数量不会自动更新

## What Changes

### 前端修改
- **优化商品详情页收藏按钮交互**：点击收藏/取消收藏按钮后，同步更新个人中心存储的收藏数量
- **实现跨页面收藏数量同步**：使用 Vue 的事件总线或 provide/inject 机制，确保收藏操作后所有页面都能实时更新数量
- **改进收藏页面数量显示**：收藏页面的商品数量应实时反映最新的收藏总数

### 后端修改（如需要）
- 后端 API (`toggleFavorite`) 已正确返回收藏状态，无需修改

## Impact

### Affected Specs
- `favorites` - 修改收藏功能相关需求，添加跨页面同步需求

### Affected Code
**前端文件：**
- `mall-frontend/src/pages/ProductDetail.vue:485-517` - 优化 `handleToggleFavorite` 方法
- `mall-frontend/src/pages/Favorites.vue:174-192` - 优化 `removeFavorite` 方法
- `mall-frontend/src/pages/Profile.vue:427-440` - 优化 `loadFavoriteCount` 方法，添加实时更新机制

**后端文件：**
- 无需修改（后端 API 已正确实现）

## Success Criteria

1. 用户在商品详情页点击收藏/取消收藏按钮后，个人中心显示的收藏数量立即更新
2. 用户在收藏页面取消收藏后，页面数量和个人中心数量都正确更新
3. 用户从其他页面返回个人中心时，收藏数量自动刷新
4. 所有显示收藏数量的地方保持同步一致
