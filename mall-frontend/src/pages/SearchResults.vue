<template>
  <div class="search-results-container">
    <!-- 返回按钮和搜索栏 -->
    <div class="search-header">
      <el-button type="primary" plain @click="goBack" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索商品、品牌、款式..."
        class="search-input"
        :prefix-icon="Search"
        @keyup.enter="performSearch"
      />
    </div>

    <!-- 搜索结果统计 -->
    <div class="results-info" v-if="searchKeyword && searched">
      <div class="results-header">
        <h2>搜索结果</h2>
        <span class="results-count">共 <strong>{{ total }}</strong> 个商品</span>
      </div>
      <p class="results-keyword">关键词：<strong>{{ searchKeyword }}</strong></p>
    </div>

    <!-- 搜索结果网格 -->
    <div class="results-grid" v-if="searchResults.length > 0" v-loading="loading">
      <el-card
        v-for="product in searchResults"
        :key="product.id"
        class="product-card"
        shadow="hover"
        @click="goToProductDetail(product.id)"
      >
        <template #header>
          <div class="product-image">
            <el-image
              :src="product.image"
              fit="cover"
              :lazy="true"
            >
              <template #placeholder>
                <div class="image-placeholder">
                  <el-icon :size="50"><Picture /></el-icon>
                </div>
              </template>
              <template #error>
                <div class="image-error">
                  <el-icon :size="50"><PictureFilled /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
        </template>

        <div class="product-info">
          <h3 class="product-name" :title="product.name">{{ product.name }}</h3>
          <div class="product-price">
            <span class="current-price">¥{{ product.price }}</span>
            <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
          </div>
          <div class="product-meta">
            <span><el-icon><Star /></el-icon> {{ product.rating }}</span>
            <span>销量: {{ product.sales }}</span>
          </div>
        </div>

        <template #footer>
          <el-button
            type="primary"
            size="small"
            style="width: 100%"
            @click.stop="handleAddToCart(product)"
          >
            <el-icon><ShoppingCart /></el-icon>
            加入购物车
          </el-button>
        </template>
      </el-card>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[20, 40, 60, 80]"
        layout="total, sizes, prev, pager, next, jumper"
        @update:current-page="handlePageChange"
        @update:page-size="handleSizeChange"
        background
      />
    </div>

    <!-- 无搜索结果 -->
    <div class="no-results" v-else-if="searched">
      <el-empty description="未找到相关商品" />
    </div>

    <!-- 初始状态 -->
    <div class="initial-state" v-else>
      <el-empty description="请输入商品名称进行搜索" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from '@/axios'
import Cookies from 'js-cookie'
import { addToCart } from '@/api/manager'
import { 
  ArrowLeft,
  Search,
  Picture,
  PictureFilled,
  Star,
  ShoppingCart
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const searchKeyword = ref('')
const searchResults = ref([])
const searched = ref(false)
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(40)

// 初始化搜索关键词
onMounted(() => {
  const query = route.query.keyword
  if (query) {
    searchKeyword.value = query
    performSearch()
  }
})

// 执行搜索
const performSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  loading.value = true
  searched.value = true
  currentPage.value = 1

  try {
    const response = await axios.get('/product/page', {
      params: {
        pageNum: 1,
        pageSize: pageSize.value,
        keyword: searchKeyword.value.trim()
      }
    })

    if (response.data && response.data.success) {
      const data = response.data.data
      const productList = data.records || []
      total.value = data.total || 0

      searchResults.value = productList.map(item => ({
        id: item.id,
        name: item.name,
        subtitle: item.subtitle,
        price: item.price,
        originalPrice: item.originalPrice,
        image: item.image || 'https://via.placeholder.com/300x300?text=No+Image',
        rating: 4.5,
        sales: item.sales || 0,
        stock: item.stock
      }))

      if (productList.length === 0) {
        ElMessage.info('未找到相关商品')
      }
    }
  } catch (err) {
    console.error('搜索失败:', err)
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 跳转到商品详情
const goToProductDetail = (productId) => {
  router.push(`/product/${productId}`)
}

// 添加到购物车
const handleAddToCart = async (product) => {
  const adminInfo = Cookies.get('admin_info')
  if (!adminInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    await addToCart({
      productId: product.id,
      quantity: 1
    })
    ElMessage.success('已加入购物车！')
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

// 页码变化
const handlePageChange = async (page) => {
  currentPage.value = page
  await loadSearchResults()
}

// 每页数量变化
const handleSizeChange = async (size) => {
  pageSize.value = size
  currentPage.value = 1
  await loadSearchResults()
}

// 加载搜索结果（用于分页）
const loadSearchResults = async () => {
  loading.value = true
  try {
    const response = await axios.get('/product/page', {
      params: {
        pageNum: currentPage.value,
        pageSize: pageSize.value,
        keyword: searchKeyword.value.trim()
      }
    })

    if (response.data && response.data.success) {
      const data = response.data.data
      const productList = data.records || []
      total.value = data.total || 0

      searchResults.value = productList.map(item => ({
        id: item.id,
        name: item.name,
        subtitle: item.subtitle,
        price: item.price,
        originalPrice: item.originalPrice,
        image: item.image || 'https://via.placeholder.com/300x300?text=No+Image',
        rating: 4.5,
        sales: item.sales || 0,
        stock: item.stock
      }))
    }
  } catch (err) {
    console.error('加载搜索结果失败:', err)
    ElMessage.error('加载搜索结果失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.search-results-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 40px 20px;
  position: relative;
}

.search-results-container::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.3) 0%, rgba(255, 255, 255, 0.1) 100%);
  pointer-events: none;
  z-index: -1;
}

.search-header {
  display: flex;
  gap: 20px;
  margin-bottom: 40px;
  align-items: center;
  max-width: 1400px;
  margin-left: auto;
  margin-right: auto;
  padding: 0 20px;
}

.back-btn {
  border-radius: 50px !important;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.search-input {
  flex: 1;
  max-width: 600px;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 30px;
  padding: 14px 28px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.98) 0%, rgba(255, 255, 255, 0.95) 100%);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.7);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10px);
}

