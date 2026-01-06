<template>
  <div class="admin-product-form">
    <!-- 顶部导航 -->
    <div class="admin-header">
      <div class="admin-header-content">
        <h1>{{ isEdit ? '编辑商品' : '新增商品' }}</h1>
        <el-button @click="goBack" plain>
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </div>
    </div>

    <!-- 表单卡片 -->
    <el-card class="form-card" shadow="hover">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="120px"
        v-loading="loading"
      >
        <!-- 基本信息 -->
        <div class="form-section">
          <h3 class="section-title">基本信息</h3>
          <el-form-item label="商品名称" prop="name">
            <el-input
              v-model="formData.name"
              placeholder="请输入商品名称"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>
          <el-form-item label="商品副标题">
            <el-input
              v-model="formData.subtitle"
              placeholder="请输入商品副标题"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
          <el-form-item label="品牌">
            <el-input
              v-model="formData.brand"
              placeholder="请输入商品品牌"
              maxlength="50"
            />
          </el-form-item>
          <el-form-item label="商品分类" prop="categoryId">
            <CategorySelector
              v-model="formData.categoryId"
              @change="handleCategoryChange"
            />
          </el-form-item>
        </div>

        <!-- 价格库存 -->
        <div class="form-section">
          <h3 class="section-title">价格库存</h3>
          <el-form-item label="原价">
            <el-input-number
              v-model="formData.originalPrice"
              :min="0"
              :precision="2"
              :step="0.01"
              placeholder="原价"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="售价" prop="price">
            <el-input-number
              v-model="formData.price"
              :min="0"
              :precision="2"
              :step="0.01"
              placeholder="售价"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="库存" prop="stock">
            <el-input-number
              v-model="formData.stock"
              :min="0"
              :precision="0"
              placeholder="库存数量"
              controls-position="right"
            />
          </el-form-item>
        </div>

        <!-- 商品图片 -->
        <div class="form-section">
          <h3 class="section-title">商品图片</h3>
          <el-form-item label="商品主图">
            <div class="upload-container">
              <el-upload
                class="main-image-uploader"
                :show-file-list="false"
                :before-upload="handleMainImageUpload"
                :http-request="() => {}"
                accept="image/jpeg,image/jpg,image/png,image/gif"
              >
                <div v-if="formData.image" class="preview-wrapper">
                  <el-image
                    :src="formData.image"
                    fit="cover"
                    class="main-image-preview"
                    :preview-src-list="[formData.image]"
                  />
                  <div class="preview-mask">
                    <el-icon><ZoomIn /></el-icon>
                    <span>点击预览</span>
                  </div>
                </div>
                <div v-else class="upload-placeholder">
                  <el-icon class="upload-icon"><Plus /></el-icon>
                  <div>上传主图</div>
                </div>
              </el-upload>
              <el-button
                v-if="formData.image"
                type="danger"
                size="small"
                @click="removeMainImage"
                class="remove-btn"
              >
                删除
              </el-button>
            </div>
            <div class="upload-tip">支持 jpg、png、gif 格式，文件大小不超过 5MB</div>
          </el-form-item>
          <el-form-item label="商品图片">
            <div class="upload-container">
              <el-upload
                class="images-uploader"
                :file-list="imageFileList"
                :on-preview="handleImagePreview"
                :on-remove="handleImageRemove"
                :before-upload="handleImagesUpload"
                :http-request="() => {}"
                list-type="picture-card"
                accept="image/jpeg,image/jpg,image/png,image/gif"
                multiple
              >
                <el-icon><Plus /></el-icon>
              </el-upload>
            </div>
            <div class="upload-tip">支持多张图片，拖拽可调整顺序</div>
          </el-form-item>
        </div>

        <!-- 商品描述 -->
        <div class="form-section">
          <h3 class="section-title">商品描述</h3>
          <el-form-item label="商品描述">
            <el-input
              v-model="formData.description"
              type="textarea"
              :rows="6"
              placeholder="请输入商品详细描述"
              maxlength="2000"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 状态 -->
        <div class="form-section">
          <h3 class="section-title">状态</h3>
          <el-form-item label="上架状态">
            <el-switch
              v-model="formData.status"
              :active-value="1"
              :inactive-value="0"
              active-text="上架"
              inactive-text="下架"
            />
          </el-form-item>
        </div>

        <!-- 操作按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '保存' : '创建' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Plus, ZoomIn } from '@element-plus/icons-vue'
import {
  getProductDetailAdmin,
  createProduct,
  updateProduct,
  uploadImage,
  uploadImages
} from '@/api/manager'
import CategorySelector from './CategorySelector.vue'

const router = useRouter()
const route = useRoute()

const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)
const imageFileList = ref([])

// 是否为编辑模式
const isEdit = computed(() => {
  return !!route.params.id
})

