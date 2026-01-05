<template>
  <div class="coupon-center-container">
    <!-- 返回按钮 -->
    <div class="coupon-header">
      <el-button type="primary" plain @click="goBack" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <div class="header-info">
        <h1>优惠券中心</h1>
        <p class="header-desc">领取优惠券，享受更多折扣</p>
      </div>
    </div>

    <!-- 用户信息概览 -->
    <div class="user-coupon-summary" v-if="userInfo.userId">
      <div class="summary-item">
        <div class="summary-label">可用优惠券</div>
        <div class="summary-value">{{ availableCouponCount }}</div>
      </div>
      <div class="summary-item">
        <div class="summary-label">已使用</div>
        <div class="summary-value">{{ usedCouponCount }}</div>
      </div>
      <div class="summary-item">
        <div class="summary-label">已过期</div>
        <div class="summary-value">{{ expiredCouponCount }}</div>
      </div>
      <div class="summary-item">
        <div class="summary-label">总计</div>
        <div class="summary-value">{{ totalCouponCount }}</div>
      </div>
    </div>

    <!-- 标签页 -->
    <el-tabs v-model="activeTab" class="coupon-tabs">
      <!-- 可领取优惠券 -->
      <el-tab-pane label="可领取优惠券" name="available">
        <div class="coupon-list">
          <el-empty v-if="availableCoupons.length === 0" description="暂无可领取的优惠券" />
          
          <div v-for="coupon in availableCoupons" :key="coupon.id" class="coupon-card">
            <div class="coupon-badge" v-if="!coupon.received">新</div>
            <!-- 新人专享形章 -->
            <div class="new-user-badge" v-if="coupon.userLimit === 1 && coupon.description && coupon.description.includes('新')">新人专享</div>
            <!-- 优惠券图片 -->
            <div class="coupon-image" v-if="coupon.image">
              <img :src="coupon.image" :alt="coupon.name" />
            </div>
            <div class="coupon-content">
              <div class="coupon-info">
                <div class="coupon-type-tag">{{ coupon.type === 'FIXED_AMOUNT' ? '满减' : '折扣' }}</div>
                <h3 class="coupon-name">{{ coupon.name }}</h3>
                <p class="coupon-desc">{{ coupon.description }}</p>
                
                <div class="coupon-details">
                  <span v-if="coupon.type === 'FIXED_AMOUNT'" class="discount-tag">
                    <span class="discount-symbol">¥</span>
                    <span class="discount-value">{{ coupon.discountAmount }}</span>
                  </span>
                  <span v-else-if="coupon.type === 'PERCENTAGE'" class="discount-tag">
                    <span class="discount-value">{{ coupon.discountPercentage }}折</span>
                  </span>
                  
                  <div class="coupon-condition">
                    <span v-if="coupon.minAmount > 0" class="condition-item">
                      <el-icon><DocumentCopy /></el-icon>
                      满¥{{ coupon.minAmount }}可用
                    </span>
                    <span class="condition-item">
                      <el-icon><Clock /></el-icon>
                      {{ formatDate(coupon.startTime) }} ~ {{ formatDate(coupon.endTime) }}
                    </span>
                  </div>
                </div>
              </div>
              
              <div class="coupon-action">
                <el-button 
                  type="primary" 
                  @click="receiveCouponHandler(coupon)"
                  :loading="receivingCouponId === coupon.id"
                  v-if="!coupon.received"
                  class="receive-btn"
                  :disabled="coupon.userLimit === 1 && coupon.userClaimed >= 1"
                >
                  {{ coupon.userLimit === 1 && coupon.userClaimed >= 1 ? '已领取' : '立即领取' }}
                </el-button>
                <el-button plain disabled v-else class="received-btn">
                  <el-icon><Check /></el-icon>
                  已领取
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <!-- 我的优惠券 -->
      <el-tab-pane label="我的优惠券" name="my-coupons">
        <!-- 优惠券分类过滤 -->
        <div class="my-coupons-filter" v-if="myCoupons.length > 0">
          <el-button 
            v-for="status in ['AVAILABLE', 'USED', 'EXPIRED']" 
            :key="status"
            :type="currentCouponStatus === status ? 'primary' : 'default'"
            size="small"
            @click="filterMyCouponsByStatus(status)"
            class="filter-btn"
          >
            {{ status === 'AVAILABLE' ? '可用' : status === 'USED' ? '已使用' : '已过期' }}
            <span class="badge">{{ getStatusCount(status) }}</span>
          </el-button>
        </div>
        
        <!-- 优惠券列表 -->
        <div class="coupon-list">
          <el-empty 
            v-if="filteredMyCoupons.length === 0" 
            description="暂无优惠券"
            :image-size="100"
          >
            <template #default>
              <div class="empty-content">
                <div class="empty-text">您还没有领取优惠券</div>
                <el-button type="primary" @click="goToCouponCenter" class="empty-action-btn">
                  <el-icon><Plus /></el-icon>
                  前往领取优惠券
                </el-button>
              </div>
            </template>
          </el-empty>
          
          <div v-for="coupon in filteredMyCoupons" :key="coupon.id" class="coupon-card my-coupon">
            <div class="coupon-status-badge" :class="getCouponStatusClass(coupon.status)">
              {{ String(coupon.status || 'AVAILABLE').toUpperCase() === 'AVAILABLE' ? '可用' : String(coupon.status).toUpperCase() === 'USED' ? '已使用' : '已过期' }}
            </div>
            <!-- 优惠券图片 -->
            <div class="coupon-image" v-if="coupon.image">
              <img :src="coupon.image" :alt="coupon.name" />
            </div>
            <div class="coupon-content">
              <div class="coupon-info">
                <div class="coupon-type-tag">{{ coupon.type === 'FIXED_AMOUNT' ? '满减' : '折扣' }}</div>
                <h3 class="coupon-name">{{ coupon.name }}</h3>
                <p class="coupon-desc">{{ coupon.description }}</p>
                
                <div class="coupon-details">
                  <span v-if="coupon.type === 'FIXED_AMOUNT'" class="discount-tag">
                    <span class="discount-symbol">¥</span>
                    <span class="discount-value">{{ coupon.discountAmount }}</span>
                  </span>
                  <span v-else-if="coupon.type === 'PERCENTAGE'" class="discount-tag">
                    <span class="discount-value">{{ coupon.discountPercentage }}折</span>
                  </span>
                  
                  <div class="coupon-condition">
                    <span v-if="coupon.minAmount > 0" class="condition-item">
                      <el-icon><DocumentCopy /></el-icon>
                      满¥{{ coupon.minAmount }}可用
                    </span>
                    <span class="condition-item">
                      <el-icon><Clock /></el-icon>
                      {{ formatDate(coupon.startTime) }} ~ {{ formatDate(coupon.endTime) }}
                    </span>
                  </div>
                </div>
              </div>
              
              <div class="coupon-action-my">
                <el-button 
                  v-if="coupon.status === 'AVAILABLE' || coupon.status === 0"
                  type="primary"
                  @click="useCoupon(coupon)"
                  class="use-btn"
                >
                  <el-icon><ShoppingCart /></el-icon>
                  去使用
                </el-button>
                <span v-else-if="coupon.status === 'USED' || coupon.status === 1" class="status-text used">
                  <el-icon><SuccessFilled /></el-icon>
                  已使用
                </span>
                <span v-else class="status-text expired">
                  <el-icon><CircleCloseFilled /></el-icon>
                  已过期
                </span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 获取更多优惠券提示 -->
        <div v-if="myCoupons.length > 0" class="get-more-coupons">
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <el-icon style="color: #FF6A00; font-size: 18px;"><Discount /></el-icon>
                <span class="card-title">获取更多优惠</span>
              </div>
            </template>
            <div class="card-content">
              <p>还有更多优惠券等你来领取，立即前往优惠券中心！</p>
              <el-button type="primary" @click="goToCouponCenter" class="get-more-btn">
                <el-icon><Plus /></el-icon>
                前往优惠券中心
              </el-button>
            </div>
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  ArrowLeft,
  DocumentCopy,
  Clock,
  Check,
  Plus,
  ShoppingCart,
  SuccessFilled,
  CircleCloseFilled,
  Discount
} from '@element-plus/icons-vue'
import { getCouponTemplates, receiveCoupon, getMyCoupons } from '@/api/manager'

