<template>
  <div class="category-page">
    <!-- 分类面包屑导航 -->
    <div class="breadcrumb-container">
      <CategoryBreadcrumb :category-id="categoryId" />
    </div>

    <!-- 分类标题 -->
    <div class="category-header">
      <h1 class="category-title">{{ categoryInfo.name || '加载中...' }}</h1>
      <p v-if="categoryInfo.description" class="category-description">
        {{ categoryInfo.description }}
      </p>
    </div>

    <!-- 商品列表 -->
    <div v-loading="loading" class="products-container">
      <div v-if="products && products.length > 0" class="products-grid">
        <div
          v-for="product in products"
          :key="product.id"
          class="product-card"
          @click="goToProductDetail(product.id)"
        >
          <img :src="product.image || '/placeholder.jpg'" :alt="product.name" class="product-image" />
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-subtitle" v-if="product.subtitle">{{ product.subtitle }}</p>
            <div class="product-price-row">
              <span class="product-price">¥{{ product.price }}</span>
              <span v-if="product.originalPrice" class="product-original-price">
                ¥{{ product.originalPrice }}
              </span>
            </div>
            <div class="product-stats">
              <span>已售 {{ product.sales || 0 }} 件</span>
            </div>
          </div>
        </div>
      </div>

      <el-empty
        v-else-if="!loading"
        description="该分类下暂无商品"
        :image-size="200"
      />
    </div>

    <!-- 分页 -->
    <div v-if="total > 0" class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 30, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCategoryProducts, getCategoryDetail } from '../api/manager'
import CategoryBreadcrumb from '../components/CategoryBreadcrumb.vue'

const route = useRoute()
const router = useRouter()

// 数据状态
const categoryId = ref(parseInt(route.params.id))
const categoryInfo = ref({})
const products = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

// 加载分类信息
const loadCategoryInfo = async () => {
  try {
    const response = await getCategoryDetail(categoryId.value)
    if (response.data && response.data.success) {
      categoryInfo.value = response.data.data || {}
    }
  } catch (error) {
    console.error('加载分类信息失败:', error)
  }
}

// 加载商品列表
const loadProducts = async () => {
  loading.value = true
  try {
    const response = await getCategoryProducts(categoryId.value, {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    })
    if (response.data && response.data.success) {
      const data = response.data.data
      products.value = data.list || data.records || []
      total.value = data.total || 0
    }
  } catch (error) {
    console.error('加载商品失败:', error)
  } finally {
    loading.value = false
  }
}

// 跳转到商品详情
const goToProductDetail = (productId) => {
  router.push({ name: 'ProductDetail', params: { id: productId } })
}

// 处理页码变化
const handlePageChange = (page) => {
  currentPage.value = page
  loadProducts()
  // 滚动到顶部
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 处理每页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadProducts()
}

// 监听路由参数变化
watch(() => route.params.id, (newId) => {
  if (newId) {
    categoryId.value = parseInt(newId)
    currentPage.value = 1
    loadCategoryInfo()
    loadProducts()
  }
})

// 初始化
onMounted(() => {
  loadCategoryInfo()
  loadProducts()
})
</script>

<style scoped>
.category-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.breadcrumb-container {
  margin-bottom: 20px;
}

.category-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.category-title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
}

.category-description {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.products-container {
  min-height: 400px;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.product-card {
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

.product-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.product-image {
  width: 100%;
  height: 220px;
  object-fit: cover;
}

.product-info {
  padding: 15px;
}

.product-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-subtitle {
  font-size: 13px;
  color: #999;
  margin: 0 0 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.product-price {
  font-size: 20px;
  font-weight: 600;
  color: #f56c6c;
}

.product-original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.product-stats {
  font-size: 12px;
  color: #999;
}

.pagination-container {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}
</style>
