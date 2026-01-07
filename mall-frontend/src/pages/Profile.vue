<template>
  <div class="profile-container">
    <!-- 顶部回退按钮 -->
    <div class="back-header">
      <el-button type="primary" plain @click="goBackHome" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <!-- 用户信息卡片 -->
    <el-card class="user-info-card" shadow="hover">
      <div class="user-header">
        <div class="user-avatar-section" @click="goToUserDetail">
          <el-avatar :size="80" :src="userInfo.avatar" class="user-avatar">
            <el-icon :size="40"><UserFilled /></el-icon>
          </el-avatar>
          <div class="user-basic-info">
            <div class="user-name-row">
              <span class="user-name">{{ userInfo.nickname || '点击登录' }}</span>
              <el-tag v-if="userInfo.vipStatus" type="warning" size="small" class="vip-tag">
                <el-icon><Medal /></el-icon>
                {{ userInfo.vipLevel }}
              </el-tag>
            </div>
            <div class="user-id">ID: {{ userInfo.userId || '未登录' }}</div>
          </div>
        </div>
        <el-button type="danger" plain size="small" @click="handleLogout" class="logout-btn">
          <el-icon><SwitchButton /></el-icon>
          {{ userInfo.userId ? '退出登录' : '切换用户' }}
        </el-button>
      </div>

      <!-- 用户资产 -->
      <el-divider />
      <div class="user-assets">
        <div class="asset-item" @click="goToMemberCenter">
          <div class="asset-icon member-center">
            <el-icon :size="24"><Medal /></el-icon>
          </div>
          <div class="asset-info">
            <div class="asset-value">{{ userInfo.vipLevel }}</div>
            <div class="asset-label">会员中心</div>
          </div>
        </div>
        <div class="asset-item" @click="goToCoupons">
          <div class="asset-icon coupon">
            <el-icon :size="24"><Ticket /></el-icon>
          </div>
          <div class="asset-info">
            <div class="asset-value">{{ userInfo.coupons }}</div>
            <div class="asset-label">优惠券</div>
          </div>
        </div>
        <div class="asset-item" @click="goToPoints">
          <div class="asset-icon points">
            <el-icon :size="24"><Star /></el-icon>
          </div>
          <div class="asset-info">
            <div class="asset-value">{{ userInfo.points }}</div>
            <div class="asset-label">积分</div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 每日签到模块 -->
    <el-card v-if="userInfo.userId" class="signin-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Calendar /></el-icon>
            每日签到
          </span>
        </div>
      </template>
      <div class="signin-content">
        <div class="signin-info">
          <div class="continuous-days">
            <el-icon class="fire-icon"><Promotion /></el-icon>
            <span>已连续签到 <strong>{{ continuousDays }}</strong> 天</span>
          </div>
          <div class="signin-tips">每日签到可获得积分奖励</div>
        </div>
        <el-button
          :type="hasSignedToday ? 'info' : 'primary'"
          :disabled="hasSignedToday || signing"
          :loading="signing"
          @click="handleSignIn"
          class="signin-btn"
          size="large"
        >
          {{ hasSignedToday ? '已签到' : '立即签到' }}
        </el-button>
      </div>
    </el-card>

    <!-- 我的订单模块 -->
    <el-card class="order-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><List /></el-icon>
            我的订单
          </span>
          <el-button type="primary" text @click="goToAllOrders">
            查看全部
            <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </template>
      <div class="order-status-list">
        <div class="order-status-item" @click="goToOrders('unpaid')">
          <el-badge :value="orderCount.unpaid" :hidden="orderCount.unpaid === 0">
            <div class="status-icon unpaid">
              <el-icon :size="28"><Wallet /></el-icon>
            </div>
          </el-badge>
          <span class="status-label">待付款</span>
        </div>
        <div class="order-status-item" @click="goToOrders('unshipped')">
          <el-badge :value="orderCount.unshipped" :hidden="orderCount.unshipped === 0">
            <div class="status-icon unshipped">
              <el-icon :size="28"><Box /></el-icon>
            </div>
          </el-badge>
          <span class="status-label">待发货</span>
        </div>
        <div class="order-status-item" @click="goToOrders('shipped')">
          <el-badge :value="orderCount.shipped" :hidden="orderCount.shipped === 0">
            <div class="status-icon shipped">
              <el-icon :size="28"><Van /></el-icon>
            </div>
          </el-badge>
          <span class="status-label">待收货</span>
        </div>
        <div class="order-status-item" @click="goToOrders('received')">
          <el-badge :value="orderCount.received" :hidden="orderCount.received === 0">
            <div class="status-icon received">
              <el-icon :size="28"><ChatDotSquare /></el-icon>
            </div>
          </el-badge>
          <span class="status-label">待评价</span>
        </div>
        <div class="order-status-item" @click="goToOrders('refund')">
          <el-badge :value="orderCount.refund" :hidden="orderCount.refund === 0">
            <div class="status-icon refund">
              <el-icon :size="28"><RefreshLeft /></el-icon>
            </div>
          </el-badge>
          <span class="status-label">退款/售后</span>
        </div>
      </div>
    </el-card>

    <!-- 功能模块 -->
    <el-card class="function-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Grid /></el-icon>
            常用功能
          </span>
        </div>
      </template>
      <div class="function-list">
        <div class="function-item" @click="goToExpress">
          <div class="function-icon express">
            <el-icon :size="26"><Ship /></el-icon>
          </div>
          <span class="function-label">快递</span>
          <span class="function-desc">去寄/查快递</span>
        </div>
        <div class="function-item" @click="goToFavorites">
          <el-badge :value="favoriteCount" :hidden="favoriteCount === 0" :max="99">
            <div class="function-icon favorites">
              <el-icon :size="26"><Star /></el-icon>
            </div>
          </el-badge>
          <span class="function-label">收藏</span>
          <span class="function-desc">{{ favoriteCount }}件宝贝</span>
        </div>
        <div class="function-item" @click="goToFollowedShops">
          <el-badge :value="followedShopsCount" :hidden="followedShopsCount === 0" :max="99">
            <div class="function-icon followed-shops">
              <el-icon :size="26"><Shop /></el-icon>
            </div>
          </el-badge>
          <span class="function-label">关注店铺</span>
          <span class="function-desc">{{ followedShopsCount }}家店铺</span>
        </div>
        <div class="function-item" @click="goToFootprints">
          <div class="function-icon footprints">
            <el-icon :size="26"><Clock /></el-icon>
          </div>
          <span class="function-label">足迹</span>
          <span class="function-desc">浏览历史</span>
        </div>
        <div class="function-item" @click="goToPointsExchange">
          <div class="function-icon points-exchange">
            <el-icon :size="26"><Present /></el-icon>
          </div>
          <span class="function-label">积分兑换</span>
          <span class="function-desc">兑换好礼</span>
        </div>
      </div>
    </el-card>

    <!-- 管理员专用模块 -->
    <el-card v-if="isAdmin" class="admin-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="card-title">
            <el-icon><Setting /></el-icon>
            后台管理
          </span>
        </div>
      </template>
      <div class="admin-function-list">
        <div class="admin-function-item" @click="goToAdminOrders">
          <div class="admin-function-icon">
            <el-icon :size="28"><List /></el-icon>
          </div>
          <span class="admin-function-label">订单管理</span>
          <span class="admin-function-desc">管理订单发货</span>
        </div>
        <div class="admin-function-item" @click="goToAdminProducts">
          <div class="admin-function-icon">
            <el-icon :size="28"><Box /></el-icon>
          </div>
          <span class="admin-function-label">商品管理</span>
          <span class="admin-function-desc">管理商品库存</span>
        </div>
        <div class="admin-function-item" @click="goToAdminUsers">
          <div class="admin-function-icon">
            <el-icon :size="28"><User /></el-icon>
          </div>
          <span class="admin-function-label">用户管理</span>
          <span class="admin-function-desc">管理用户信息</span>
        </div>
        <div class="admin-function-item" @click="goToAdminCoupons">
          <div class="admin-function-icon">
            <el-icon :size="28"><Ticket /></el-icon>
          </div>
          <span class="admin-function-label">优惠券管理</span>
          <span class="admin-function-desc">管理优惠券</span>
        </div>
        <div class="admin-function-item" @click="goToAdminPointsExchange">
          <div class="admin-function-icon">
            <el-icon :size="28"><Present /></el-icon>
          </div>
          <span class="admin-function-label">积分兑换管理</span>
          <span class="admin-function-desc">管理兑换订单</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import Cookies from 'js-cookie'
