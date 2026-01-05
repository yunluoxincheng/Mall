<template>
  <div class="vip-center-page">
    <!-- 顶部会员信息区域 -->
    <div class="vip-header">
      <div class="vip-background">
        <!-- 返回按钮 -->
        <div class="back-header">
          <el-button type="primary" plain @click="goBack" class="back-btn">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
        </div>

        <div class="vip-info-container">
          <div class="vip-avatar-section">
            <el-avatar :size="100" :src="userInfo.avatar || undefined" class="vip-main-avatar">
              <el-icon :size="40"><UserFilled /></el-icon>
            </el-avatar>
            <div class="vip-status">
              <el-tag type="warning" size="large" v-if="userInfo.vipStatus" class="vip-level-tag">
                {{ userInfo.vipLevel || 'VIP1' }}
              </el-tag>
              <div class="vip-name">{{ userInfo.nickname || '请登录' }}</div>
            </div>
          </div>
          
          <div class="vip-level-progress" v-if="userInfo.userId">
            <div class="level-info">
              <span>LV.{{ userInfo.vipLevel ? userInfo.vipLevel.replace('VIP', '') : '1' }}</span>
              <span>{{ userInfo.experience || 0 }} 经验值</span>
            </div>
            <el-progress 
              :percentage="calculateLevelProgress()" 
              :stroke-width="12" 
              :show-text="false"
              class="vip-progress-bar" />
            <div class="progress-text">
              <span>{{ getUpgradeText() }}</span>
              <span>距离下一级 {{ calculateNextLevelPercentage() }}%</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 会员中心主要内容 -->
    <div class="vip-content">
      <div class="vip-sections">
        <!-- 会员统计 -->
        <el-card class="vip-statistics-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon style="color: #FF6A00;"><Medal /></el-icon>
              <span class="card-title">会员统计</span>
            </div>
          </template>
          <div class="statistics-grid">
            <div class="statistic-item" @click="goToOrders">
              <div class="statistic-icon orders-icon">
                <el-icon><List /></el-icon>
              </div>
              <div class="statistic-text">
                <div class="statistic-number">{{ userInfo.orderCount || 0 }}</div>
                <div class="statistic-label">订单数</div>
              </div>
            </div>
            <div class="statistic-item" @click="goToCoupons">
              <div class="statistic-icon coupons-icon">
                <el-icon><Discount /></el-icon>
              </div>
              <div class="statistic-text">
                <div class="statistic-number">{{ userInfo.couponCount || 0 }}</div>
                <div class="statistic-label">优惠券</div>
              </div>
            </div>
            <div class="statistic-item" @click="goToPoints">
              <div class="statistic-icon points-icon">
                <el-icon><Coin /></el-icon>
              </div>
              <div class="statistic-text">
                <div class="statistic-number">{{ userInfo.points || 0 }}</div>
                <div class="statistic-label">积分</div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 会员权益 -->
        <el-card class="vip-benefits-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon style="color: #FF6A00;"><Star /></el-icon>
              <span class="card-title">会员权益</span>
            </div>
          </template>
          <div class="benefits-grid">
            <div class="benefit-item" @click="goToVipPrivilege">
              <div class="benefit-icon vip-icon">
                <el-icon><Medal /></el-icon>
              </div>
              <div class="benefit-text">
                <div class="benefit-title">会员专享价</div>
                <div class="benefit-desc">享受专属折扣和优惠</div>
              </div>
            </div>
            <div class="benefit-item" @click="goToFreeShipping">
              <div class="benefit-icon shipping-icon">
                <el-icon><Van /></el-icon>
              </div>
              <div class="benefit-text">
                <div class="benefit-title">免运费</div>
                <div class="benefit-desc">订单满额免运费服务</div>
              </div>
            </div>
            <div class="benefit-item" @click="goToPriorityService">
              <div class="benefit-icon service-icon">
                <el-icon><Service /></el-icon>
              </div>
              <div class="benefit-text">
                <div class="benefit-title">优先客服</div>
                <div class="benefit-desc">享受优先客户服务</div>
              </div>
            </div>
            <div class="benefit-item" @click="goToBirthdayPrivilege">
              <div class="benefit-icon birthday-icon">
                <el-icon><Present /></el-icon>
              </div>
              <div class="benefit-text">
                <div class="benefit-title">生日特权</div>
                <div class="benefit-desc">生日专属优惠和礼品</div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 会员等级说明 -->
        <el-card class="vip-levels-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon style="color: #FF6A00;"><Trophy /></el-icon>
              <span class="card-title">会员等级</span>
            </div>
          </template>
          <div class="levels-grid">
            <div v-for="level in allMemberLevels" :key="level.level" class="level-item" :class="{ 'current-level': level.level === userInfo.level }">
              <div class="level-badge" :class="getBadgeClass(level.level)">VIP{{ level.level }}</div>
              <div class="level-desc">{{ level.levelName }}</div>
              <div class="level-privilege">{{ level.benefits }}</div>
              <div v-if="level.level === userInfo.level" class="level-current-tag">
                <el-icon><UserFilled /></el-icon>
                <span>当前等级</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 快捷操作 -->
      <div class="quick-actions">
        <el-button type="primary" size="large" @click="goToProfile" class="action-btn">
          <el-icon><User /></el-icon>
          个人资料
        </el-button>
        <el-button type="warning" size="large" @click="goToCouponCenter" class="action-btn">
          <el-icon><Discount /></el-icon>
          领优惠券
        </el-button>
        <el-button size="large" @click="goToPointsExchange" class="action-btn">
          <el-icon><Coin /></el-icon>
          积分兑换
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  UserFilled,
  Medal,
  List,
  Discount,
  Coin,
  Star,
  Van,
  Service,
  Present,
  Trophy,
  User,
  ArrowLeft
} from '@element-plus/icons-vue'
import axios from '@/axios'
import Cookies from 'js-cookie'
import { getUserInfo, getMemberLevel, getMyCoupons, getOrderPage, getAllMemberLevels } from '@/api/manager'

