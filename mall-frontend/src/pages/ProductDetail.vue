<template>
  <div class="product-detail-container">
    <!-- 返回按钮 -->
    <div class="back-header">
      <el-button type="primary" plain @click="goBack">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <el-card v-if="product" class="detail-card" shadow="hover">
      <div class="product-main">
        <!-- 左侧：商品图片 -->
        <div class="product-images">
          <el-image 
            :src="currentImage" 
            fit="cover"
            class="main-image"
            :preview-src-list="imageList"
          >
            <template #error>
              <div class="image-error">
                <el-icon :size="50"><Picture /></el-icon>
              </div>
            </template>
          </el-image>
          
          <!-- 缩略图列表 -->
          <div class="thumbnail-list" v-if="imageList.length > 1">
            <div 
              v-for="(img, index) in imageList" 
              :key="index"
              class="thumbnail-item"
              :class="{ active: currentImage === img }"
              @click="currentImage = img"
            >
              <el-image :src="img" fit="cover" />
            </div>
          </div>
        </div>

        <!-- 右侧：商品信息 -->
        <div class="product-info">
          <!-- 标题 -->
          <h1 class="product-title">{{ product.name }}</h1>
          <p class="product-subtitle" v-if="product.subtitle">{{ product.subtitle }}</p>

          <!-- 价格区域 -->
          <div class="price-section">
            <div class="price-row">
              <span class="price-label">券后</span>
              <span class="current-price">{{ discountPrice }}</span>
            </div>
            <div class="original-price-row" v-if="product.originalPrice">
              <span class="label">优惠前</span>
              <span class="original-price">{{ product.originalPrice }}</span>
            </div>
            <div class="sales-row">
              <span class="sales-text">已售 {{ formatSales(product.sales) }}</span>
            </div>
          </div>

          <!-- 优惠信息 -->
          <div class="discount-info">
            <el-tag type="warning" size="small">
              <el-icon><Coin /></el-icon>
              淘金币可抵{{ coinDiscount }}元起
            </el-tag>
          </div>

          <!-- 承诺信息 -->
          <div class="promise-section">
            <div class="promise-item">
              <el-icon color="#67c23a"><CircleCheck /></el-icon>
              <span>承诺24小时内发货</span>
            </div>
          </div>

          <!-- 配送信息 -->
          <div class="delivery-section">
            <div class="delivery-item">
              <span class="label">快递:</span>
              <span class="value">免运费</span>
            </div>
            <div class="delivery-item">
              <el-icon><LocationInformation /></el-icon>
              <span>{{ deliveryFrom }} 至 {{ deliveryTo }}</span>
            </div>
          </div>

          <!-- 退换货信息 -->
          <div class="return-info">
            <el-icon color="#f56c6c"><WarningFilled /></el-icon>
            <span>不支持7天无理由退货</span>
          </div>

          <!-- 商品规格选择 -->
          <div class="spec-section">
            <div class="spec-title">商品规格</div>
            <el-radio-group v-model="selectedSpec" size="large">
              <el-radio-button value="small">小</el-radio-button>
              <el-radio-button value="medium">中</el-radio-button>
              <el-radio-button value="large">大</el-radio-button>
            </el-radio-group>
          </div>

          <!-- 数量选择 -->
          <div class="quantity-section">
            <div class="quantity-title">数量</div>
            <el-input-number 
              v-model="quantity" 
              :min="1" 
              :max="product.stock"
              size="large"
            />
            <span class="stock-info">库存: {{ product.stock }}</span>
          </div>

          <!-- 操作按钮 -->
          <div class="action-buttons">
            <el-button
              type="default"
              size="large"
              :loading="favoriteLoading"
              @click="handleToggleFavorite"
              class="favorite-btn"
              :class="{ 'is-favorited': isFavorited }"
            >
              <el-icon><Star /></el-icon>
              {{ isFavorited ? '已收藏' : '收藏' }}
            </el-button>
            <el-button type="warning" size="large" @click="addToCart">
              <el-icon><ShoppingCart /></el-icon>
              加入购物车
            </el-button>
            <el-button type="danger" size="large" @click="buyNow">
              立即购买
            </el-button>
          </div>
        </div>
      </div>

      <!-- 商品详情 -->
      <el-divider />
      <div class="product-description">
        <h2>商品详情</h2>
        <div class="description-content">
          {{ product.description }}
        </div>
      </div>

      <!-- 评论区域 -->
      <el-divider />
      <div class="comment-section">
        <h2>用户评价</h2>
        
        <!-- 发表评论 -->
        <div class="post-comment" v-if="userInfo.userId">
          <el-input
            v-model="newComment"
            type="textarea"
            :rows="4"
            placeholder="写下你的评价..."
            maxlength="500"
            show-word-limit
          />
          <div class="rating-row">
            <span>评分：</span>
            <el-rate v-model="newRating" />
            <el-button type="primary" @click="submitComment" style="margin-left: auto;">
              发表评价
            </el-button>
          </div>
        </div>
        <div v-else class="login-tip">
          <el-button type="primary" text @click="goToLogin">登录后评价</el-button>
        </div>

        <!-- 评论列表 -->
        <div class="comment-list">
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <div class="comment-header">
              <el-avatar :src="comment.userAvatar" :size="40">
                <el-icon><UserFilled /></el-icon>
              </el-avatar>
              <div class="comment-user-info">
                <div class="username">{{ comment.username }}</div>
                <el-rate v-model="comment.rating" disabled size="small" />
              </div>
              <div class="comment-time">{{ formatTime(comment.createTime) }}</div>
            </div>
            <div class="comment-content">{{ comment.content }}</div>
          </div>
          
          <el-empty v-if="comments.length === 0" description="暂无评价" />
        </div>
      </div>
    </el-card>

    <el-skeleton v-else :rows="10" animated />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from '@/axios'
