<template>
  <div class="points-exchange-page">
    <!-- 返回按钮 -->
    <div class="back-header">
      <el-button type="primary" plain @click="goBack" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">积分兑换</h1>
      <p class="page-subtitle">用积分兑换精美礼品和优惠券</p>
      <el-button link type="primary" @click="goToExchangeRecords" class="records-link">查看兑换记录</el-button>
    </div>

    <div class="exchange-container">
      <!-- 用户积分卡 -->
      <el-card class="points-card" shadow="hover">
        <div class="points-info">
          <div class="points-icon">
            <el-icon><Coin /></el-icon>
          </div>
          <div class="points-content">
            <div class="points-label">您当前拥有</div>
            <div class="points-value">{{ currentPoints }}<span> 积分</span></div>
            <el-button link type="primary" @click="goToPointsRecords">查看积分记录</el-button>
          </div>
        </div>
      </el-card>

      <!-- 筛选选项 -->
      <el-card class="filter-card" shadow="hover">
        <div class="filter-group">
          <el-select v-model="selectedType" placeholder="商品类型" clearable @change="loadProducts(1)">
            <el-option label="全部类型" value="" />
            <el-option label="实物商品" value="1" />
            <el-option label="优惠券" value="2" />
          </el-select>
          <el-select v-model="selectedSort" placeholder="排序" clearable @change="loadProducts(1)">
            <el-option label="默认排序" value="default" />
            <el-option label="积分从低到高" value="points_asc" />
            <el-option label="积分从高到低" value="points_desc" />
          </el-select>
          <el-button type="primary" @click="loadProducts(1)">筛选</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </el-card>

      <!-- 商品列表 -->
      <div v-if="products.length > 0" class="products-grid">
        <div v-for="product in products" :key="product.id" class="product-card" :class="{ 'out-of-stock': product.stock === 0 }">
          <div class="product-image">
            <img :src="product.image || '/default-product.jpg'" :alt="product.name" />
            <div v-if="product.stock === 0" class="out-of-stock-tag">库存不足</div>
            <el-tag v-if="product.productType === 2" type="warning" class="product-type-tag">优惠券</el-tag>
          </div>

          <div class="product-info">
            <div class="product-name">{{ product.name }}</div>
            <div class="product-description">{{ product.description }}</div>

            <div class="product-footer">
              <div class="points-required">
                <span class="points-label">需要</span>
                <span class="points-number">{{ product.pointsRequired }}</span>
                <span class="points-unit">积分</span>
              </div>

              <el-button
                v-if="product.stock > 0"
                :type="currentPoints >= product.pointsRequired ? 'primary' : 'info'"
                :disabled="currentPoints < product.pointsRequired"
                size="small"
                @click="exchangeProduct(product)"
              >
                {{ currentPoints >= product.pointsRequired ? '立即兑换' : '积分不足' }}
              </el-button>
              <el-button v-else disabled size="small">库存不足</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty v-else description="暂无商品" />

      <!-- 分页 -->
      <el-pagination
        v-if="total > 0"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
      />

      <!-- 兑换说明 -->
      <el-card class="instructions-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon style="color: #FF6A00;"><Document /></el-icon>
            <span class="card-title">兑换说明</span>
          </div>
        </template>
        <ul class="instructions-list">
          <li>✓ 积分可直接用于兑换商品和优惠券</li>
          <li>✓ 兑换成功后，积分将立即扣除</li>
          <li>✓ 实物商品兑换后请等待发货</li>
          <li>✓ 优惠券兑换后可在订单中使用</li>
          <li>✓ 已兑换的商品不支持退回</li>
        </ul>
      </el-card>
    </div>

    <!-- 兑换对话框 -->
    <el-dialog v-model="exchangeDialogVisible" :title="selectedProductForExchange?.productType === 1 ? '填写收货信息' : '磨换确认'" width="500px" @close="resetExchangeDialog">
      <!-- 实物商品收货信息表单 -->
      <div v-if="selectedProductForExchange?.productType === 1" class="exchange-form">
        <el-form :model="exchangeForm" label-width="100px" @submit.prevent>
          <el-form-item label="收货人">
            <el-input v-model="exchangeForm.receiverName" placeholder="请输入收货人姓名" />
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="exchangeForm.receiverPhone" placeholder="请输入联系电话" />
          </el-form-item>
          <el-form-item label="收货地址">
            <el-input v-model="exchangeForm.receiverAddress" placeholder="请输入收货地址" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="exchangeForm.remark" placeholder="可不填（可或需货上床时间等）" type="textarea" :rows="2" />
          </el-form-item>
        </el-form>
      </div>
          
      <!-- 优惠券确认 -->
      <div v-else class="coupon-exchange-info">
        <el-alert type="success" :closable="false" title="优惠券将立即添加到你的个人账户">1 </el-alert>
        <div style="margin-top: 20px; text-align: center;">
          <p><strong>{{ selectedProductForExchange?.name }}</strong></p>
          <p>正在美化中...请稍候</p>
        </div>
      </div>
    
      <template #footer>
        <el-button v-if="selectedProductForExchange?.productType === 1" @click="exchangeDialogVisible = false">取消</el-button>
        <el-button v-if="selectedProductForExchange?.productType === 1" type="primary" :loading="isExchanging" @click="confirmExchange">确认兑换</el-button>
        <el-button v-else type="primary" @click="exchangeDialogVisible = false">稍后</el-button>
      </template>
    </el-dialog>
    
    <!-- 兑换成功提示 -->
    <el-dialog v-model="successDialogVisible" title="兑换成功" width="400px" :close-on-click-modal="false" :close-on-press-escape="false">
      <div class="exchange-success">
        <div class="success-icon">
          <el-icon><SuccessFilled /></el-icon>
        </div>
        <div class="success-text">
          <p class="success-title">恐喜你！兑换成功</p>
          <p v-if="exchangedProduct?.productType === 1" class="success-desc">实物商品已生成订单，请特会发货！</p>
          <p v-else class="success-desc">优惠券已添加到你的账户，下单时会用上哦！</p>
          <div class="exchange-details">
            <p><span>商品名称:</span> <strong>{{ exchangedProduct?.name }}</strong></p>
            <p><span>殈收积分:</span> <strong>{{ exchangedProduct?.pointsRequired }}</strong></p>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="handleSuccessAction">{{ exchangedProduct?.productType === 1 ? '查看订单' : '查看优惠券' }}</el-button>
        <el-button @click="successDialogVisible = false">继续浏覧</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Coin, Document, SuccessFilled, ArrowLeft } from '@element-plus/icons-vue'