import { getOrderPage, getCartList, getUserInfo, signIn, getSignInStatus, getContinuousDays as getContinuousDaysApi, getFavorites, getMyCoupons } from '@/api/manager'
import { useFavoriteEvents } from '@/utils/favoriteEvents'
import {
  UserFilled,
  Medal,
  SwitchButton,
  Wallet,
  Ticket,
  Star,
  List,
  ArrowRight,
  ArrowLeft,
  Box,
  Van,
  ChatDotSquare,
  RefreshLeft,
  Grid,
  Ship,
  Shop,
  Clock,
  Setting,
  User,
  Present,
  Calendar,
  Promotion
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

// 监听路由变化，当返回个人中心页面时重新加载收藏数量和优惠券数量
watch(() => route.path, (newPath) => {
  if (newPath === '/profile') {
    loadFavoriteCount()
    loadCouponCount()
  }
})

// 用户信息
const userInfo = ref({
  userId: null,
  nickname: '',
  avatar: '',
  vipStatus: false,
  vipLevel: '',
  coupons: 0,
  points: 0
})

// 是否是管理员
const isAdmin = ref(false)

// Load user information
const loadUserInfo = async () => {
  const adminInfo = Cookies.get('admin_info')
  const userAvatar = localStorage.getItem('user_avatar')
  if (adminInfo) {
    try {
      const userInfoData = typeof adminInfo === 'string' ? JSON.parse(adminInfo) : adminInfo
      userInfo.value.userId = userInfoData.userId
      userInfo.value.nickname = userInfoData.nickname || userInfoData.username
      userInfo.value.avatar = userAvatar || ''
      // Check if user role is ADMIN (role = 1 means ADMIN)
      isAdmin.value = userInfoData.role === 1

      // 从 API 获取最新的用户信息
      try {
        const response = await getUserInfo()
        if (response.data && response.data.success) {
          const userData = response.data.data
          // 设置会员等级
          userInfo.value.vipLevel = getMemberLevelName(userData.level || 1)
          userInfo.value.points = userData.points || 0
        }
      } catch (apiError) {
        console.error('从 API 获取用户信息失败:', apiError)
        // API 调用失败，使用默认值
        userInfo.value.vipLevel = getMemberLevelName(1)
        userInfo.value.points = 0
      }
    } catch (err) {
      console.error('Parse user info failed:', err)
      isAdmin.value = false
    }
  } else {
    isAdmin.value = false
  }
}

// 订单数量统计
const orderCount = ref({
  unpaid: 0,
  unshipped: 0,
  shipped: 0,
  received: 0,
  refund: 0
})

// 收藏和关注数量
const favoriteCount = ref(0)
const followedShopsCount = ref(0)

// 签到相关
const hasSignedToday = ref(false)
const continuousDays = ref(0)
const signing = ref(false)

// 加载签到状态
const loadSignInStatus = async () => {
  const adminInfo = Cookies.get('admin_info')
  if (!adminInfo) return

  try {
    const [statusRes, daysRes] = await Promise.all([
      getSignInStatus(),
      getContinuousDaysApi()
    ])

    if (statusRes.data?.success) {
      hasSignedToday.value = statusRes.data.data || false
    }

    if (daysRes.data?.success) {
      continuousDays.value = daysRes.data.data || 0
    }
  } catch (err) {
    console.error('获取签到状态失败:', err)
  }
}

// 签到处理
const handleSignIn = async () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  signing.value = true
  try {
    const response = await signIn()
    if (response.data && response.data.success) {
      const data = response.data.data
      ElMessage.success({
        message: `签到成功！获得 ${data.pointsEarned || 10} 积分`,
        duration: 2000
      })
      hasSignedToday.value = true
      continuousDays.value = data.continuousDays || continuousDays.value + 1
      // 更新用户积分
      userInfo.value.points = (userInfo.value.points || 0) + (data.pointsEarned || 10)
    } else {
      ElMessage.error(response.data?.message || '签到失败')
    }
  } catch (err) {
    console.error('签到失败:', err)
    if (err.response?.status === 401) {
      ElMessage.warning('登录已过期，请重新登录')
      router.push('/login')
    } else {
      ElMessage.error('签到失败: ' + (err.response?.data?.message || err.message))
    }
  } finally {
    signing.value = false
  }
}