.search-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 12px 35px rgba(255, 106, 0, 0.15);
  transform: translateY(-3px);
  border-color: rgba(255, 106, 0, 0.3);
}

.search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 16px 45px rgba(255, 106, 0, 0.25);
  background: rgba(255, 255, 255, 1);
  border-color: rgba(255, 106, 0, 0.5);
}

.search-input :deep(.el-input__inner) {
  font-size: 15px;
  height: 40px;
  color: #303133;
}

.search-input :deep(.el-input__prefix) {
  font-size: 18px;
  color: #ff6a00;
}

.results-info {
  margin-bottom: 40px;
  padding: 30px 40px;
  max-width: 1400px;
  margin-left: auto;
  margin-right: auto;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.results-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin: 0;
  background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.results-count {
  font-size: 14px;
  color: #606266;
  background: linear-gradient(135deg, rgba(255, 106, 0, 0.1) 0%, rgba(255, 149, 0, 0.1) 100%);
  padding: 6px 14px;
  border-radius: 20px;
}

.results-count strong {
  color: #ff6a00;
  font-weight: 600;
  font-size: 16px;
}

.results-keyword {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.results-keyword strong {
  color: #303133;
  font-weight: 500;
}

.results-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

.product-card {
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 16px;
  border: none;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.95) !important;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
}

.product-card:hover {
  transform: translateY(-14px);
  box-shadow: 0 24px 48px rgba(0, 0, 0, 0.18);
  background: rgba(255, 255, 255, 1) !important;
}

.product-card :deep(.el-card__header) {
  padding: 0;
}

.product-card :deep(.el-card__body) {
  padding: 16px;
}

.product-image {
  width: 100%;
  height: 280px;
  overflow: hidden;
  background: linear-gradient(135deg, #e8f4f8 0%, #f0e5ff 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.product-image :deep(.el-image) {
  width: 100%;
  height: 100%;
  transition: transform 0.5s ease;
}

.product-card:hover .product-image :deep(.el-image) {
  transform: scale(1.1);
}

.image-placeholder,
.image-error {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #909399;
  background: linear-gradient(135deg, #f0f2f5 0%, #e4e7eb 100%);
}

.product-info {
  padding: 12px 0;
}

.product-name {
  font-size: 15px;
  color: #303133;
  margin-bottom: 12px;
  height: 44px;
  line-height: 22px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  font-weight: 500;
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 12px;
}

.current-price {
  font-size: 26px;
  color: #ff6a00;
  font-weight: 700;
}

.original-price {
  font-size: 14px;
  color: #909399;
  text-decoration: line-through;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #909399;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
}

.product-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.product-meta span:first-child {
  color: #ffb800;
}

.product-card :deep(.el-card__footer) {
  padding: 12px 16px;
  background: linear-gradient(135deg, rgba(255, 250, 240, 0.5) 0%, rgba(255, 245, 237, 0.5) 100%);
  border-top: 1px solid rgba(255, 106, 0, 0.1);
}

.product-card :deep(.el-card__footer .el-button) {
  background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%) !important;
  border: none !important;
  font-weight: 500;
  transition: all 0.3s;
  color: #fff !important;
}

.product-card :deep(.el-card__footer .el-button:hover) {
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(255, 106, 0, 0.4);
}

.no-results,
.initial-state {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 500px;
  max-width: 1400px;
  margin: 0 auto;
  flex-direction: column;
}

.no-results :deep(.el-empty__image),
.initial-state :deep(.el-empty__image) {
  width: 200px !important;
  height: 200px !important;
}

.no-results :deep(.el-empty__description),
.initial-state :deep(.el-empty__description) {
  font-size: 16px !important;
  color: #909399 !important;
  margin-top: 20px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 40px;
  padding: 30px 20px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  max-width: 1400px;
  margin-left: auto;
  margin-right: auto;
}

.pagination-wrapper :deep(.el-pagination) {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination-wrapper :deep(.el-pagination__total) {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.pagination-wrapper :deep(.el-pager li) {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.pagination-wrapper :deep(.el-pager li.is-active) {
  background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%);
  color: #fff;
}

.pagination-wrapper :deep(.el-pager li:hover) {
  background: rgba(255, 106, 0, 0.1);
}

.pagination-wrapper :deep(.btn-prev),
.pagination-wrapper :deep(.btn-next) {
  border-radius: 8px;
  transition: all 0.3s ease;
}

.pagination-wrapper :deep(.btn-prev:hover),
.pagination-wrapper :deep(.btn-next:hover) {
  background: rgba(255, 106, 0, 0.1);
  color: #ff6a00;
}

@media (max-width: 768px) {
  .search-results-container {
    padding: 15px;
  }

  .search-header {
    flex-direction: column;
    gap: 15px;
  }

  .back-btn {
    align-self: flex-start;
  }

  .search-input {
    max-width: 100%;
  }

  .results-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 16px;
  }

  .results-header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }

  .product-name {
    font-size: 13px;
    height: 36px;
    line-height: 18px;
  }

  .current-price {
    font-size: 20px;
  }

  .product-meta {
    font-size: 11px;
  }
}
</style>
