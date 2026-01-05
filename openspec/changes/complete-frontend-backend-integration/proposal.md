# Proposal: complete-frontend-backend-integration

## Overview

根据现有前端代码完善后端已实现的功能对接，确保前端页面正确调用后端 API，并创建缺失的前端页面。

## Background

后端 API 已完善，但前端部分功能使用模拟数据，缺少某些页面。需要：
1. 将商品详情页的评论功能从模拟数据改为对接真实后端 API
2. 创建收藏页面（后端 FavoriteController 已实现）
3. 在个人中心添加签到功能（后端 SignInController 已实现）
4. 在 API 文件中添加缺失的 API 函数

## Goals

1. **评论功能完善**：商品详情页的评论功能对接真实后端 API
2. **收藏功能**：创建收藏页面并对接后端 API
3. **签到功能**：在个人中心添加签到功能
4. **API 函数补充**：在 `api/manager.js` 中添加所有缺失的 API 函数

## Scope

### In Scope
- 修改 `ProductDetail.vue` 的评论加载和提交逻辑
- 创建 `Favorites.vue` 收藏页面
- 在 `Profile.vue` 添加签到组件
- 在 `api/manager.js` 添加评论、收藏、签到相关 API 函数
- 在路由中添加收藏页面路由

### Out of Scope
- 后端 API 修改（后端已完善）
- 管理后台功能
- 新功能开发

## Related Changes

- 依赖 `openspec/specs` 目录下的现有规格说明

## Success Criteria

1. 商品详情页能正确显示和提交评论
2. 用户可以收藏/取消收藏商品，并在收藏页面查看
3. 用户可以在个人中心进行签到操作
4. 所有新添加的 API 函数正确调用后端接口

## Risks

- 评论功能可能需要后端返回用户信息（头像、昵称）
- 收藏功能需要确认数据结构和返回格式

## Timeline

- 阶段 1：添加 API 函数和修改评论功能
- 阶段 2：创建收藏页面
- 阶段 3：添加签到功能
