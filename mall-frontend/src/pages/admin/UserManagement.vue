<template>
  <div class="admin-user-management">
    <!-- 顶部导航 -->
    <div class="admin-header">
      <div class="admin-header-content">
        <div class="header-left">
          <el-button @click="goBack" class="back-btn" text>
            <el-icon :size="20"><ArrowLeft /></el-icon>
            <span>返回个人中心</span>
          </el-button>
        </div>
        <h1 class="page-title">用户管理</h1>
        <div class="header-right"></div>
      </div>
    </div>

    <!-- 筛选条件 -->
    <el-card class="search-card" shadow="hover">
      <div class="search-form">
        <el-input
          v-model="userSearch.username"
          placeholder="用户名"
          class="form-item"
          clearable
        />
        <el-input
          v-model="userSearch.nickname"
          placeholder="昵称"
          class="form-item"
          clearable
        />
        <el-input
          v-model="userSearch.phone"
          placeholder="电话"
          class="form-item"
          clearable
        />
        <el-button type="primary" @click="loadUsers(1)">查询</el-button>
        <el-button @click="resetUserSearch">重置</el-button>
      </div>
    </el-card>

    <!-- 用户列表 -->
    <el-card class="user-list-card" shadow="hover">
      <div class="card-header">
        <span class="card-title">用户列表</span>
        <span class="total-count">共 {{ userTotal }} 个用户</span>
      </div>

      <el-table
        :data="users"
        stripe
        style="width: 100%"
        v-loading="userLoading"
      >
        <el-table-column prop="id" label="用户ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="150" />
        <el-table-column label="会员等级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.level" type="warning">
              {{ getMemberLevelName(row.level) }}
            </el-tag>
            <span v-else>普通会员</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              text
              @click="viewUserDetail(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-if="userTotal > 0"
        v-model:current-page="userCurrentPage"
        v-model:page-size="userPageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="userTotal"
        layout="total, sizes, prev, pager, next, jumper"
        @update:current-page="(page) => loadUsers(page)"
        @update:page-size="() => loadUsers(1)"
        class="pagination"
      />
    </el-card>

    <!-- 用户详情对话框 -->
    <el-dialog
      v-model="userDetailVisible"
      title="用户详情"
      width="700px"
    >
      <div v-if="selectedUser" class="user-detail">
        <!-- 基本信息 -->
        <div class="detail-section">
          <h4 class="section-title">基本信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">用户ID：</span>
              <span class="value">{{ selectedUser.id }}</span>
            </div>
            <div class="info-item">
              <span class="label">用户名：</span>
              <span class="value">{{ selectedUser.username }}</span>
            </div>
            <div class="info-item">
              <span class="label">昵称：</span>
              <span class="value">{{ selectedUser.nickname }}</span>
            </div>
            <div class="info-item">
              <span class="label">注册时间：</span>
              <span class="value">{{ selectedUser.createTime }}</span>
            </div>
          </div>
        </div>

        <!-- 联系信息 -->
        <div class="detail-section">
          <h4 class="section-title">联系信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">电话：</span>
              <span class="value">{{ selectedUser.phone || '未填写' }}</span>
            </div>
            <div class="info-item">
              <span class="label">邮箱：</span>
              <span class="value">{{ selectedUser.email || '未填写' }}</span>
            </div>
          </div>
        </div>

        <!-- 账户信息 -->
        <div class="detail-section">
          <h4 class="section-title">账户信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">会员等级：</span>
              <span class="value">{{ getMemberLevelName(selectedUser.level) || '普通会员' }}</span>
            </div>
            <div class="info-item">
              <span class="label">积分：</span>
              <span class="value">{{ selectedUser.points || 0 }}</span>
            </div>
            <div class="info-item full-width">
              <span class="label">账户状态：</span>
              <el-tag :type="selectedUser.deleted === 0 ? 'success' : 'danger'">
                {{ selectedUser.deleted === 0 ? '正常' : '已禁用' }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="userDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import axios from '@/axios'

const router = useRouter()

// 用户数据
const users = ref([])
const userLoading = ref(false)
const userCurrentPage = ref(1)
const userPageSize = ref(10)
const userTotal = ref(0)

// 搜索条件
const userSearch = ref({
  username: '',
  nickname: '',
  phone: ''
})

// 用户详情
const selectedUser = ref(null)
const userDetailVisible = ref(false)

// 返回个人中心
const goBack = () => {
  router.push('/profile')
}

// 加载用户列表
const loadUsers = async (page = 1) => {
  userLoading.value = true
  try {
    const params = {
      pageNum: page,
      pageSize: userPageSize.value,
      username: userSearch.value.username || undefined,
      nickname: userSearch.value.nickname || undefined,
      phone: userSearch.value.phone || undefined
    }

    Object.keys(params).forEach(key => params[key] === undefined && delete params[key])

    const response = await axios.get('/admin/users', { params })
    if (response.data && response.data.success) {
      const data = response.data.data
      users.value = data.records || []
      userTotal.value = data.total || 0
      userCurrentPage.value = page
    }
  } catch (err) {
    console.error('加载用户失败:', err)
    ElMessage.error('加载用户失败')
  } finally {
    userLoading.value = false
  }
}

// 重置搜索
const resetUserSearch = () => {
  userSearch.value = {
    username: '',
    nickname: '',
    phone: ''
  }
  loadUsers(1)
}

// 查看用户详情
const viewUserDetail = async (user) => {
  try {
    const response = await axios.get(`/admin/users/${user.id}`)
    if (response.data && response.data.success) {
      selectedUser.value = response.data.data
      userDetailVisible.value = true
    }
  } catch (err) {
    console.error('获取用户详情失败:', err)
    ElMessage.error('获取用户详情失败')
  }
}

// 获取会员等级名称
const getMemberLevelName = (level) => {
  const levelMap = {
    1: '青铜会员',
    2: '白银会员',
    3: '黄金会员',
    4: '钻石会员'
  }
  return levelMap[level] || '普通会员'
}

// 页面初始化
onMounted(() => {
  loadUsers(1)
})
</script>

<style scoped>
.admin-user-management {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}

.admin-header {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.admin-header-content {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  width: 100%;
  padding: 0 20px;
  box-sizing: border-box;
}

.header-left {
  display: flex;
  align-items: center;
}

.page-title {
  margin: 0;
  font-size: 24px;
  color: #303133;
  text-align: center;
}

.header-right {
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 12px;
  color: #606266;
  transition: all 0.3s;
}

.back-btn:hover {
  color: #409eff;
  background-color: #ecf5ff;
}

.search-card {
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.search-form {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.form-item {
  flex: 1;
  min-width: 150px;
}

.user-list-card {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.total-count {
  font-size: 14px;
  color: #909399;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.user-detail {
  padding: 20px 0;
}

.detail-section {
  margin-bottom: 30px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
  padding-bottom: 8px;
  border-bottom: 2px solid #f0f0f0;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
}

.info-item {
  display: flex;
  gap: 8px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.label {
  font-weight: 600;
  color: #606266;
  min-width: 100px;
}

.value {
  color: #303133;
  flex: 1;
  word-break: break-all;
}

@media (max-width: 768px) {
  .search-form {
    flex-direction: column;
  }

  .form-item {
    width: 100%;
  }

  .admin-header-content {
    grid-template-columns: auto 1fr;
    grid-template-rows: auto auto;
    gap: 8px;
  }

  .header-left {
    grid-column: 1;
    grid-row: 1;
  }

  .page-title {
    grid-column: 1 / -1;
    grid-row: 2;
    font-size: 20px;
    text-align: left;
  }

  .header-right {
    grid-column: 2;
    grid-row: 1;
  }

  .back-btn {
    font-size: 14px;
  }

  :deep(.el-table) {
    font-size: 12px;
  }
}
</style>
