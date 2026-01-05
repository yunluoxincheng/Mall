<template>
  <div class="cart-container">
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

    <!-- 购物车内容 -->
    <div class="cart-content">
      <div class="cart-header">
        <h2>我的购物车</h2>
        <el-tag v-if="isLoggedIn" type="info" size="large">共 {{ cartItems.length }} 件商品</el-tag>
      </div>

      <!-- 未登录提示 -->
      <el-empty v-if="!isLoggedIn" description="请先登录查看购物车">
        <el-button type="primary" @click="goToLogin">去登录</el-button>
      </el-empty>

      <!-- 空购物车提示 -->
      <el-empty v-else-if="isLoggedIn && cartItems.length === 0" description="购物车还是空的，快去添加商品吧！">
        <el-button type="primary" @click="goToHome">去购物</el-button>
      </el-empty>

      <!-- 购物车列表 -->
      <div v-else class="cart-list">
        <!-- 表头 -->
        <div class="cart-table-header">
          <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
          <span class="col-product">商品信息</span>
          <span class="col-price">单价</span>
          <span class="col-quantity">数量</span>
          <span class="col-total">小计</span>
          <span class="col-action">操作</span>
        </div>

        <!-- 购物车商品项 -->
        <div class="cart-items">
          <div v-for="item in cartItems" :key="item.id" class="cart-item">
            <el-checkbox v-model="item.selected" @change="handleItemSelect(item)"></el-checkbox>
            
            <div class="item-product">
              <el-image 
                :src="item.image" 
                fit="cover"
                class="product-image"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><PictureFilled /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="product-info">
                <h3>{{ item.name }}</h3>
                <p class="product-spec" v-if="item.spec">{{ item.spec }}</p>
              </div>
            </div>

            <div class="item-price">
              <span class="price">¥{{ item.price }}</span>
            </div>

            <div class="item-quantity">
              <el-input-number 
                v-model="item.quantity" 
                :min="1" 
                :max="item.stock"
                @change="handleQuantityChange(item)"
              />
              <span class="stock-info">库存: {{ item.stock }}</span>
            </div>

            <div class="item-total">
              <span class="total-price">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
            </div>

            <div class="item-action">
              <el-button 
                type="danger" 
                text 
                :icon="Delete"
                @click="handleRemoveItem(item)"
              >
                删除
              </el-button>
            </div>
          </div>
        </div>

        <!-- 底部结算栏 -->
        <div class="cart-footer">
          <div class="footer-left">
            <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
            <el-button text type="danger" @click="handleRemoveSelected">删除选中商品</el-button>
          </div>
          
          <div class="footer-right">
            <div class="total-info">
              <span class="label">已选商品 <span class="count">{{ selectedCount }}</span> 件</span>
              <div class="total-price-info">
                <span class="label">总计：</span>
                <span class="total-amount">¥{{ totalAmount }}</span>
              </div>
            </div>
            <el-button 
              type="primary" 
              size="large"
              :disabled="selectedCount === 0"
              @click="handleCheckout"
            >
              结算
            </el-button>
          </div>
        </div>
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import Cookies from 'js-cookie'
import { 
  getCartList,
  updateCartItem,
  deleteCartItem,
  batchDeleteCartItems,
  selectAll as selectAllApi
} from '@/api/manager'
import { 
  ShoppingBag, 
  PictureFilled,
  Delete,
  HomeFilled,
  ShoppingCart,
  List,
  User
} from '@element-plus/icons-vue'

const router = useRouter()
const activeMenu = ref('cart')
const loading = ref(false)
const isLoggedIn = ref(false)

// 购物车数据
const cartItems = ref([])

// 检查登录状态
const checkLoginStatus = () => {
  const adminInfo = Cookies.get('admin_info')
  const token = Cookies.get('admin_token')
  isLoggedIn.value = !!(adminInfo && token)
  return isLoggedIn.value
}

// 加载购物车数据
const loadCartData = async () => {
  // 检查登录状态
  if (!checkLoginStatus()) {
    console.log('用户未登录，不加载购物车数据')
    return
  }

  loading.value = true
  try {
    const response = await getCartList()
    console.log('购物车响应:', response)
    if (response.data && response.data.success) {
      const data = response.data.data || []
      cartItems.value = data.map(item => ({
        id: item.id,
        productId: item.productId,
        name: item.productName,
        price: item.productPrice,
        quantity: item.quantity,
        stock: item.stock || 999,
        image: item.productImage,
        selected: item.selected
      }))
      console.log('购物车数据加载成功:', cartItems.value.length, '件商品')
    } else {
      ElMessage.error('获取购物车失败')
      cartItems.value = []
    }
  } catch (err) {
    console.error('获取购物车失败:', err)
    if (err.response?.status === 401) {
      ElMessage.warning('登录已过期，请重新登录')
      isLoggedIn.value = false
      // 清空 Cookie
      Cookies.remove('admin_info')
      Cookies.remove('admin_token')
    } else {
      // 其他错误不显示，只记录日志
      console.error('加载购物车错误:', err.response?.data?.message || err.message)
      cartItems.value = []
    }
  } finally {
    loading.value = false
  }
}

// 全选状态
const selectAll = computed({
  get() {
    return cartItems.value.length > 0 && cartItems.value.every(item => item.selected)
  },
  set(val) {
    cartItems.value.forEach(item => item.selected = val)
  }
})

// 已选商品数量
const selectedCount = computed(() => {
  return cartItems.value.filter(item => item.selected).length
})

// 总金额
const totalAmount = computed(() => {
  const total = cartItems.value
    .filter(item => item.selected)
    .reduce((sum, item) => sum + item.price * item.quantity, 0)
  return total.toFixed(2)
})