const router = useRouter()

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 用户信息
const userInfo = ref({
  userId: null,
  nickname: '',
  avatar: '',
  vipStatus: false,
  vipLevel: '',
  level: 1,
  points: 0,
  experience: 0,
  couponCount: 0,
  orderCount: 0
})

// 会员等级信息
const memberLevelInfo = ref(null)
// 所有会员等级列表
const allMemberLevels = ref([])

// Calculate level progress
const calculateLevelProgress = () => {
  console.log('calculateLevelProgress 被调用')
  console.log('memberLevelInfo.value:', memberLevelInfo.value)
  console.log('userInfo.value:', userInfo.value)
  
  if (!memberLevelInfo.value) {
    console.log('memberLevelInfo 为空，返回 0')
    return 0
  }
  
  const currentExperience = userInfo.value.experience || 0
  const minExperience = memberLevelInfo.value.minExperience || 0
  const maxExperience = memberLevelInfo.value.maxExperience
  
  console.log('经验条计算:', { currentExperience, minExperience, maxExperience })
  
  // If maxExperience is null (highest level), show 100%
  if (maxExperience === null || maxExperience === undefined) {
    console.log('最高等级，返回 100')
    return 100
  }
  
  // Experience within current level
  const experienceInCurrentLevel = Math.max(0, currentExperience - minExperience)
  // Total experience range for current level
  const levelRange = Math.max(1, maxExperience - minExperience)
  
  const progress = Math.min(100, Math.max(0, Math.floor((experienceInCurrentLevel / levelRange) * 100)))
  console.log('计算结果:', { experienceInCurrentLevel, levelRange, progress })
  return progress
}

// 计算升级所需经验值
const calculateUpgradeExperience = () => {
  if (!memberLevelInfo.value) return 0
  return memberLevelInfo.value.experienceToNextLevel || 0
}

// 获取升级提示文本
const getUpgradeText = () => {
  if (!memberLevelInfo.value) return '加载中...'

  const needed = memberLevelInfo.value.experienceToNextLevel || 0
  const maxExp = memberLevelInfo.value.maxExperience

  // 如果 maxExperience 为 null 或 0，说明是最高等级
  if (maxExp === null || maxExp === undefined || maxExp === 0) {
    return '已达到最高等级'
  }

  // 如果所需经验值为 0 或负数，说明刚好可以升级
  if (needed <= 0) {
    return '已达到升级条件'
  }

  return `升级还需 ${needed} 经验值`
}