// 加载订单数据并统计各状态数量
const loadOrderCount = async () => {
  const adminInfo = Cookies.get('admin_info')
  if (!adminInfo) return

  try {
    const response = await getOrderPage({ page: 1, pageSize: 100 })
    if (response.data && response.data.success) {
      const orders = response.data.data.records || []
      // 统计各状态订单数量
      // 后端状态: 0=待付款, 1=待发货, 2=待收货, 3=已完成, 4=已取消
      orderCount.value = {
        unpaid: orders.filter(o => o.status === 0).length,
        unshipped: orders.filter(o => o.status === 1).length,
        shipped: orders.filter(o => o.status === 2).length,
        received: orders.filter(o => o.status === 3).length, // 已完成可评价
        refund: 0 // 退款状态需要后端支持
      }
    }
  } catch (err) {
    console.error('加载订单数据失败:', err)
  }
}

// 加载收藏数量
const loadFavoriteCount = async () => {
  const adminInfo = Cookies.get('admin_info')
  if (!adminInfo) return

  try {
    const response = await getFavorites(1, 1) // 只需要获取总数
    if (response.data && response.data.success) {
      const newCount = response.data.data.total || 0
      favoriteCount.value = newCount
    }
  } catch (err) {
    console.error('加载收藏数量失败:', err)
  }
}