const router = useRouter()

const activeTab = ref('available')
const availableCoupons = ref([])
const myCoupons = ref([])
const receivingCouponId = ref(null)
const userInfo = ref({ userId: null })
const currentCouponStatus = ref('AVAILABLE')

// 计算优惠券统计
const availableCouponCount = computed(() => {
  return myCoupons.value.filter(c => String(c.status || '').toUpperCase() === 'AVAILABLE').length
})
const usedCouponCount = computed(() => {
  return myCoupons.value.filter(c => String(c.status || '').toUpperCase() === 'USED').length
})
const expiredCouponCount = computed(() => {
  return myCoupons.value.filter(c => String(c.status || '').toUpperCase() === 'EXPIRED').length
})
const totalCouponCount = computed(() => {
  return myCoupons.value.length
})

// 过滤后的我的优惠券
const filteredMyCoupons = computed(() => {
  if (currentCouponStatus.value === 'ALL') {
    return myCoupons.value
  }
  return myCoupons.value.filter(c => {
    const status = String(c.status || 'AVAILABLE').toUpperCase()
    return status === currentCouponStatus.value
  })
})

// 获取优惠券状态样式
const getCouponStatusClass = (status) => {
  if (!status) return 'status-available'
  return `status-${String(status).toLowerCase()}`
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

// 加载可领取优惠券
const loadAvailableCoupons = async () => {
  try {
    const response = await getCouponTemplates(1, 50)
    if (response.data && response.data.success) {
      const records = response.data.data.records || []
      // 数据验证
      availableCoupons.value = records.map(coupon => ({
        ...coupon,
        type: coupon.type || 'FIXED_AMOUNT',
        discountAmount: coupon.discountAmount || 0,
        discountPercentage: coupon.discountPercentage || 0,
        description: coupon.description || '',
        minAmount: coupon.minAmount || 0,
        userLimit: coupon.userLimit || 0,
        userClaimed: coupon.userClaimed || 0
      }))
    }
  } catch (error) {
    console.error('加载优惠券失败:', error)
    availableCoupons.value = []
  }
}

// 加载我的优惠券
const loadMyCoupons = async () => {
  try {
    const response = await getMyCoupons('', 1, 50)
    if (response.data && response.data.success) {
      const records = response.data.data.records || []
      // 数据验证
      myCoupons.value = records.map(coupon => ({
        ...coupon,
        status: coupon.status || 'AVAILABLE',
        type: coupon.type || 'FIXED_AMOUNT',
        discountAmount: coupon.discountAmount || 0,
        discountPercentage: coupon.discountPercentage || 0,
        description: coupon.description || '',
        minAmount: coupon.minAmount || 0,
        startTime: coupon.startTime || '',
        endTime: coupon.endTime || ''
      }))
    }
  } catch (error) {
    console.error('加载我的优惠券失败:', error)
    myCoupons.value = []
  }
}

// 领取优惠券
const receiveCouponHandler = async (coupon) => {
  receivingCouponId.value = coupon.id
  try {
    // 检查新人优惠券是否已领取
    if (coupon.userLimit === 1 && coupon.userClaimed >= 1) {
      ElMessage.warning('新人优惠券只能领取一次！')
      receivingCouponId.value = null
      return
    }
    
    const response = await receiveCoupon(coupon.id)
    if (response.data && response.data.success) {
      ElMessage.success('优惠券领取成功！')
      coupon.received = true
      coupon.userClaimed = (coupon.userClaimed || 0) + 1
      loadMyCoupons()
    } else {
      ElMessage.warning(response.data.msg || '领取失败')
    }
  } catch (error) {
    console.error('领取优惠券失败:', error)
    if (error.response?.status === 401) {
      ElMessage.warning('请先登录')
      router.push('/login')
    } else if (error.response?.data?.code === 'COUPON_ALREADY_RECEIVED') {
      ElMessage.warning('您已经领取过该优惠券')
    } else {
      ElMessage.error('领取失败: ' + (error.response?.data?.msg || error.message))
    }
  } finally {
    receivingCouponId.value = null
  }
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 按状态筛选我的优惠券
const filterMyCouponsByStatus = (status) => {
  currentCouponStatus.value = status
}

// 获取指定状态的优惠券数量
const getStatusCount = (status) => {
  return myCoupons.value.filter(c => {
    const couponStatus = String(c.status || 'AVAILABLE').toUpperCase()
    return couponStatus === status
  }).length
}

// 使用优惠券
const useCoupon = (coupon) => {
  ElMessage.success(`已选中优惠券：${coupon.name}，请前往下单使用`)
  // 可以传递旅店数据，算了，常见的做法是跳转到转移页面和下单页面
  router.push('/checkout')
}

// 前往优惠券中心
const goToCouponCenter = () => {
  activeTab.value = 'available'
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(() => {
  loadAvailableCoupons()
  loadMyCoupons()
})
</script>

<style scoped>
.coupon-center-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 40px 20px;
}

.coupon-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  max-width: 1400px;
  margin-left: auto;
  margin-right: auto;
}

.header-info {
  flex: 1;
}

.header-info h1 {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 8px 0;
  color: #303133;
  background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-desc {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.back-btn {
  border-radius: 50px !important;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.user-coupon-summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 15px;
  max-width: 1400px;
  margin: 0 auto 30px;
}

.summary-item {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  text-align: center;
  border: 1px solid rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
}

.summary-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(255, 106, 0, 0.12);
}

.summary-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.summary-value {
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.coupon-tabs {
  max-width: 1400px;
  margin: 0 auto;
}

.coupon-tabs :deep(.el-tabs__header) {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  border-radius: 20px 20px 0 0;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.coupon-tabs :deep(.el-tabs__content) {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 0 0 20px 20px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.coupon-tabs :deep(.el-tabs__nav) {
  border: none;
  padding: 0 20px;
}

.coupon-list {
  padding: 30px 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.coupon-card {
  background: linear-gradient(135deg, #fff 0%, #f8f9fa 100%);
  border-radius: 12px;
  border: 1px solid #f0f0f0;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.06);
  position: relative;
}

.new-user-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #ff1493 0%, #ff69b4 100%);
  color: white;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  z-index: 1;
}

.coupon-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%);
  color: white;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  z-index: 1;
}

.coupon-image {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.coupon-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px;
}

.coupon-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(255, 106, 0, 0.15);
  border-color: rgba(255, 106, 0, 0.3);
}

.coupon-card.my-coupon {
  border-left: 4px solid #ff6a00;
}

.coupon-status-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  z-index: 1;
  color: white;
}

.status-available {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
}

.status-used {
  background: #909399;
}

.status-expired {
  background: #e4e7eb;
  color: #909399;
}

.coupon-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  gap: 20px;
}

.coupon-info {
  flex: 1;
}

.coupon-type-tag {
  display: inline-block;
  padding: 4px 10px;
  background: linear-gradient(135deg, rgba(255, 106, 0, 0.1) 0%, rgba(255, 149, 0, 0.1) 100%);
  color: #ff6a00;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  margin-bottom: 8px;
}

.coupon-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px 0;
}