// 计算升级所需积分
const calculateUpgradePoints = () => {
  if (!memberLevelInfo.value) return 0
  return memberLevelInfo.value.pointsToNextLevel || 0
}

// Calculate next level percentage
const calculateNextLevelPercentage = () => {
  if (!memberLevelInfo.value) return 0
  const currentExperience = userInfo.value.experience || 0
  const minExperience = memberLevelInfo.value.minExperience || 0
  const maxExperience = memberLevelInfo.value.maxExperience
  
  // If maxExperience is null (highest level), show 100%
  if (maxExperience === null || maxExperience === undefined) {
    return 100
  }
  
  const experienceInCurrentLevel = Math.max(0, currentExperience - minExperience)
  const levelRange = Math.max(1, maxExperience - minExperience)
  const percentage = Math.min(100, Math.max(0, Math.floor((experienceInCurrentLevel / levelRange) * 100)))
  
  return percentage
}

// 获取等级形象CSS类
const getBadgeClass = (level) => {
  const classes = []
  if (level === 2) classes.push('level-silver')
  else if (level === 3) classes.push('level-gold')
  else if (level === 4) classes.push('level-platinum')
  else if (level === 5) classes.push('level-diamond')
  return classes.join(' ')
}

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const adminInfo = Cookies.get('admin_info')
    if (adminInfo) {
      // 从后端API获取最新的用户信息
      try {
        const response = await getUserInfo()
        if (response.data && response.data.success) {
          const userData = response.data.data
          userInfo.value = {
            userId: userData.id,
            nickname: userData.nickname || userData.username || '用户',
            avatar: userData.avatar || localStorage.getItem('user_avatar') || '',
            vipStatus: true, // 已登录用户视为VIP状态
            vipLevel: `VIP${userData.level || 1}`,
            level: userData.level || 1,
            points: userData.points || 0,
            experience: userData.experience || 0,
            couponCount: 0,
            orderCount: 0
          }
          
          // 加载会员等级信息
          loadMemberLevelInfo(userData.id)
          // 加载优惠券数量
          loadCouponCount(userData.id)
          // 加载订单数量
          loadOrderCount(userData.id)
          // 加载所有会员等级
          loadAllMemberLevels()
        } else {
          // API调用失败，使用cookie中的信息
          const userInfoData = typeof adminInfo === 'string' ? JSON.parse(adminInfo) : adminInfo
          userInfo.value = {
            userId: userInfoData.userId,
            nickname: userInfoData.nickname || userInfoData.username || '用户',
            avatar: localStorage.getItem('user_avatar') || userInfoData.avatar || '',
            vipStatus: userInfoData.vipStatus || false,
            vipLevel: userInfoData.vipLevel || 'VIP1',
            level: userInfoData.level || 1,
            points: userInfoData.points || 0,
            experience: userInfoData.experience || 0,
            couponCount: userInfoData.couponCount || 0,
            orderCount: userInfoData.orderCount || 0
          }
        }
      } catch (apiError) {
        console.error('从API获取用户信息失败:', apiError)
        // API调用失败，使用cookie中的信息作为后备
        const userInfoData = typeof adminInfo === 'string' ? JSON.parse(adminInfo) : adminInfo
        userInfo.value = {
          userId: userInfoData.userId,
          nickname: userInfoData.nickname || userInfoData.username || '用户',
          avatar: localStorage.getItem('user_avatar') || userInfoData.avatar || '',
          vipStatus: userInfoData.vipStatus || false,
          vipLevel: userInfoData.vipLevel || 'VIP1',
          level: userInfoData.level || 1,
          points: userInfoData.points || 0,
          experience: userInfoData.experience || 0,
          couponCount: userInfoData.couponCount || 0,
          orderCount: userInfoData.orderCount || 0
        }
      }
    } else {
      // 未登录状态
      userInfo.value = {
        userId: null,
        nickname: '请登录',
        avatar: '',
        vipStatus: false,
        vipLevel: '',
        level: 1,
        points: 0,
        experience: 0,
        couponCount: 0,
        orderCount: 0
      }
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    ElMessage.error('加载用户信息失败')
    
    // 使用默认信息
    userInfo.value = {
      userId: null,
      nickname: '请登录',
      avatar: '',
      vipStatus: false,
      vipLevel: '',
      level: 1,
      points: 0,
      experience: 0,
      couponCount: 0,
      orderCount: 0
    }
  }
}