import Cookies from 'js-cookie'
import { addToCart as addToCartApi, getCommentsByProductId, createComment, toggleFavorite, isFavorited as checkIsFavorited } from '@/api/manager'
import { emitFavoriteAdded, emitFavoriteRemoved } from '@/utils/favoriteEvents'
import {
  ArrowLeft,
  Picture,
  Coin,
  CircleCheck,
  LocationInformation,
  WarningFilled,
  ShoppingCart,
  UserFilled,
  Star
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

// 商品信息
const product = ref(null)
const currentImage = ref('')
const imageList = ref([])
const selectedSpec = ref('medium')
const quantity = ref(1)

// 用户信息
const userInfo = ref({
  userId: null,
  nickname: ''
})

// 评论相关
const newComment = ref('')
const newRating = ref(5)
const comments = ref([])

// 收藏相关
const isFavorited = ref(false)
const favoriteLoading = ref(false)

// 配送信息
const deliveryFrom = ref('上海')
const deliveryTo = ref('佛山 南海')

// 加载用户信息
const loadUserInfo = () => {
  const adminInfo = Cookies.get('admin_info')
  if (adminInfo) {
    try {
      const userInfoData = typeof adminInfo === 'string' ? JSON.parse(adminInfo) : adminInfo
      userInfo.value.userId = userInfoData.userId
      userInfo.value.nickname = userInfoData.nickname || userInfoData.username
    } catch (err) {
      console.error('解析用户信息失败:', err)
    }
  }
}

// 计算券后价格
const discountPrice = computed(() => {
  if (!product.value) return '0.00'
  const price = product.value.price
  const discount = (price * 0.025).toFixed(2) // 2.5% 折扣
  return (price - discount).toFixed(2)
})

// 计算淘金币抵扣
const coinDiscount = computed(() => {
  if (!product.value) return '0.00'
  return (product.value.price * 0.025).toFixed(2)
})

// 格式化销量
const formatSales = (sales) => {
  if (sales >= 10000) {
    return (sales / 10000).toFixed(1) + '万+'
  }
  return sales
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN')
}

// 加载商品详情
const loadProductDetail = async () => {
  const productId = route.params.id
  if (!productId) {
    ElMessage.error('商品ID不存在')
    router.push('/')
    return
  }

  try {
    const response = await axios.get(`/product/${productId}`)
    if (response.data && response.data.success) {
      product.value = response.data.data

      // 处理图片
      imageList.value = [product.value.image]
      if (product.value.images) {
        // 确保 images 是字符串
        const imagesStr = typeof product.value.images === 'string' ? product.value.images : ''
        if (imagesStr) {
          const additionalImages = imagesStr.split(',').filter(img => img.trim())
          imageList.value.push(...additionalImages)
        }
      }
      currentImage.value = imageList.value[0]

      // 加载评论
      loadComments()
      // 检查收藏状态
      checkFavoriteStatus()
    } else {
      ElMessage.error('获取商品详情失败')
      router.push('/')
    }
  } catch (err) {
    console.error('获取商品详情失败:', err)
    ElMessage.error('获取商品详情失败: ' + (err.response?.data?.message || err.message))
    router.push('/')
  }
}

// 加载评论
const loadComments = async () => {
  if (!product.value?.id) return

  try {
    const response = await getCommentsByProductId(product.value.id, 1, 10)
    if (response.data && response.data.success) {
      const records = response.data.data?.records || []
      comments.value = records.map(comment => ({
        id: comment.id,
        username: comment.userName || '匿名用户',
        userAvatar: comment.userAvatar || '',
        rating: comment.rating || 5,
        content: comment.content || '',
        createTime: new Date(comment.createTime)
      }))
    } else {
      comments.value = []
    }
  } catch (err) {
    console.error('加载评论失败:', err)
    comments.value = []
  }
}

// 提交评论
const submitComment = async () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }

  // 提示用户需要先购买商品
  ElMessage.warning('请先购买并完成订单后才能评价')

  // 跳转到订单页面
  setTimeout(() => {
    router.push('/orders')
  }, 1500)
}