import Cookies from 'js-cookie'
import { getPointsExchangeProducts, exchangePointsProduct, getUserInfo } from '@/api/manager'

const router = useRouter()

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 数据
const products = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const currentPoints = ref(0)

// 筛选条件
const selectedType = ref('')
const selectedSort = ref('default')

// 监听分页变化
watch(currentPage, (newPage) => {
  loadProducts(newPage)
})

watch(pageSize, () => {
  loadProducts(1)
})

// 兑换流程中的数据
const exchangeDialogVisible = ref(false)
const successDialogVisible = ref(false)
const isExchanging = ref(false)
const selectedProductForExchange = ref(null)
const exchangedProduct = ref(null)
const exchangeForm = ref({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  remark: ''
})

// 加载用户积分
const loadUserPoints = async () => {
  try {
    const response = await getUserInfo()
    if (response.data && response.data.success) {
      currentPoints.value = response.data.data.points || 0
    }
  } catch (error) {
    console.error('加载用户积分失败:', error)
  }
}

// 加载商品列表
const loadProducts = async (page = 1) => {
  try {
    const adminInfo = Cookies.get('admin_info')
    if (!adminInfo) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    currentPage.value = page

    const response = await getPointsExchangeProducts(page, pageSize.value)
    if (response.data && response.data.success) {
      let items = response.data.data.records || []

      // 筛选
      if (selectedType.value) {
        items = items.filter(p => p.productType === parseInt(selectedType.value))
      }

      // 排序
      if (selectedSort.value === 'points_asc') {
        items.sort((a, b) => a.pointsRequired - b.pointsRequired)
      } else if (selectedSort.value === 'points_desc') {
        items.sort((a, b) => b.pointsRequired - a.pointsRequired)
      }

      products.value = items
      total.value = response.data.data.total || 0
    } else {
      ElMessage.error('加载商品失败')
    }
  } catch (error) {
    console.error('加载商品失败:', error)
    ElMessage.error('加载商品失败')
  }
}

