/**
 * 收藏事件总线
 * 用于跨页面同步收藏状态和数量
 */

// 使用 Map 存储事件监听器
const events = new Map()

// 事件名称常量
export const FavoriteEvents = {
  ADDED: 'favorite:added',
  REMOVED: 'favorite:removed'
}

/**
 * 监听事件
 * @param {string} event - 事件名称
 * @param {Function} callback - 回调函数
 */
export function on(event, callback) {
  if (!events.has(event)) {
    events.set(event, [])
  }
  events.get(event).push(callback)
}

/**
 * 触发事件
 * @param {string} event - 事件名称
 * @param {*} data - 事件数据
 */
export function emit(event, data) {
  if (events.has(event)) {
    events.get(event).forEach(callback => {
      try {
        callback(data)
      } catch (error) {
        console.error(`Error executing event callback for ${event}:`, error)
      }
    })
  }
}

/**
 * 移除事件监听器
 * @param {string} event - 事件名称
 * @param {Function} callback - 回调函数
 */
export function off(event, callback) {
  if (events.has(event)) {
    const callbacks = events.get(event)
    const index = callbacks.indexOf(callback)
    if (index > -1) {
      callbacks.splice(index, 1)
    }
  }
}

/**
 * 触发收藏添加事件
 * @param {number} productId - 商品ID
 */
export function emitFavoriteAdded(productId) {
  emit(FavoriteEvents.ADDED, { productId, isFavorited: true })
}

/**
 * 触发收藏移除事件
 * @param {number} productId - 商品ID
 */
export function emitFavoriteRemoved(productId) {
  emit(FavoriteEvents.REMOVED, { productId, isFavorited: false })
}

/**
 * 组合式函数 - 使用收藏事件监听
 * @param {Function} onAdded - 添加收藏时的回调
 * @param {Function} onRemoved - 取消收藏时的回调
 * @returns {Object} - 包含 cleanup 方法用于清理监听器
 */
export function useFavoriteEvents(onAdded, onRemoved) {
  const addedCallback = onAdded ? (data) => onAdded(data) : null
  const removedCallback = onRemoved ? (data) => onRemoved(data) : null

  if (addedCallback) {
    on(FavoriteEvents.ADDED, addedCallback)
  }

  if (removedCallback) {
    on(FavoriteEvents.REMOVED, removedCallback)
  }

  // 返回清理函数
  return {
    cleanup: () => {
      if (addedCallback) {
        off(FavoriteEvents.ADDED, addedCallback)
      }
      if (removedCallback) {
        off(FavoriteEvents.REMOVED, removedCallback)
      }
    }
  }
}

export default {
  on,
  off,
  emit,
  emitFavoriteAdded,
  emitFavoriteRemoved,
  useFavoriteEvents,
  FavoriteEvents
}