// 表单数据
const formData = ref({
  name: '',
  subtitle: '',
  description: '',
  originalPrice: null,
  price: null,
  stock: 0,
  image: '',
  images: [],
  categoryId: null,
  brand: '',
  status: 0
})

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入商品售价', trigger: 'blur' },
    { type: 'number', min: 0, message: '售价不能为负数', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存数量', trigger: 'blur' },
    { type: 'number', min: 0, message: '库存不能为负数', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ]
}

// 返回列表页
const goBack = () => {
  router.push('/admin/products')
}

// 取消
const handleCancel = () => {
  router.push('/admin/products')
}

// 分类变化
const handleCategoryChange = (category) => {
  console.log('Selected category:', category)
}

// 上传主图
const handleMainImageUpload = async (file) => {
  // 验证文件类型
  const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('只支持 JPG、PNG、GIF 格式的图片')
    return false
  }

  // 验证文件大小
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }

  try {
    const response = await uploadImage(file, 'products')
    if (response.data && response.data.success) {
      formData.value.image = response.data.data.url
      ElMessage.success('主图上传成功')
      return true
    }
  } catch (err) {
    console.error('上传失败:', err)
    ElMessage.error('图片上传失败')
  }
  return false
}

// 删除主图
const removeMainImage = () => {
  formData.value.image = ''
}

// 上传多图
const handleImagesUpload = async (file) => {
  // 验证文件类型
  const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('只支持 JPG、PNG、GIF 格式的图片')
    return false
  }

  // 验证文件大小
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }

  try {
    const response = await uploadImage(file, 'products')
    if (response.data && response.data.success) {
      formData.value.images.push(response.data.data.url)
      updateImageFileList()
      ElMessage.success('图片上传成功')
    }
  } catch (err) {
    console.error('上传失败:', err)
    ElMessage.error('图片上传失败')
  }
  return false
}

// 更新图片文件列表
const updateImageFileList = () => {
  imageFileList.value = formData.value.images.map((url, index) => ({
    name: `image_${index + 1}`,
    url: url
  }))
}

// 预览图片
const handleImagePreview = (file) => {
  console.log('Preview:', file)
}

// 删除图片
const handleImageRemove = (file) => {
  const index = imageFileList.value.findIndex(item => item.url === file.url)
  if (index > -1) {
    formData.value.images.splice(index, 1)
    updateImageFileList()
  }
}

// 加载商品详情（编辑模式）
const loadProductDetail = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const response = await getProductDetailAdmin(id)
    if (response.data && response.data.success) {
      const data = response.data.data
      formData.value = {
        name: data.name || '',
        subtitle: data.subtitle || '',
        description: data.description || '',
        originalPrice: data.originalPrice || null,
        price: data.price || null,
        stock: data.stock || 0,
        image: data.image || '',
        images: data.images || [],
        categoryId: data.categoryId || null,
        brand: data.brand || '',
        status: data.status ?? 0
      }
      updateImageFileList()
    }
  } catch (err) {
    console.error('加载商品详情失败:', err)
    ElMessage.error('加载商品详情失败')
    goBack()
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const data = {
      ...formData.value,
      images: formData.value.images.join(',')
    }

    if (isEdit.value) {
      await updateProduct(route.params.id, data)
      ElMessage.success('商品更新成功')
    } else {
      await createProduct(data)
      ElMessage.success('商品创建成功')
    }
    goBack()
  } catch (err) {
    console.error('提交失败:', err)
    if (err.response && err.response.data && err.response.data.message) {
      ElMessage.error(err.response.data.message)
    } else {
      ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
    }
  } finally {
    submitting.value = false
  }
}

// 页面加载
onMounted(() => {
  if (isEdit.value) {
    loadProductDetail()
  }
})
</script>

<style scoped>
.admin-product-form {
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
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1000px;
  margin: 0 auto;
}

.admin-header-content h1 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.form-card {
  max-width: 1000px;
  margin: 0 auto;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.form-section {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.form-section:last-of-type {
  border-bottom: none;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px 0;
}

.upload-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.main-image-uploader {
  width: 150px;
  height: 150px;
}

.preview-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
}

.main-image-preview {
  width: 100%;
  height: 100%;
  border-radius: 6px;
}

.preview-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  font-size: 14px;
  opacity: 0;
  transition: opacity 0.3s;
  border-radius: 6px;
  cursor: pointer;
}

.preview-wrapper:hover .preview-mask {
  opacity: 1;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  background: #fafafa;
  color: #8c8c8c;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-placeholder:hover {
  border-color: #409eff;
  color: #409eff;
}

.upload-icon {
  font-size: 28px;
  margin-bottom: 8px;
}

.remove-btn {
  width: fit-content;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
}

.images-uploader {
  width: 100%;
}

:deep(.el-upload-list--picture-card) {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

:deep(.el-upload--picture-card) {
  width: 100px;
  height: 100px;
}

:deep(.el-upload-list__item) {
  width: 100px;
  height: 100px;
}

@media (max-width: 768px) {
  .admin-header-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  :deep(.el-form-item__label) {
    width: 80px !important;
  }

  :deep(.el-input-number) {
    width: 100% !important;
  }
}
</style>
