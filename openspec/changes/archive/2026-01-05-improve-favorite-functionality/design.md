## Context

当前收藏功能使用后端 API `/api/favorite/toggle/{productId}` 来切换收藏状态。前端已经实现了基本的收藏/取消收藏功能，但存在跨页面状态同步问题：

1. 商品详情页（ProductDetail.vue）调用 `toggleFavorite` API 成功后，只更新了当前页面的按钮状态
2. 个人中心（Profile.vue）和收藏页面（Favorites.vue）的数量显示不会自动更新
3. 用户需要手动刷新页面才能看到最新的收藏数量

## Goals / Non-Goals

### Goals
- 实现跨页面收藏数量实时同步
- 在商品详情页收藏/取消收藏后，自动更新个人中心的收藏数量
- 在收藏页面取消收藏后，自动更新页面显示和个人中心数量
- 保持用户体验流畅，无需手动刷新

### Non-Goals
- 不修改后端 API（现有 API 已满足需求）
- 不引入复杂的状态管理库（如 Pinia/Vuex）
- 不实现实时推送（WebSocket）

## Decisions

### Decision 1: 使用事件总线（Event Bus）模式

**选择理由：**
- Vue 3 Composition API 中可以使用简单的 mitt 库或自定义事件总线
- 轻量级解决方案，不需要引入额外依赖
- 适合跨组件通信场景

**实现方式：**
```javascript
// 创建简单的事件总线
import { ref } from 'vue'

const events = new Map()

export function useEventBus() {
  return {
    on(event, callback) {
      if (!events.has(event)) {
        events.set(event, [])
      }
      events.get(event).push(callback)
    },
    emit(event, data) {
      if (events.has(event)) {
        events.get(event).forEach(callback => callback(data))
      }
    },
    off(event, callback) {
      if (events.has(event)) {
        const callbacks = events.get(event)
        const index = callbacks.indexOf(callback)
        if (index > -1) {
          callbacks.splice(index, 1)
        }
      }
    }
  }
}
```

**替代方案考虑：**
1. **Pinia/Vuex 状态管理**
   - 优点：集中式状态管理，适合大型应用
   - 缺点：引入额外依赖，对于简单收藏状态同步过于重量级

2. **localStorage 事件监听**
   - 优点：可以跨标签页同步
   - 缺点：需要轮询或监听 storage 事件，实现复杂

3. **provide/inject**
   - 优点：Vue 原生支持
   - 缺点：只能在祖先-后代组件间传递，不适合跨页面场景

### Decision 2: 定义两个事件类型

- `favorite:added` - 添加收藏时触发
- `favorite:removed` - 取消收藏时触发

事件携带数据：
```javascript
{
  productId: Number,
  isFavorited: Boolean  // true for added, false for removed
}
```

### Decision 3: 防抖优化收藏数量请求

为了避免频繁调用 API，个人中心页面在监听到事件后使用防抖：
- 防抖延迟：300ms
- 确保多个连续的收藏操作只触发一次 API 请求

## Risks / Trade-offs

### Risk 1: 事件监听器内存泄漏
- **风险**：组件销毁时未移除事件监听器可能导致内存泄漏
- **缓解**：在组件 `onUnmounted` 钩子中移除监听器

### Risk 2: 竞态条件
- **风险**：快速连续点击可能导致状态不一致
- **缓解**：前端添加 loading 状态，防止重复点击

### Trade-off: 实时性 vs 复杂度
- 选择轻量级的事件总线而非完整的实时推送
- 牺牲了跨标签页的实时同步（但可以通过页面激活时的轮询补充）

## Migration Plan

### 实施步骤
1. 创建事件总线工具文件
2. 在需要的组件中引入并监听事件
3. 在收藏操作成功后触发事件
4. 添加组件销毁时的清理逻辑

### 回滚策略
- 如果事件总线方案出现问题，可以回退到使用 localStorage + 轮询的方式
- 或者引入 Pinia 进行状态管理

## Open Questions

1. **是否需要支持跨标签页同步？**
   - 当前方案不支持跨标签页同步
   - 如果需要，可以在页面激活时（`window:focus` 事件）刷新收藏数量

2. **是否需要缓存收藏数量？**
   - 可以考虑使用 localStorage 缓存收藏数量，减少 API 调用
   - 但需要处理缓存失效问题