// 加载优惠券数量
const loadCouponCount = async () => {
  const adminInfo = Cookies.get('admin_info')
  if (!adminInfo) return

  try {
    // 只获取未使用的优惠券数量（status=0）
    const response = await getMyCoupons(0, 1, 1)
    if (response.data && response.data.success) {
      userInfo.value.coupons = response.data.data.total || 0
    }
  } catch (err) {
    console.error('加载优惠券数量失败:', err)
    userInfo.value.coupons = 0
  }
}

// 防抖版本的加载收藏数量
let favoriteCountDebounceTimer = null
const debouncedLoadFavoriteCount = () => {
  if (favoriteCountDebounceTimer) {
    clearTimeout(favoriteCountDebounceTimer)
  }
  favoriteCountDebounceTimer = setTimeout(() => {
    loadFavoriteCount()
  }, 300) // 300ms 防抖延迟
}

// 组件加载时读取用户信息
onMounted(() => {
  loadUserInfo()
  loadOrderCount()
  loadFavoriteCount()
  loadCouponCount()
  loadSignInStatus()

  // 设置事件监听 - 监听收藏变化
  const { cleanup } = useFavoriteEvents(
    // 当添加收藏时，使用防抖更新数量
    () => {
      debouncedLoadFavoriteCount()
    },
    // 当移除收藏时，使用防抖更新数量
    () => {
      debouncedLoadFavoriteCount()
    }
  )

  // 保存清理函数以便在卸载时使用
  window._favoriteEventsCleanup = cleanup
})

// 组件卸载时清理事件监听
onUnmounted(() => {
  if (window._favoriteEventsCleanup) {
    window._favoriteEventsCleanup()
    delete window._favoriteEventsCleanup
  }
  if (favoriteCountDebounceTimer) {
    clearTimeout(favoriteCountDebounceTimer)
  }
})

// 跳转到用户详情
const goToUserDetail = () => {
  if (!userInfo.value.userId) {
    router.push('/login')
    return
  }
  router.push('/profile/edit')
}