.coupon-desc {
  font-size: 13px;
  color: #909399;
  margin: 0 0 12px 0;
}

.coupon-details {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.discount-tag {
  display: inline-flex;
  align-items: baseline;
  gap: 2px;
  padding: 8px 12px;
  background: linear-gradient(135deg, rgba(255, 106, 0, 0.1) 0%, rgba(255, 149, 0, 0.1) 100%);
  border-radius: 8px;
  border-left: 3px solid #ff6a00;
  width: fit-content;
}

.discount-symbol {
  font-size: 12px;
  color: #ff6a00;
  font-weight: 600;
}

.discount-value {
  font-size: 20px;
  color: #ff6a00;
  font-weight: 700;
}

.coupon-condition {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 12px;
  color: #909399;
}

.condition-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.coupon-action {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 100px;
}

.receive-btn, .received-btn {
  border-radius: 8px;
  font-weight: 600;
}

.receive-btn {
  background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%) !important;
  border: none !important;
  color: white !important;
}

.received-btn {
  background: #f0f0f0 !important;
  color: #909399 !important;
}

/* 我的优惠券样式 */
.my-coupons-filter {
  padding: 20px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 8px;
  margin-bottom: 20px;
}

.filter-btn {
  position: relative;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.filter-btn .badge {
  display: inline-block;
  margin-left: 6px;
  padding: 2px 6px;
  background: rgba(0, 0, 0, 0.1);
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 40px 20px;
}

.empty-text {
  font-size: 16px;
  color: #909399;
  font-weight: 500;
}

.empty-action-btn {
  background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%) !important;
  border: none !important;
  color: white !important;
  border-radius: 8px !important;
  padding: 8px 20px !important;
  font-weight: 600;
}

