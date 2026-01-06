<template>
  <div class="admin-product-management">
    <!-- 顶部导航 -->
    <div class="admin-header">
      <div class="admin-header-content">
        <div class="header-left">
          <el-button @click="goBack" class="back-btn" text>
            <el-icon :size="20"><ArrowLeft /></el-icon>
            <span>返回个人中心</span>
          </el-button>
        </div>
        <h1 class="page-title">商品管理</h1>
        <div class="header-right">
          <el-button type="primary" @click="goToNew">
            <el-icon><Plus /></el-icon>
            新增商品
          </el-button>
        </div>
      </div>
    </div>

    <!-- 筛选条件 -->
    <el-card class="search-card" shadow="hover">
      <div class="search-form">
        <el-input
          v-model="searchForm.name"
          placeholder="商品名称"
          class="form-item"
          clearable
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="searchForm.categoryId"
          placeholder="商品分类"
          class="form-item"
          clearable
        >
          <el-option
            v-for="category in categoryOptions"
            :key="category.id"
            :label="category.name"
            :value="category.id"
          />
        </el-select>
        <el-select
          v-model="searchForm.status"
          placeholder="商品状态"
          class="form-item"
          clearable
        >
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <el-button @click="loadProducts" :icon="Refresh">刷新</el-button>
      </div>
    </el-card>

    <!-- 商品列表 -->
    <el-card class="product-list-card" shadow="hover">
      <div class="card-header">
        <span class="card-title">商品列表</span>
        <span class="total-count">共 {{ total }} 个商品</span>
      </div>

      <el-table
        :data="products"
        stripe
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column label="商品信息" min-width="250">
          <template #default="{ row }">
            <div class="product-info">
              <el-image
                v-if="row.image"
                :src="row.image"
                fit="cover"
                class="product-thumb"
                :preview-src-list="[row.image]"
              />
              <div class="product-text">
                <div class="product-name">{{ row.name }}</div>
                <div class="product-subtitle" v-if="row.subtitle">{{ row.subtitle }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="140">
          <template #default="{ row }">
            <div class="price-info">
              <span class="price">¥{{ row.price }}</span>
              <span v-if="row.originalPrice && row.originalPrice > row.price" class="original-price">
                ¥{{ row.originalPrice }}
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100">
          <template #default="{ row }">
            <span :class="getStockClass(row.stock)">{{ row.stock }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" width="100" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="brand" label="品牌" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="上架"
              inactive-text="下架"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              text
              @click="goToEdit(row.id)"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              size="small"
              text
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-if="total > 0"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @update:current-page="handlePageChange"
        @update:page-size="handlePageSizeChange"
        class="pagination"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus, Refresh } from '@element-plus/icons-vue'
import { getProductListAdmin, updateProductStatus, deleteProduct, getCategoryTree } from '@/api/manager'

const router = useRouter()

// 数据
const products = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const categoryOptions = ref([])

// 搜索表单
const searchForm = ref({
  name: '',
  categoryId: null,
  status: null
})

// 返回个人中心
const goBack = () => {
  router.push('/profile')
}

// 跳转到新增商品页
const goToNew = () => {
  router.push('/admin/products/new')
}

// 跳转到编辑商品页
const goToEdit = (id) => {
  router.push(`/admin/products/edit/${id}`)
}

// 加载分类列表
const loadCategories = async () => {
  try {
    const response = await getCategoryTree()
    if (response.data && response.data.success) {
      // 扁平化分类树，获取所有分类
      const flattenCategories = (categories) => {
        let result = []
        categories.forEach(cat => {
          result.push(cat)
          if (cat.children && cat.children.length > 0) {
            result = result.concat(flattenCategories(cat.children))
          }
        })
        return result
      }
      categoryOptions.value = flattenCategories(response.data.data || [])
    }
  } catch (err) {
    console.error('加载分类失败:', err)
  }
}

// 加载商品列表
const loadProducts = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      name: searchForm.value.name || undefined,
      categoryId: searchForm.value.categoryId || undefined,
      status: searchForm.value.status !== null ? searchForm.value.status : undefined
    }

    // 移除 undefined 参数
    Object.keys(params).forEach(key => params[key] === undefined && delete params[key])

    const response = await getProductListAdmin(params)
    if (response.data && response.data.success) {
      const data = response.data.data
      products.value = data.records || []
      total.value = data.total || 0
    }
  } catch (err) {
    console.error('加载商品失败:', err)
    ElMessage.error('加载商品失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadProducts()
}

// 重置搜索条件
const handleReset = () => {
  searchForm.value = {
    name: '',
    categoryId: null,
    status: null
  }
  currentPage.value = 1
  loadProducts()
}

// 分页变化
const handlePageChange = (page) => {
  currentPage.value = page
  loadProducts()
}

// 每页数量变化
const handlePageSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadProducts()
}

// 状态切换
const handleStatusChange = async (row) => {
  try {
    await updateProductStatus(row.id, row.status)
    ElMessage.success('商品状态已更新')
  } catch (err) {
    console.error('更新状态失败:', err)
    ElMessage.error('更新状态失败')
    // 恢复原状态
    row.status = row.status === 1 ? 0 : 1
  }
}

// 删除商品
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确认删除商品"${row.name}"吗？删除后不可恢复。`,
    '删除确认',
    {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteProduct(row.id)
      ElMessage.success('删除成功')
      loadProducts()
    } catch (err) {
      console.error('删除失败:', err)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

// 获取库存样式类
const getStockClass = (stock) => {
  if (stock <= 0) return 'stock-empty'
  if (stock < 10) return 'stock-low'
  return ''
}

// 页面加载
onMounted(() => {
  loadCategories()
  loadProducts()
})
</script>

<style scoped>
.admin-product-management {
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
  gap: 12px;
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

.product-list-card {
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

.product-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-thumb {
  width: 50px;
  height: 50px;
  border-radius: 4px;
  flex-shrink: 0;
}

.product-text {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-subtitle {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.price-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.price {
  font-size: 16px;
  font-weight: 600;
  color: #f56c6c;
}

.original-price {
  font-size: 12px;
  color: #909399;
  text-decoration: line-through;
}

.stock-empty {
  color: #f56c6c;
  font-weight: 600;
}

.stock-low {
  color: #e6a23c;
  font-weight: 600;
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
    width: 100%;
  }

  .header-right .el-button {
    flex: 1;
  }

  .back-btn {
    font-size: 14px;
  }

  :deep(.el-table) {
    font-size: 12px;
  }
}
</style>
