# Tasks: complete-frontend-backend-integration

## Implementation Tasks

### Phase 1: API Functions & Comments

1. **Add Comment API Functions**
   - 在 `api/manager.js` 中添加 `createComment` 函数
   - 在 `api/manager.js` 中添加 `getCommentsByProductId` 函数
   - 在 `api/manager.js` 中添加 `deleteComment` 函数

2. **Add Favorite API Functions**
   - 在 `api/manager.js` 中添加 `addFavorite` 函数
   - 在 `api/manager.js` 中添加 `removeFavorite` 函数
   - 在 `api/manager.js` 中添加 `toggleFavorite` 函数
   - 在 `api/manager.js` 中添加 `getFavorites` 函数

3. **Add SignIn API Functions**
   - 在 `api/manager.js` 中添加 `signIn` 函数
   - 在 `api/manager.js` 中添加 `getSignInStatus` 函数
   - 在 `api/manager.js` 中添加 `getContinuousDays` 函数

4. **Update ProductDetail.vue Comments**
   - 修改 `loadComments()` 函数调用 `getCommentsByProductId` API
   - 修改 `submitComment()` 函数调用 `createComment` API
   - 处理 API 错误和加载状态

### Phase 2: Favorites Page

5. **Create Favorites.vue**
   - 创建 `src/pages/Favorites.vue` 页面
   - 实现收藏列表展示
   - 实现取消收藏功能
   - 添加空状态处理

6. **Add Favorites Route**
   - 在 `router/index.js` 中添加收藏页面路由

### Phase 3: SignIn Feature

7. **Add SignIn Component to Profile.vue**
   - 添加签到按钮和状态显示
   - 显示连续签到天数
   - 处理签到 API 调用

## Validation Tasks

- [ ] 测试评论加载和提交
- [ ] 测试收藏功能（添加、取消、列表）
- [ ] 测试签到功能
- [ ] 验证所有 API 调用正确处理错误状态
