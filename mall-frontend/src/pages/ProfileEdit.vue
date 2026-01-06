<template>
  <div class="profile-edit-container">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="header-content">
        <div class="logo" @click="goToHome">
          <el-icon :size="28"><ShoppingBag /></el-icon>
          <span>电子商城</span>
        </div>
      </div>
    </div>

    <!-- 返回按钮 -->
    <div class="page-nav">
      <el-button link @click="goBack" class="back-link">
        <el-icon><ArrowLeft /></el-icon>
        返回个人中心
      </el-button>
    </div>

    <div class="profile-content">
      <el-tabs v-model="activeTab" class="profile-tabs">
        <!-- 基本信息 -->
        <el-tab-pane label="个人信息" name="info">
          <div class="info-section">
            <h3>基本信息</h3>
            <el-form :model="userForm" :rules="rules" ref="userFormRef" label-width="100px" class="user-form">
              <el-form-item label="头像">
                <div class="avatar-upload">
                  <el-avatar :size="100" :src="userForm.avatar || defaultAvatar">
                    <el-icon><User /></el-icon>
                  </el-avatar>
                  <el-upload
                    class="avatar-uploader"
                    :action="uploadUrl"
                    :headers="uploadHeaders"
                    :data="uploadData"
                    :show-file-list="false"
                    :on-success="handleAvatarSuccess"
                    :before-upload="beforeAvatarUpload"
                  >
                    <el-button type="primary" link>更换头像</el-button>
                  </el-upload>
                </div>
              </el-form-item>
              <el-form-item label="用户名">
                <el-input v-model="userInfo.username" disabled />
              </el-form-item>
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model="userForm.nickname" placeholder="请输入昵称" maxlength="20" />
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="userForm.phone" placeholder="请输入手机号" maxlength="11" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="userForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="性别">
                <el-radio-group v-model="userForm.gender">
                  <el-radio :label="0">未知</el-radio>
                  <el-radio :label="1">男</el-radio>
                  <el-radio :label="2">女</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveUserInfo" :loading="saving">保存</el-button>
                <el-button @click="resetUserInfo">重置</el-button>
              </el-form-item>
            </el-form>

            <el-divider />

            <div class="member-info">
              <h3>会员信息</h3>
              <div class="member-stats">
                <div class="stat-item">
                  <div class="stat-value">{{ userInfo.points || 0 }}</div>
                  <div class="stat-label">当前积分</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">{{ userInfo.experience || 0 }}</div>
                  <div class="stat-label">经验值</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">Lv.{{ userInfo.level || 1 }}</div>
                  <div class="stat-label">会员等级</div>
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 收货地址 -->
        <el-tab-pane label="收货地址" name="address">
          <AddressManager />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingBag, User, ArrowLeft } from '@element-plus/icons-vue'
import { getUserInfo, updateUserInfo } from '../api/manager'
import AddressManager from '../components/AddressManager.vue'
import Cookies from 'js-cookie'

const router = useRouter()
const activeTab = ref('info')
const saving = ref(false)
const userFormRef = ref(null)

const userInfo = ref({
  username: '',
  nickname: '',
  avatar: '',
  phone: '',
  email: '',
  gender: 0,
  points: 0,
  experience: 0,
  level: 1
})

const userForm = reactive({
  nickname: '',
  avatar: '',
  phone: '',
  email: '',
  gender: 0
})

const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

const rules = {
  nickname: [
    { max: 20, message: '昵称长度不能超过20个字符', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

const uploadUrl = computed(() => '/api/upload/image')
const uploadHeaders = computed(() => {
  const token = Cookies.get('admin_token')
  return {
    'Authorization': token ? `Bearer ${token}` : ''
  }
})
const uploadData = computed(() => ({
  type: 'avatars'
}))

const loadUserInfo = async () => {
  try {
    const response = await getUserInfo()
    if (response.data && response.data.success) {
      const userData = response.data.data
      userInfo.value = userData
      Object.assign(userForm, {
        nickname: userData.nickname || '',
        avatar: userData.avatar || '',
        phone: userData.phone || '',
        email: userData.email || '',
        gender: userData.gender || 0
      })
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
    ElMessage.error('加载用户信息失败')
  }
}

const saveUserInfo = async () => {
  await userFormRef.value.validate()

  saving.value = true
  try {
    await updateUserInfo(userForm)
    ElMessage.success('保存成功')

    // 更新 localStorage 中的头像
    if (userForm.avatar) {
      localStorage.setItem('user_avatar', userForm.avatar)
    }

    await loadUserInfo()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '保存失败')
  } finally {
    saving.value = false
  }
}

const resetUserInfo = () => {
  Object.assign(userForm, {
    nickname: userInfo.value.nickname || '',
    avatar: userInfo.value.avatar || '',
    phone: userInfo.value.phone || '',
    email: userInfo.value.email || '',
    gender: userInfo.value.gender || 0
  })
  userFormRef.value?.clearValidate()
}

const handleAvatarSuccess = (response) => {
  if (response.success) {
    userForm.avatar = response.data.url
    ElMessage.success('头像上传成功，请点击保存按钮保存更改')
  } else {
    ElMessage.error(response.message || '头像上传失败')
  }
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB!')
    return false
  }
  return true
}

const goToHome = () => {
  router.push('/')
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-edit-container {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}

.header {
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
}

.page-nav {
  max-width: 1000px;
  margin: 0 auto;
  padding: 12px 0;
}

.back-link {
  font-size: 14px;
  color: #909399;
  padding: 0;
  height: auto;
}

.back-link:hover {
  color: var(--el-color-primary);
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  cursor: pointer;
  color: var(--el-color-primary);
}

.profile-content {
  max-width: 1000px;
  margin: 0 auto;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.profile-tabs {
  padding: 20px;
}

.info-section {
  max-width: 600px;
}

.info-section h3 {
  margin-bottom: 20px;
  font-size: 18px;
  font-weight: 500;
}

.user-form {
  margin-bottom: 30px;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-uploader {
  display: inline-block;
}

.member-info {
  margin-top: 30px;
}

.member-info h3 {
  margin-bottom: 20px;
  font-size: 18px;
  font-weight: 500;
}

.member-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  color: white;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}
</style>