// 返回首页
const goBackHome = () => {
  router.push('/')
}

// 退出登录/切换用户
const handleLogout = () => {
  ElMessageBox.confirm(
    userInfo.value.userId ? '确定要退出登录吗?' : '确定要切换用户吗?',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    // 清除 Cookie 和 localStorage
    Cookies.remove('admin_token', { path: '/' })
    Cookies.remove('admin_info', { path: '/' })
    localStorage.removeItem('user_avatar')
    ElMessage.success('操作成功')
    router.push('/login')
  }).catch(() => {
    // 取消操作
  })
}

// 跳转到会员中心
const goToMemberCenter = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/vip-center')
}

// 获取会员等级名称
const getMemberLevelName = (level) => {
  const levelMap = {
    1: '普通会员',
    2: '铜牌会员',
    3: '银牌会员',
    4: '金牌会员',
    5: '钻石会员'
  }
  return levelMap[level] || '普通会员'
}

// 跳转到优惠券页面
const goToCoupons = () => {
  router.push('/coupon-center')
}

// 跳转到积分页面
const goToPoints = () => {
  router.push('/points-records')
}

// 跳转到积分兑换页面
const goToPointsExchange = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/points-exchange')
}

// 跳转到订单列表
const goToAllOrders = () => {
  router.push('/orders')
}

// 跳转到特定状态的订单
const goToOrders = (status) => {
  ElMessage.info(`查看${getStatusLabel(status)}订单`)
  router.push(`/orders?status=${status}`)
}

// 获取状态标签
const getStatusLabel = (status) => {
  const labels = {
    unpaid: '待付款',
    unshipped: '待发货',
    shipped: '待收货',
    received: '待评价',
    refund: '退款/售后'
  }
  return labels[status] || ''
}

// 跳转到快递页面
const goToExpress = () => {
  ElMessage.info('跳转到快递寄送/查询页面')
  // router.push('/express')
}

// 跳转到收藏页面
const goToFavorites = () => {
  router.push('/favorites')
}

// 跳转到关注店铺页面
const goToFollowedShops = () => {
  ElMessage.info('跳转到关注店铺页面')
  // router.push('/followed-shops')
}

// 跳转到足迹页面
const goToFootprints = () => {
  ElMessage.info('跳转到浏览足迹页面')
  // router.push('/footprints')
}

// 跳转到后台管理 - 订单管理
const goToAdminOrders = () => {
  router.push('/admin/orders')
}

// 跳转到后台管理 - 商品管理
const goToAdminProducts = () => {
  router.push('/admin/products')
}

// 跳转到后台管理 - 用户管理
const goToAdminUsers = () => {
  router.push('/admin/users')
}

// 跳转到后台管理 - 优惠券管理
const goToAdminCoupons = () => {
  router.push('/admin/coupons')
}

// 跳转到后台管理 - 积分兑换管理
const goToAdminPointsExchange = () => {
  router.push('/admin/points-exchange')
}
</script>

<style scoped>
.profile-container {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}

/* 顶部回退按钮 - 共享样式 */
.back-header {
  margin-bottom: 20px;
}