// 加入购物车
const addToCart = async () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  if (!product.value || !product.value.id) {
    ElMessage.error('商品信息错误')
    return
  }
  
  try {
    await addToCartApi({
      productId: product.value.id,
      quantity: quantity.value
    })
    ElMessage.success(`已将${quantity.value}件商品加入购物车`)
  } catch (err) {
    console.error('加入购物车失败:', err)
    if (err.response?.status === 401) {
      ElMessage.warning('登录已过期，请重新登录')
      router.push('/login')
    } else {
      ElMessage.error('加入购物车失败: ' + (err.response?.data?.message || err.message))
    }
  }
}

// Buy now - create order directly
const buyNow = async () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  if (!product.value || !product.value.id) {
    ElMessage.error('商品信息错误')
    return
  }
  
  if (quantity.value <= 0) {
    ElMessage.warning('请选择购买数量')
    return
  }
  
  if (quantity.value > product.value.stock) {
    ElMessage.warning(`库存不足，最多可购买${product.value.stock}件`)
    return
  }
  
  try {
    // Create order with product details
    const orderData = {
      productId: product.value.id,
      productName: product.value.name,
      price: parseFloat(discountPrice.value),
      quantity: quantity.value,
      spec: selectedSpec.value,
      totalAmount: (parseFloat(discountPrice.value) * quantity.value).toFixed(2)
    }
    
    // Store order data and navigate to checkout
    sessionStorage.setItem('buyNowOrder', JSON.stringify(orderData))
    router.push('/checkout')
  } catch (err) {
    console.error('创建订单失败:', err)
    ElMessage.error('创建订单失败: ' + (err.response?.data?.message || err.message))
  }
}

// 返回
const goBack = () => {
  router.back()
}

// 跳转到登录
const goToLogin = () => {
  router.push('/login')
}

// 检查收藏状态
const checkFavoriteStatus = async () => {
  if (!userInfo.value.userId || !product.value?.id) {
    isFavorited.value = false
    return
  }

  try {
    const response = await checkIsFavorited(product.value.id)
    if (response.data && response.data.success) {
      isFavorited.value = response.data.data || false
    }
  } catch (err) {
    console.error('检查收藏状态失败:', err)
    isFavorited.value = false
  }
}

// 切换收藏状态
const handleToggleFavorite = async () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!product.value?.id) {
    ElMessage.error('商品信息错误')
    return
  }

  favoriteLoading.value = true
  try {
    const response = await toggleFavorite(product.value.id)
    if (response.data && response.data.success) {
      const newFavoriteStatus = response.data.data || false
      isFavorited.value = newFavoriteStatus

      // 触发事件通知其他页面
      if (newFavoriteStatus) {
        emitFavoriteAdded(product.value.id)
        ElMessage.success('收藏成功')
      } else {
        emitFavoriteRemoved(product.value.id)
        ElMessage.success('取消收藏成功')
      }
    } else {
      ElMessage.error(response.data?.message || '操作失败')
    }
  } catch (err) {
    console.error('操作收藏失败:', err)
    if (err.response?.status === 401) {
      ElMessage.warning('登录已过期，请重新登录')
      router.push('/login')
    } else {
      ElMessage.error('操作失败: ' + (err.response?.data?.message || err.message))
    }
  } finally {
    favoriteLoading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
  loadProductDetail()
})
</script>

<style scoped>
.product-detail-container {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}

.back-header {
  margin-bottom: 20px;
}

.detail-card {
  max-width: 1200px;
  margin: 0 auto;
}

