<template>
  <div class="favorites-container">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="header-content">
        <div class="logo" @click="goToHome">
          <el-icon :size="28"><ShoppingBag /></el-icon>
          <span>电子商城</span>
        </div>
        <el-menu
          mode="horizontal"
          :ellipsis="false"
          class="nav-menu"
          :default-active="activeMenu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="home">首页</el-menu-item>
          <el-menu-item index="cart">购物车</el-menu-item>
          <el-menu-item index="orders">订单</el-menu-item>
          <el-menu-item index="profile">我的</el-menu-item>
        </el-menu>
      </div>
    </div>

    <!-- 收藏内容 -->
    <div class="favorites-content">
      <div class="favorites-header">
        <h2>我的收藏</h2>
        <span class="count">共 {{ total }} 件商品</span>
      </div>

      <!-- 空状态 -->
      <el-empty v-if="favorites.length === 0 && !loading" description="暂无收藏商品">
        <el-button type="primary" @click="goToHome">去逛逛</el-button>
      </el-empty>

      <!-- 收藏列表 -->
      <div v-else class="favorites-list">
        <div
          v-for="item in favorites"
          :key="item.id"
          class="favorite-item"
        >
          <el-image
            :src="item.productImage"
            fit="cover"
            class="item-image"
            @click="goToProduct(item.productId)"
          >
            <template #error>
              <div class="image-error">
                <el-icon><PictureFilled /></el-icon>
              </div>
            </template>
          </el-image>

          <div class="item-info">
            <h3 class="item-name" @click="goToProduct(item.productId)">{{ item.productName }}</h3>
            <div class="item-price">¥{{ item.productPrice?.toFixed(2) || '0.00' }}</div>
            <div class="item-time">收藏于 {{ formatDate(item.createTime) }}</div>
          </div>

          <div class="item-actions">
            <el-button type="primary" size="small" @click="addToCart(item)">
              <el-icon><ShoppingCart /></el-icon>
              加入购物车
            </el-button>
            <el-button type="danger" size="small" plain @click="removeFavorite(item.productId)">
              <el-icon><Delete /></el-icon>
              取消收藏
            </el-button>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @update:current-page="handlePageChange"
          @update:page-size="handlePageSizeChange"
        />
      </div>
    </div>

    <!-- 移动端底部导航栏 -->
    <div class="mobile-nav">
      <div class="mobile-nav-item" :class="{ active: activeMenu === 'home' }" @click="handleMenuSelect('home')">
        <el-icon :size="22"><HomeFilled /></el-icon>
        <span>首页</span>
      </div>
      <div class="mobile-nav-item" :class="{ active: activeMenu === 'cart' }" @click="handleMenuSelect('cart')">
        <el-icon :size="22"><ShoppingCart /></el-icon>
        <span>购物车</span>
      </div>
      <div class="mobile-nav-item" :class="{ active: activeMenu === 'orders' }" @click="handleMenuSelect('orders')">
        <el-icon :size="22"><List /></el-icon>
        <span>订单</span>
      </div>
      <div class="mobile-nav-item" :class="{ active: activeMenu === 'profile' }" @click="handleMenuSelect('profile')">
        <el-icon :size="22"><User /></el-icon>
        <span>我的</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import Cookies from 'js-cookie'
import {
  getFavorites,
  removeFavorite as removeFavoriteApi,
  addToCart as addToCartApi
} from '@/api/manager'
import { emitFavoriteRemoved, useFavoriteEvents, FavoriteEvents } from '@/utils/favoriteEvents'
import {
  ShoppingBag,
  PictureFilled,
  ShoppingCart,
  Delete,
  HomeFilled,
  List,
  User
} from '@element-plus/icons-vue'