// 加载会员等级信息
const loadMemberLevelInfo = async (userId) => {
  try {
    const response = await getMemberLevel()
    console.log('会员等级 API 响应:', response.data)
    if (response.data && response.data.success) {
      memberLevelInfo.value = response.data.data
      console.log('会员等级信息已加载:', memberLevelInfo.value)
      userInfo.value.level = response.data.data.level
    } else {
      console.error('会员等级 API 返回失败:', response.data)
    }
  } catch (error) {
    console.error('加载会员等级信息失败:', error)
  }
}

// 加载优惠券数量
const loadCouponCount = async (userId) => {
  try {
    const response = await getMyCoupons('', 1, 1)
    if (response.data && response.data.success) {
      userInfo.value.couponCount = response.data.data.total || 0
    }
  } catch (error) {
    console.error('加载优惠券数量失败:', error)
  }
}

// 加载订单数量
const loadOrderCount = async (userId) => {
  try {
    const response = await getOrderPage({ pageNum: 1, pageSize: 1 })
    if (response.data && response.data.success) {
      userInfo.value.orderCount = response.data.data.total || 0
    }
  } catch (error) {
    console.error('加载订单数量失败:', error)
  }
}

// 加载所有会员等级
const loadAllMemberLevels = async () => {
  try {
    const response = await getAllMemberLevels()
    if (response.data && response.data.success) {
      allMemberLevels.value = response.data.data || []
    }
  } catch (error) {
    console.error('加载会员等级列表失败:', error)
  }
}

// 各种跳转函数
const goToProfile = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/profile')
}

const goToOrders = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/orders')
}

const goToCoupons = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  // 跳转到我的优惠券页面
  router.push('/my-coupons')
}

const goToPoints = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  // 跳转到积分记录页面
  router.push('/points-records')
}

const goToVipPrivilege = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  ElMessage.info('会员专享价展示中...')
}

const goToFreeShipping = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  ElMessage.info('免运费服务2024年全年有效')
}

const goToPriorityService = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  ElMessage.info('会员日上酪海居优先处理')
}

const goToBirthdayPrivilege = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  ElMessage.info('生日月墊享受特别优惠')
}

const goToCouponCenter = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/coupon-center')
}

const goToPointsExchange = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  // 跳转到积分兑换页
  router.push('/points-exchange')
}

// 组件挂载时加载用户信息
onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.vip-center-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf5 100%);
  padding-bottom: 20px;
}

/* 顶部返回按钮 - 共享样式 */
.back-header {
  padding: 15px 20px 0;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  transition: all 0.3s ease;
  color: white;
  background: rgba(255, 255, 255, 0.2) !important;
  border-color: rgba(255, 255, 255, 0.3) !important;
}

.back-btn:hover {
  transform: translateX(-3px);
  background: rgba(255, 255, 255, 0.3) !important;
}

.vip-header {
  position: relative;
}

.vip-background {
  height: 280px;
  background: linear-gradient(135deg, #ff9a5b 0%, #ff6a00 100%);
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.vip-background::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: radial-gradient(circle at center, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
  background-blend-mode: overlay;
}

.vip-info-container {
  position: relative;
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  padding: 0 20px 20px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  color: white;
}

.vip-avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.vip-main-avatar {
  border: 3px solid rgba(255, 255, 255, 0.3);
  background: white;
}

.vip-main-avatar :deep(.el-avatar__inner) {
  color: #ff6a00;
}

.vip-status {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.vip-name {
  font-size: 24px;
  font-weight: bold;
}

.vip-level-tag {
  background: rgba(255, 255, 255, 0.2) !important;
  border-color: rgba(255, 255, 255, 0.3) !important;
  color: white !important;
  backdrop-filter: blur(10px);
}

.vip-level-progress {
  width: 100%;
  max-width: 500px;
}

.level-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 16px;
  font-weight: 500;
}

.vip-progress-bar {
  margin-bottom: 8px;
}

.vip-progress-bar :deep(.el-progress-bar__outer) {
  background: rgba(255, 255, 255, 0.2);
}

.progress-text {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  opacity: 0.9;
}

.vip-content {
  max-width: 1200px;
  margin: -80px auto 0;
  padding: 0 20px;
}

.vip-sections {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.card-title {
  font-size: 16px;
  color: #303133;
}

.vip-statistics-card,
.vip-benefits-card,
.vip-levels-card {
  border-radius: 16px;
  overflow: hidden;
  border: none;
}

.statistics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 15px;
}

.statistic-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #f8f9fa;
}

.statistic-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  background: #e6f7ff;
}