.product-main {
  display: flex;
  gap: 40px;
  padding: 20px;
}

/* 左侧图片区域 */
.product-images {
  flex: 0 0 450px;
}

.main-image {
  width: 100%;
  height: 450px;
  border-radius: 8px;
  margin-bottom: 15px;
}

.image-error {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  background-color: #f5f7fa;
}

.thumbnail-list {
  display: flex;
  gap: 10px;
  overflow-x: auto;
}

.thumbnail-item {
  width: 80px;
  height: 80px;
  border: 2px solid transparent;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.thumbnail-item:hover,
.thumbnail-item.active {
  border-color: #409eff;
}

.thumbnail-item .el-image {
  width: 100%;
  height: 100%;
  border-radius: 4px;
}

/* 右侧信息区域 */
.product-info {
  flex: 1;
}

.product-title {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
  line-height: 1.5;
}

.product-subtitle {
  font-size: 14px;
  color: #909399;
  margin-bottom: 20px;
}

/* 价格区域 */
.price-section {
  background: linear-gradient(135deg, #fff5f5 0%, #fff9f9 100%);
  border: 1px solid #ffd0d0;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 10px;
}

.price-label {
  font-size: 16px;
  color: #f56c6c;
  font-weight: bold;
}

.current-price {
  font-size: 36px;
  color: #f56c6c;
  font-weight: bold;
}

.current-price::before {
  content: '¥';
  font-size: 24px;
}

.original-price-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.original-price-row .label {
  font-size: 14px;
  color: #909399;
}

.original-price {
  font-size: 16px;
  color: #909399;
  text-decoration: line-through;
}

.sales-row {
  display: flex;
  align-items: center;
}

.sales-text {
  font-size: 14px;
  color: #606266;
}

/* 优惠信息 */
.discount-info {
  margin-bottom: 20px;
}

/* 承诺信息 */
.promise-section {
  margin-bottom: 20px;
}

.promise-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #67c23a;
  font-size: 14px;
}

/* 配送信息 */
.delivery-section {
  margin-bottom: 20px;
}

.delivery-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
}

.delivery-item .label {
  font-weight: bold;
}

.delivery-item .value {
  color: #67c23a;
}

/* 退换货信息 */
.return-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
  padding: 10px;
  background-color: #fef0f0;
  border-radius: 4px;
  font-size: 14px;
  color: #f56c6c;
}

/* 规格选择 */
.spec-section {
  margin-bottom: 20px;
}

.spec-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #303133;
}

/* 数量选择 */
.quantity-section {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 30px;
}

.quantity-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.stock-info {
  font-size: 14px;
  color: #909399;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 15px;
}

.action-buttons .el-button {
  flex: 1;
  height: 50px;
  font-size: 16px;
}

.action-buttons .favorite-btn {
  flex: 0 0 100px;
}

.favorite-btn.is-favorited {
  color: #f56c6c;
  border-color: #f56c6c;
  background-color: #fef0f0;
}

.favorite-btn.is-favorited:hover {
  background-color: #fde2e2;
}

/* 商品详情 */
.product-description {
  padding: 20px;
}

.product-description h2 {
  font-size: 20px;
  margin-bottom: 15px;
  color: #303133;
}

.description-content {
  font-size: 14px;
  line-height: 1.8;
  color: #606266;
}

/* 评论区域 */
.comment-section {
  padding: 20px;
}

.comment-section h2 {
  font-size: 20px;
  margin-bottom: 20px;
  color: #303133;
}

.post-comment {
  margin-bottom: 30px;
}

.rating-row {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-top: 15px;
}

.login-tip {
  text-align: center;
  padding: 30px;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 30px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.comment-user-info {
  flex: 1;
}

.username {
  font-weight: bold;
  margin-bottom: 5px;
  color: #303133;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  font-size: 14px;
  line-height: 1.6;
  color: #606266;
}

@media (max-width: 768px) {
  .product-detail-container {
    padding: 10px;
  }

  .product-main {
    flex-direction: column;
  }
  
  .product-images {
    flex: 1;
  }

  .main-image {
    height: 300px;
  }

  .product-title {
    font-size: 18px;
  }

  .current-price {
    font-size: 28px;
  }

  .action-buttons {
    flex-direction: column;
  }

  .action-buttons .el-button {
    width: 100%;
  }

  .quantity-section {
    flex-wrap: wrap;
  }

  .detail-card {
    padding: 15px;
  }

  .comment-header {
    flex-wrap: wrap;
  }
}
</style>