const router = useRouter()
const activeMenu = ref('favorites')
const loading = ref(false)
const favorites = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 加载收藏列表
const loadFavorites = async (page = 1) => {
  const adminInfo = Cookies.get('admin_info')
  if (!adminInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  loading.value = true
  currentPage.value = page

  try {
    const response = await getFavorites(page, pageSize.value)
    if (response.data && response.data.success) {
      const data = response.data.data
      favorites.value = data.records || []
      total.value = data.total || 0
    } else {
      ElMessage.error('获取收藏列表失败')
    }
  } catch (err) {
    console.error('获取收藏列表失败:', err)
    if (err.response?.status === 401) {
      ElMessage.warning('登录已过期，请重新登录')
      router.push('/login')
    } else {
      ElMessage.error('获取收藏列表失败')
    }
  } finally {
    loading.value = false
  }
}

// 取消收藏
const removeFavorite = async (productId) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await removeFavoriteApi(productId)

    // 触发事件通知其他页面
    emitFavoriteRemoved(productId)

    ElMessage.success('取消收藏成功')
    // 重新加载列表
    await loadFavorites(currentPage.value)
  } catch (err) {
    if (err !== 'cancel') {
      console.error('取消收藏失败:', err)
      ElMessage.error('取消收藏失败')
    }
  }
}

// 加入购物车
const addToCart = async (item) => {
  try {
    await addToCartApi({
      productId: item.productId,
      quantity: 1
    })
    ElMessage.success('已加入购物车')
  } catch (err) {
    console.error('加入购物车失败:', err)
    ElMessage.error('加入购物车失败')
  }
}

// 跳转到商品详情
const goToProduct = (productId) => {
  router.push(`/product/${productId}`)
}

// 返回首页
const goToHome = () => {
  router.push('/')
}

// 分页切换
const handlePageChange = (page) => {
  loadFavorites(page)
}

// 每页数量变化
const handlePageSizeChange = () => {
  loadFavorites(1)
}

// 菜单选择
const handleMenuSelect = (key) => {
  if (key === 'home') {
    router.push('/')
  } else if (key === 'cart') {
    router.push('/cart')
  } else if (key === 'orders') {
    router.push('/orders')
  } else if (key === 'profile') {
    router.push('/profile')
  }
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

// 组件挂载时加载数据
onMounted(() => {
  loadFavorites()
})

// 设置事件监听 - 监听其他页面的收藏变化
const { cleanup } = useFavoriteEvents(
  // 当其他页面添加收藏时，刷新当前列表
  async () => {
    await loadFavorites(currentPage.value)
  },
  // 当其他页面移除收藏时，刷新当前列表
  async () => {
    await loadFavorites(currentPage.value)
  }
)

// 组件卸载时清理事件监听
onUnmounted(() => {
  cleanup()
})
</script>

<style scoped>
.favorites-container {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 顶部导航栏 */
.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
  height: 64px;
  padding: 0 50px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  max-width: 1400px;
  margin: 0 auto;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  cursor: pointer;
}

.nav-menu {
  flex: 1;
  margin: 0 50px;
  border-bottom: none;
}

/* 收藏内容 */
.favorites-content {
  max-width: 1400px;
  margin: 20px auto;
  padding: 0 20px;
}

.favorites-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
}

.favorites-header h2 {
  font-size: 24px;
  color: #303133;
  margin: 0;
}

.favorites-header .count {
  font-size: 14px;
  color: #909399;
}

/* 收藏列表 */
.favorites-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.favorite-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  transition: all 0.3s;
}

.favorite-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.item-image {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
}

.image-error {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 32px;
}

.item-info {
  flex: 1;
}

.item-name {
  font-size: 16px;
  color: #303133;
  margin: 0 0 10px 0;
  cursor: pointer;
}

.item-name:hover {
  color: #409eff;
}

.item-price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
  margin-bottom: 5px;
}

.item-time {
  font-size: 12px;
  color: #909399;
}

.item-actions {
  display: flex;
  gap: 10px;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  padding: 30px 0;
}

/* 移动端底部导航栏 */
.mobile-nav {
  display: none;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 56px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  justify-content: space-around;
  align-items: center;
}

.mobile-nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  padding: 6px 16px;
  color: #909399;
  cursor: pointer;
  transition: all 0.3s;
}

.mobile-nav-item span {
  font-size: 11px;
}

.mobile-nav-item.active {
  color: #ff6a00;
}

.mobile-nav-item:active {
  transform: scale(0.95);
}

/* 响应式布局 */
@media (max-width: 768px) {
  .header {
    padding: 0 20px;
  }

  .nav-menu {
    display: none;
  }

  .mobile-nav {
    display: flex;
  }

  .favorites-content {
    padding-bottom: 70px;
  }

  .favorite-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .item-image {
    width: 100%;
    height: 200px;
  }

  .item-actions {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>
