# Change: 修复首页视频轮播模块尺寸适配问题

## Why
当前首页视频轮播模块中，视频使用 `object-fit: cover` 进行尺寸适配，这导致视频内容可能被裁切或显示不完整，影响用户浏览体验。需要优化视频显示方式，确保视频内容完整显示且保持正确的宽高比。

## What Changes
- 优化首页 (`home.vue`) 视频轮播模块的 CSS 样式
- 调整视频容器的尺寸处理策略，确保视频内容 MUST 完整显示
- 保持轮播模块的整体布局不变（400px 高度）
- 支持多种视频宽高比的自动适配

## Impact
- **Affected specs**: `ui-components` (新增 spec)
- **Affected code**: `mall-frontend/src/pages/home.vue`
  - 第 98-105 行：视频元素渲染逻辑
  - 第 1109-1118 行：`.banner-video` 样式规则
- **User impact**: 视频广告内容将完整显示，不会被裁切
- **Performance impact**: 无性能影响，仅修改 CSS 样式