.statistic-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.orders-icon {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
}

.coupons-icon {
  background: linear-gradient(135deg, #e6a23c 0%, #f3d19e 100%);
}

.points-icon {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
}

.statistic-text {
  flex: 1;
}

.statistic-number {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 2px;
}

.statistic-label {
  font-size: 14px;
  color: #909399;
}

.benefits-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 15px;
}

.benefit-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #f8f9fa;
}

.benefit-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  background: #fff7ed;
}

.benefit-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.vip-icon {
  background: linear-gradient(135deg, #ff9a5b 0%, #ff6a00 100%);
}

.shipping-icon {
  background: linear-gradient(135deg, #5d69be 0%, #9c88ff 100%);
}

.service-icon {
  background: linear-gradient(135deg, #00d2d3 0%, #54a0ff 100%);
}

.birthday-icon {
  background: linear-gradient(135deg, #ff9ff3 0%, #f368e0 100%);
}

.benefit-text {
  flex: 1;
}

.benefit-title {
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.benefit-desc {
  font-size: 14px;
  color: #909399;
}

.levels-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
}

.level-item {
  text-align: center;
  padding: 20px;
  border-radius: 12px;
  background: #f8f9fa;
  transition: all 0.3s ease;
}

.level-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  background: white;
}

.level-badge {
  display: inline-block;
  padding: 6px 16px;
  border-radius: 20px;
  font-weight: bold;
  margin-bottom: 10px;
  background: linear-gradient(135deg, #ff9a5b 0%, #ff6a00 100%);
  color: white;
}

.level-silver {
  background: linear-gradient(135deg, #c0c0c0 0%, #a0a0a0 100%) !important;
}

.level-gold {
  background: linear-gradient(135deg, #ffd700 0%, #daa520 100%) !important;
}

.level-platinum {
  background: linear-gradient(135deg, #e5e5e5 0%, #c0c0c0 100%) !important;
}

.level-diamond {
  background: linear-gradient(135deg, #00d2d3 0%, #54a0ff 100%) !important;
}

.level-item.current-level {
  border: 2px solid #ff6a00;
  background: linear-gradient(135deg, rgba(255, 106, 0, 0.1) 0%, rgba(255, 154, 91, 0.1) 100%);
}

.level-current-tag {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  margin-top: 8px;
  font-size: 12px;
  color: #ff6a00;
  font-weight: 600;
  padding: 4px 8px;
  background-color: rgba(255, 106, 0, 0.1);
  border-radius: 4px;
}

.level-desc {
  font-weight: 500;
  color: #303133;
  margin-bottom: 5px;
}

.level-privilege {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
  min-height: 2em;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-actions {
  display: flex;
  gap: 15px;
  margin-top: 20px;
  justify-content: center;
}

.action-btn {
  flex: 1;
  max-width: 200px;
  border-radius: 25px;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .vip-info-container {
    padding: 20px 15px 15px;
    text-align: center;
  }
  
  .vip-avatar-section {
    justify-content: center;
    flex-direction: column;
    gap: 10px;
    margin-bottom: 10px;
  }
  
  .vip-name {
    font-size: 20px;
  }
  
  .vip-level-progress {
    max-width: 100%;
  }
  
  .statistics-grid {
    grid-template-columns: 1fr;
  }
  
  .benefits-grid {
    grid-template-columns: 1fr;
  }
  
  .levels-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .quick-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .action-btn {
    max-width: 280px;
  }
}
</style>