.coupon-action-my {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 120px;
}

.use-btn {
  background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%) !important;
  border: none !important;
  color: white !important;
  border-radius: 8px !important;
  font-weight: 600 !important;
  flex-shrink: 0;
}

.status-text {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
}

.status-text.used {
  background: #e8f5e9;
  color: #67c23a;
}

.status-text.expired {
  background: #f5f5f5;
  color: #909399;
}

.get-more-coupons {
  padding: 20px;
  margin-top: 20px;
}

.get-more-coupons .el-card {
  border-radius: 12px;
  border: 1px solid rgba(255, 106, 0, 0.2);
  background: linear-gradient(135deg, rgba(255, 106, 0, 0.02) 0%, rgba(255, 149, 0, 0.02) 100%);
}

.get-more-coupons .card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #303133;
}

.get-more-coupons .card-title {
  font-size: 14px;
  font-weight: 600;
}

.card-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.card-content p {
  margin: 0;
  color: #606266;
  font-size: 14px;
  flex: 1;
}

.get-more-btn {
  background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%) !important;
  border: none !important;
  color: white !important;
  border-radius: 8px !important;
  padding: 8px 20px !important;
  font-weight: 600 !important;
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .card-content {
    flex-direction: column;
    align-items: stretch;
  }
  
  .get-more-btn {
    width: 100% !important;
  }
  
  .coupon-action-my {
    justify-content: flex-end;
  }
  
  .status-text {
    justify-content: center;
  }
}
</style>