.back-btn {
  border-radius: 50px !important;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

/* 用户信息卡片 */
.user-info-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.user-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-avatar-section {
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  flex: 1;
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  cursor: pointer;
  transition: transform 0.3s ease;
}

.user-avatar:hover {
  transform: scale(1.05);
}

.user-basic-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-name-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-name {
  font-size: 22px;
  font-weight: bold;
  color: #303133;
}

.vip-tag {
  display: flex;
  align-items: center;
  gap: 4px;
}

.user-id {
  font-size: 14px;
  color: #909399;
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 用户资产 */
.user-assets {
  display: flex;
  justify-content: space-around;
  gap: 20px;
  margin-top: 10px;
}

.asset-item {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
  flex: 1;
  justify-content: center;
}

.asset-item:hover {
  background-color: #f5f7fa;
  transform: translateY(-2px);
}

.asset-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  position: relative;
  overflow: hidden;
}

.asset-icon.member-center {
  background: linear-gradient(135deg, #ff9500 0%, #ff6a00 100%);
}

.asset-icon.coupon {
  background: linear-gradient(135deg, #e6a23c 0%, #d48806 100%);
}

.asset-icon.points {
  background: linear-gradient(135deg, #67c23a 0%, #52c41a 100%);
}

.asset-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.asset-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.asset-label {
  font-size: 13px;
  color: #909399;
}

/* 订单卡片 */
.order-card,
.function-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.order-status-list {
  display: flex;
  justify-content: space-around;
  gap: 20px;
  padding: 10px 0;
}

.order-status-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 10px;
  border-radius: 8px;
  transition: all 0.3s ease;
  flex: 1;
}

.order-status-item:hover {
  background-color: #f5f7fa;
}

.status-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.status-icon.unpaid {
  background: linear-gradient(135deg, #f56c6c 0%, #e03131 100%);
}

.status-icon.unshipped {
  background: linear-gradient(135deg, #e6a23c 0%, #d48806 100%);
}

.status-icon.shipped {
  background: linear-gradient(135deg, #409eff 0%, #1890ff 100%);
}

.status-icon.received {
  background: linear-gradient(135deg, #67c23a 0%, #52c41a 100%);
}

.status-icon.refund {
  background: linear-gradient(135deg, #909399 0%, #606266 100%);
}

.status-label {
  font-size: 14px;
  color: #606266;
}

/* 签到卡片 */
.signin-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.signin-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.signin-info {
  flex: 1;
}

.continuous-days {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  color: #303133;
  margin-bottom: 8px;
}

.continuous-days .fire-icon {
  color: #ff6a00;
  font-size: 20px;
}

.continuous-days strong {
  color: #ff6a00;
  font-size: 20px;
}

.signin-tips {
  font-size: 12px;
  color: #909399;
}

.signin-btn {
  min-width: 120px;
}

/* 功能模块 */
.function-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  padding: 10px 0;
}

.function-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.function-item:hover {
  background-color: #f5f7fa;
  transform: translateY(-2px);
}

.function-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.function-icon.express {
  background: linear-gradient(135deg, #409eff 0%, #1890ff 100%);
}

.function-icon.favorites {
  background: linear-gradient(135deg, #f56c6c 0%, #e03131 100%);
}

.function-icon.followed-shops {
  background: linear-gradient(135deg, #e6a23c 0%, #d48806 100%);
}

.function-icon.footprints {
  background: linear-gradient(135deg, #909399 0%, #606266 100%);
}

.function-icon.points-exchange {
  background: linear-gradient(135deg, #67c23a 0%, #52c41a 100%);
}

.function-label {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.function-desc {
  font-size: 12px;
  color: #909399;
}

/* 管理员模块 */
.admin-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border-left: 4px solid #409eff;
}

.admin-function-list {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 20px;
  padding: 10px 0;
}

.admin-function-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.admin-function-item:hover {
  background-color: #e6f7ff;
  transform: translateY(-2px);
}

.admin-function-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  background: linear-gradient(135deg, #409eff 0%, #1890ff 100%);
}

.admin-function-label {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.admin-function-desc {
  font-size: 12px;
  color: #909399;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .profile-container {
    padding: 10px;
  }

  .user-avatar {
    width: 60px;
    height: 60px;
  }

  .user-name {
    font-size: 18px;
  }

  .user-assets {
    flex-direction: column;
    gap: 10px;
  }

  .order-status-list {
    flex-wrap: wrap;
  }

  .order-status-item {
    min-width: 60px;
  }

  .function-list {
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }

  .admin-function-list {
    grid-template-columns: repeat(3, 1fr);
    gap: 15px;
  }

  .status-icon,
  .function-icon {
    width: 48px;
    height: 48px;
  }

  .status-icon .el-icon,
  .function-icon .el-icon {
    font-size: 24px !important;
  }
}

@media (max-width: 480px) {
  .user-header {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }

  .logout-btn {
    width: 100%;
  }
}
</style>