// 处理全选
const handleSelectAll = async (val) => {
  try {
    await selectAllApi(val)
    cartItems.value.forEach(item => item.selected = val)
  } catch (err) {
    console.error('操作失败:', err)
    ElMessage.error('操作失败')
  }
}

// 处理单个商品选择
const handleItemSelect = async (item) => {
  try {
    await updateCartItem(item.id, { selected: item.selected })
  } catch (err) {
    console.error('操作失败:', err)
    item.selected = !item.selected // 回滚
    ElMessage.error('操作失败')
  }
}

// 处理数量变化
const handleQuantityChange = async (item) => {
  if (item.quantity > item.stock) {
    item.quantity = item.stock
    ElMessage.warning('已达到库存上限')
    return
  }
  
  try {
    await updateCartItem(item.id, { quantity: item.quantity })
  } catch (err) {
    console.error('更新失败:', err)
    ElMessage.error('更新失败')
    loadCartData() // 重新加载
  }
}

// 删除单个商品
const handleRemoveItem = (item) => {
  ElMessageBox.confirm(
    '确定要删除该商品吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      console.log('将要删除的单个商品ID:', item.id)
      await deleteCartItem(item.id)
      const index = cartItems.value.findIndex(i => i.id === item.id)
      if (index > -1) {
        cartItems.value.splice(index, 1)
      }
      ElMessage.success('删除成功')
    } catch (err) {
      console.error('删除失败:', err)
      console.error('错误详情:', err.response)
      ElMessage.error('删除失败: ' + (err.response?.data?.message || err.message))
    }
  }).catch(() => {
    // 取消删除
  })
}

// 删除选中商品
const handleRemoveSelected = () => {
  const selectedItems = cartItems.value.filter(item => item.selected)
  if (selectedItems.length === 0) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }
  
  ElMessageBox.confirm(
    `确定要删除选中的 ${selectedItems.length} 件商品吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      const cartIds = selectedItems.map(item => item.id)
      console.log('将要删除的购物车ID:', cartIds)
      await batchDeleteCartItems(cartIds)
      cartItems.value = cartItems.value.filter(item => !item.selected)
      ElMessage.success('删除成功')
    } catch (err) {
      console.error('删除失败:', err)
      ElMessage.error('删除失败: ' + (err.response?.data?.message || err.message))
    }
  }).catch(() => {
    // 取消删除
  })
}

// 结算
const handleCheckout = () => {
  const selectedItems = cartItems.value.filter(item => item.selected)
  if (selectedItems.length === 0) {
    ElMessage.warning('请先选择要结算的商品')
    return
  }
  
  // 将选中的商品保存到 sessionStorage
  sessionStorage.setItem('checkoutItems', JSON.stringify(selectedItems))
  
  // 跳转到结算页面
  router.push('/checkout')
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
  } else if (key === 'category') {
    ElMessage.info('分类功能开发中...')
  }
}

// 跳转到首页
const goToHome = () => {
  router.push('/')
}

// 跳转到登录页
const goToLogin = () => {
  router.push('/login')
}

// 组件挂载时加载数据
onMounted(() => {
  loadCartData()
})
</script>

<style scoped>
.cart-container {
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

/* 购物车内容 */
.cart-content {
  max-width: 1400px;
  margin: 20px auto;
  padding: 0 20px;
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
}

.cart-header h2 {
  font-size: 24px;
  color: #303133;
  margin: 0;
}

/* 购物车列表 */
.cart-list {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
}

.cart-table-header {
  display: grid;
  grid-template-columns: 50px 2fr 120px 180px 120px 100px;
  align-items: center;
  padding: 15px 20px;
  background: #f5f7fa;
  border-radius: 4px;
  font-weight: bold;
  color: #606266;
  margin-bottom: 15px;
}

.cart-items {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-bottom: 20px;
}

.cart-item {
  display: grid;
  grid-template-columns: 50px 2fr 120px 180px 120px 100px;
  align-items: center;
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  transition: all 0.3s;
}

.cart-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.item-product {
  display: flex;
  gap: 15px;
  align-items: center;
}

.product-image {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  overflow: hidden;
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

.product-info h3 {
  font-size: 16px;
  color: #303133;
  margin-bottom: 8px;
  font-weight: 500;
}

.product-spec {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.item-price .price {
  font-size: 18px;
  color: #303133;
  font-weight: 500;
}

.item-quantity {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stock-info {
  font-size: 12px;
  color: #909399;
}

.item-total .total-price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
}

.item-action {
  text-align: center;
}

/* 底部结算栏 */
.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-top: 2px solid #ebeef5;
  margin-top: 20px;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 30px;
}

.total-info {
  text-align: right;
}

.total-info .label {
  font-size: 14px;
  color: #606266;
  margin-right: 10px;
}

.total-info .count {
  color: #f56c6c;
  font-weight: bold;
}

.total-price-info {
  margin-top: 8px;
}

.total-price-info .label {
  font-size: 16px;
  color: #303133;
}

.total-amount {
  font-size: 28px;
  color: #f56c6c;
  font-weight: bold;
}

/* 移动端底部导航栏 - 默认隐藏 */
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
@media (max-width: 1200px) {
  .cart-table-header,
  .cart-item {
    grid-template-columns: 40px 1.5fr 100px 150px 100px 80px;
  }
}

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

  .cart-content {
    padding-bottom: 70px;
  }
  
  .cart-table-header {
    display: none;
  }
  
  .cart-item {
    grid-template-columns: 1fr;
    gap: 15px;
  }
  
  .item-product {
    grid-column: 1;
  }
  
  .cart-footer {
    flex-direction: column;
    gap: 15px;
    bottom: 60px;
  }
  
  .footer-left,
  .footer-right {
    width: 100%;
    justify-content: space-between;
  }
}
</style>
