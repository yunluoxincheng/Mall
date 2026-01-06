<template>
  <el-card class="vip-center-card" shadow="hover">
    <template #header>
      <div class="vip-center-header">
        <div class="vip-center-title-container">
          <el-icon :size="20" style="color: #FF6A00;"><Medal /></el-icon>
          <span class="vip-center-title">会员中心</span>
        </div>
        <el-tag type="warning" size="small" v-if="userInfo.vipStatus">{{ userInfo.vipLevel }}</el-tag>
      </div>
    </template>

    <div class="vip-center-content">
      <div class="vip-user-info" @click="goToProfile" style="cursor: pointer;">
        <el-avatar :size="64" :src="userInfo.avatar || undefined" class="vip-user-avatar">
          <el-icon :size="32"><UserFilled /></el-icon>
        </el-avatar>
        <div class="vip-user-details">
          <div class="vip-user-name">{{ userInfo.nickname || '请登录' }}</div>
          <div class="vip-login-btn" v-if="!userInfo.userId">
            <el-button size="small" type="primary" plain @click.stop="goToLogin">立即登录</el-button>
          </div>
            <div class="vip-user-level" v-else>
              <el-progress
                :percentage="calculateLevelProgress()"
                :stroke-width="6"
                :show-text="false"
                class="vip-progress" />
              <div class="vip-level-text">
                <span>LV.{{ userInfo.vipLevel ? userInfo.vipLevel.replace('VIP', '') : '1' }}</span>
                <span>{{ getUpgradeText() }}</span>
              </div>
              <el-button size="small" type="primary" @click.stop="goToVipCenter" style="width: 100%; margin-top: 8px;">进入会员中心</el-button>
            </div>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  UserFilled,
  Medal,
  Discount,
  Present,
  User
} from '@element-plus/icons-vue'
import axios from '@/axios'
import Cookies from 'js-cookie'
import { getUserInfo, getMemberLevel, getMyCoupons, getOrderPage, getPointsRecords } from '@/api/manager'

const router = useRouter()
const route = useRoute()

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

// Calculate level progress
const calculateLevelProgress = () => {
  if (!memberLevelInfo.value) return 0
  
  const currentExperience = userInfo.value.experience || 0
  const minExperience = memberLevelInfo.value.minExperience || 0
  const maxExperience = memberLevelInfo.value.maxExperience
  
  // If maxExperience is null (highest level), show 100%
  if (maxExperience === null || maxExperience === undefined) {
    return 100
  }
  
  // Experience within current level
  const experienceInCurrentLevel = Math.max(0, currentExperience - minExperience)
  // Total experience range for current level
  const levelRange = Math.max(1, maxExperience - minExperience)
  
  const progress = Math.min(100, Math.max(0, Math.floor((experienceInCurrentLevel / levelRange) * 100)))
  return progress
}

// 计算升级所需积分
const calculateUpgradePoints = () => {
  if (!memberLevelInfo.value) return 0
  return memberLevelInfo.value.pointsToNextLevel || 0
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

  return `还需${needed}经验值`
}

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const adminInfo = Cookies.get('admin_info')
    if (adminInfo) {
      const userInfoData = typeof adminInfo === 'string' ? JSON.parse(adminInfo) : adminInfo
        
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
        } else {
          // API调用失败，使用cookie中的信息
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
    if (response.data && response.data.success) {
      memberLevelInfo.value = response.data.data
      userInfo.value.level = response.data.data.level
    }
  } catch (error) {
    console.error('加载会员等级信息失败:', error)
  }
}

// 加载优惠券数量（只统计可用的优惠券，status=0）
const loadCouponCount = async (userId) => {
  try {
    const response = await getMyCoupons(0, 1, 1) // status=0 只获取未使用的可用优惠券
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

// 跳转到登录页
const goToLogin = () => {
  router.push('/login')
}

// 跳转到积分兑换页
const goToPointsExchange = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  // 积分兑换功能暂时跳转到会员中心页
  router.push('/vip-center')
  ElMessage.info('积分兑换功能正在开发中')
}

// 跳转到会员专享页
const goToVipPrivilege = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  // 会员专享功能暂时跳转到会员中心页
  router.push('/vip-center')
  ElMessage.info('会员专享功能正在开发中')
}

// 跳转到生日特权页
const goToBirthdayPrivilege = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  // 生日特权功能暂时跳转到会员中心页
  router.push('/vip-center')
  ElMessage.info('生日特权功能正在开发中')
}

// 跳转到个人资料页
const goToProfile = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/profile')
}

// 跳转到会员中心综合页面
const goToVipCenter = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  // 跳转到新的会员中心页面
  router.push('/vip-center')
  ElMessage.success('欢迎进入会员中心')
}

// 跳转到订单页面
const goToOrders = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/orders')
  ElMessage.info('正在跳转到订单页面')
}

// 跳转到优惠券页面
const goToCoupons = () => {
  if (!userInfo.value.userId) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  router.push('/coupon-center')
}

// 组件挂载时加载用户信息
onMounted(() => {
  loadUserInfo()
})

// 监听路由变化，当从订单页返回时重新加载订单数
watch(() => route.path, (newPath, oldPath) => {
  // 仅当回到首页时，刷新订单数
  if (newPath === '/' && userInfo.value.userId) {
    console.log('\u8fd4回首页，正在刷新订单数')
    loadOrderCount(userInfo.value.userId)
  }
}, { immediate: false })

// 导出刷新订单数的方法，供父组件调用
defineExpose({
  refreshOrderCount: () => {
    if (userInfo.value.userId) {
      console.log('refreshOrderCount \u88ab调用')
      loadOrderCount(userInfo.value.userId)
    }
  }
})
</script>

<style scoped>
.vip-center-card {
  height: 100%;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.vip-center-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 32px rgba(255, 106, 0, 0.15) !important;
}

.vip-center-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.vip-center-title-container {
  display: flex;
  align-items: center;
  gap: 8px;
}

.vip-center-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.vip-center-content {
  padding: 0;
}

.vip-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px 0;
  transition: all 0.3s ease;
}

.vip-user-info:hover {
  background-color: #f0f9ff;
  padding: 10px 10px;
  margin: 0 -10px;
  border-radius: 8px;
}

.vip-user-avatar {
  flex-shrink: 0;
  border: 2px solid #ffd700;
}

.vip-user-details {
  flex: 1;
  overflow: hidden;
}

.vip-user-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.vip-login-btn {
  margin-top: 5px;
}

.vip-user-level {
  margin-top: 8px;
}

.vip-progress {
  margin-bottom: 5px;
}

.vip-level-text {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: #909399;
  white-space: nowrap;
}
</style>