// 兑换商品
const exchangeProduct = async (product) => {
  try {
    // 检查积分是否足够
    if (currentPoints.value < product.pointsRequired) {
      ElMessage.warning('积分不足，无法兑换')
      return
    }

    // 不同类型的商品有不同的处理流程
    if (product.productType === 1) {
      // 实物商品 - 需要填写收货信息
      selectedProductForExchange.value = product
      resetExchangeForm()
      exchangeDialogVisible.value = true
    } else {
      // 优惠券 - 直接确认兑换
      await ElMessageBox.confirm(
        `确定要用 ${product.pointsRequired} 积分兑换 "${product.name}" 吗？`,
        '确认兑换',
        {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
      
      // 直接执行兑换
      selectedProductForExchange.value = product
      await executeExchange(product, null)
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('兑换错误:', error)
    }
  }
}

// 确认兑换（实物商品）
const confirmExchange = async () => {
  try {
    // 验证收货信息
    if (!exchangeForm.value.receiverName) {
      ElMessage.warning('请填写收货人姓名')
      return
    }
    if (!exchangeForm.value.receiverPhone) {
      ElMessage.warning('请填写联系电话')
      return
    }
    if (!exchangeForm.value.receiverAddress) {
      ElMessage.warning('请填写收货地址')
      return
    }

    // 执行兑换
    await executeExchange(selectedProductForExchange.value, exchangeForm.value)
  } catch (error) {
    console.error('兑换错误:', error)
  }
}

// 执行兑换
const executeExchange = async (product, receiverInfo) => {
  isExchanging.value = true
  try {
    // 根据商品类型构建不同的请求数据
    let exchangeData = {
      productId: product.id
    }
    
    // 仅对实物商品（productType=1）的收货信息是一必需的
    if (product.productType === 1) {
      exchangeData.receiverName = receiverInfo.receiverName
      exchangeData.receiverPhone = receiverInfo.receiverPhone
      exchangeData.receiverAddress = receiverInfo.receiverAddress
      exchangeData.remark = receiverInfo.remark
    }
    // 优惠券（productType=2）不需要收货信息
    
    const response = await exchangePointsProduct(exchangeData)
    if (response.data && response.data.success) {
      exchangedProduct.value = product
      exchangeDialogVisible.value = false
      successDialogVisible.value = true
      
      // 更新积分
      loadUserPoints()
      
      // 重新加载商品列表
      loadProducts(1)
    } else {
      ElMessage.error(response.data?.message || '兑换失败')
    }
  } catch (error) {
    console.error('兑换失败:', error)
    ElMessage.error(error.response?.data?.message || '兑换失败，请稍后重试')
  } finally {
    isExchanging.value = false
  }
}

// 处理成功后的操作
const handleSuccessAction = () => {
  if (exchangedProduct.value?.productType === 1) {
    // 实物商品，跳转到订单
    router.push('/orders')
  } else {
    // 优惠券，跳转到儯惠券中心
    router.push('/coupon-center')
  }
  successDialogVisible.value = false
}

// 重置兑换对话框
const resetExchangeDialog = () => {
  selectedProductForExchange.value = null
  resetExchangeForm()
}

// 重置兑换表单
const resetExchangeForm = () => {
  exchangeForm.value = {
    receiverName: '',
    receiverPhone: '',
    receiverAddress: '',
    remark: ''
  }
}

// 关闭兑换结果对话框
const closeExchangeDialog = () => {
  if (exchangedProduct.value?.productType === 1) {
    // 实物商品，跳转到订单
    router.push('/orders')
  } else {
    // 优惠券，跳转到我的优惠券
    router.push('/my-coupons')
  }
  exchangeDialogVisible.value = false
}

// 重置筛选
const resetFilters = () => {
  selectedType.value = ''
  selectedSort.value = 'default'
  loadProducts(1)
}

// 查看积分记录
const goToPointsRecords = () => {
  router.push('/points-records')
}

// 查看兑换记录
const goToExchangeRecords = () => {
  router.push('/points-exchange-records')
}

// 组件挂载时加载数据
onMounted(() => {
  const adminInfo = Cookies.get('admin_info')
  if (!adminInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  loadUserPoints()
  loadProducts(1)
})
</script>

<style scoped>
.points-exchange-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf5 100%);
  padding: 20px;
}

.back-header {
  margin-bottom: 20px;
}

.back-btn {
  border-radius: 50px !important;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.page-header {
  max-width: 1400px;
  margin: 0 auto 30px;
  text-align: center;
  color: white;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}

.page-subtitle {
  font-size: 14px;
  opacity: 0.8;
}

.records-link {
  margin-top: 10px;
  color: white;
  font-size: 14px;
}

.exchange-container {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.points-card {
  border-radius: 12px;
  overflow: hidden;
}

.points-info {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #ff9a5b 0%, #ff6a00 100%);
  color: white;
  border-radius: 12px;
}

.points-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  background-color: rgba(255, 255, 255, 0.2);
  flex-shrink: 0;
}

.points-content {
  flex: 1;
}

.points-label {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 5px;
}

.points-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}

.points-value span {
  font-size: 16px;
  margin-left: 5px;
}

.filter-card {
  border-radius: 12px;
  overflow: hidden;
}

.filter-group {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

.filter-group > * {
  flex: 1;
  min-width: 150px;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
}

.product-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.product-card.out-of-stock {
  opacity: 0.6;
}

.product-image {
  position: relative;
  width: 100%;
  height: 200px;
  background: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.out-of-stock-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.product-type-tag {
  position: absolute;
  top: 10px;
  left: 10px;
}

.product-info {
  padding: 15px;
  display: flex;
  flex-direction: column;
  flex: 1;
}

.product-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-description {
  font-size: 12px;
  color: #909399;
  margin-bottom: 12px;
  flex: 1;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.points-required {
  display: flex;
  align-items: center;
  gap: 4px;
}

.points-label {
  font-size: 12px;
  color: #909399;
}

.points-number {
  font-size: 18px;
  font-weight: bold;
  color: #ff6a00;
}

.points-unit {
  font-size: 12px;
  color: #909399;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding: 20px 0;
}

.instructions-card {
  border-radius: 12px;
  overflow: hidden;
  margin-top: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.instructions-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.instructions-list li {
  padding: 8px 0;
  color: #606266;
  font-size: 14px;
}

.exchange-result {
  text-align: center;
  padding: 20px 0;
}

.result-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: white;
  margin: 0 auto 20px;
}

.result-icon.success {
  background-color: #67c23a;
}

.result-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.result-detail {
  text-align: left;
  background-color: #f5f7fa;
  padding: 12px;
  border-radius: 8px;
  font-size: 13px;
  color: #606266;
}

.result-detail p {
  margin: 6px 0;
}

/* 兑换表单 */
.exchange-form {
  padding: 20px 0;
}

/* 兑换成功样式 */
.exchange-success {
  text-align: center;
  padding: 40px 20px;
}

.success-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: #67c23a;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
  color: white;
  margin: 0 auto 20px;
  animation: scaleIn 0.5s ease-out;
}

@keyframes scaleIn {
  from {
    transform: scale(0);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

.success-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.success-desc {
  font-size: 14px;
  color: #606266;
  margin-bottom: 20px;
}

.exchange-details {
  background-color: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  margin-top: 20px;
  text-align: left;
}

.exchange-details p {
  display: flex;
  justify-content: space-between;
  margin: 8px 0;
  font-size: 14px;
  color: #606266;
}

.exchange-details span {
  font-weight: 500;
  color: #303133;
}

/* 优惠券兑换信息 */
.coupon-exchange-info {
  padding: 20px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .points-exchange-page {
    padding: 10px;
  }

  .page-title {
    font-size: 24px;
  }

  .points-info {
    flex-direction: column;
    text-align: center;
  }

  .products-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
    gap: 12px;
  }

  .product-image {
    height: 150px;
  }

  .filter-group {
    flex-direction: column;
  }

  .filter-group > * {
    width: 100%;
  }
}
</style>
