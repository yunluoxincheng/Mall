# Design: 添加后台商品管理页面

## Overview

本文档详细说明了后台商品管理页面的技术设计和实现方案。

## Architecture

### Page Structure

```
mall-frontend/src/pages/admin/
├── ProductManagement.vue      # 商品列表页
├── ProductForm.vue            # 商品编辑/新增表单
└── CategorySelector.vue       # (已存在) 分类选择组件
```

### Component Hierarchy

```
ProductManagement.vue
├── SearchBar (el-form)
│   ├── 商品名称搜索 (el-input)
│   ├── 分类筛选 (el-select)
│   └── 状态筛选 (el-select)
├── ActionButtons (el-button)
│   ├── 新增商品
│   └── 刷新列表
├── ProductTable (el-table)
│   ├── 商品信息列
│   ├── 价格列
│   ├── 库存列
│   ├── 销量列
│   ├── 分类列
│   ├── 状态列
│   └── 操作列 (编辑/删除/上下架)
└── Pagination (el-pagination)

ProductForm.vue
├── el-form
│   ├── 基本信息
│   │   ├── 商品名称 (el-input, 必填)
│   │   ├── 商品副标题 (el-input)
│   │   ├── 品牌 (el-input)
│   │   └── 分类选择 (CategorySelector)
│   ├── 价格库存
│   │   ├── 原价 (el-input-number)
│   │   ├── 售价 (el-input-number, 必填)
│   │   └── 库存 (el-input-number)
│   ├── 商品图片
│   │   ├── 主图上传 (el-upload)
│   │   ├── 主图预览
│   │   ├── 多图上传 (el-upload)
│   │   └── 多图预览列表
│   ├── 商品描述
│   │   └── 描述 (el-input-type="textarea")
│   ├── 状态
│   │   └── 上架状态 (el-switch)
│   └── 操作按钮
│       ├── 保存
│       └── 取消
```

## Data Flow

### 商品列表加载流程

```
1. 用户访问 /admin/products
2. 组件 onMounted 触发
3. 调用 getProductList API
4. API 返回分页数据
5. 更新 tableData 和 pagination
6. 渲染表格
```

### 商品编辑流程

```
1. 用户点击编辑按钮
2. 路由跳转到 /admin/products/edit/:id
3. 组件 onMounted 触发
4. 调用 getProductDetail(id) API
5. 填充表单数据
6. 用户修改表单
7. 点击保存按钮
8. 表单验证
9. 调用 updateProduct API
10. 成功后返回列表页
```

### 图片上传流程

```
1. 用户选择图片文件
2. 前端验证文件类型和大小
3. 调用 uploadImage API
4. API 返回图片 URL
5. 更新表单的 image 字段
6. 显示图片预览
```

## API Integration

### 新增 API 函数 (src/api/manager.js)

```javascript
/**
 * 商品管理相关 API
 */

// 分页查询商品列表
export function getProductList(params) {
  return request({
    url: '/admin/products',
    method: 'get',
    params
  })
}

// 获取商品详情
export function getProductDetail(id) {
  return request({
    url: `/admin/products/${id}`,
    method: 'get'
  })
}

// 新增商品
export function createProduct(data) {
  return request({
    url: '/admin/products',
    method: 'post',
    data
  })
}

// 更新商品
export function updateProduct(id, data) {
  return request({
    url: `/admin/products/${id}`,
    method: 'put',
    data
  })
}

// 删除商品
export function deleteProduct(id) {
  return request({
    url: `/admin/products/${id}`,
    method: 'delete'
  })
}

// 更新商品状态
export function updateProductStatus(id, status) {
  return request({
    url: `/admin/products/${id}/status`,
    method: 'put',
    params: { status }
  })
}

// 更新商品库存
export function updateProductStock(id, stock) {
  return request({
    url: `/admin/products/${id}/stock`,
    method: 'put',
    params: { stock }
  })
}

// 上传单张图片
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('type', 'product')

  return request({
    url: '/upload/image',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 上传多张图片
export function uploadImages(files) {
  const formData = new FormData()
  files.forEach(file => formData.append('files', file))
  formData.append('type', 'product')

  return request({
    url: '/upload/images',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 删除图片
export function deleteImage(relativePath) {
  return request({
    url: '/upload/image',
    method: 'delete',
    params: { path: relativePath }
  })
}
```

## State Management

使用 Vue 3 Composition API 进行本地状态管理，无需额外的状态管理库。

### ProductManagement.vue 状态

```javascript
const state = {
  // 查询参数
  queryParams: {
    name: '',
    categoryId: null,
    status: null,
    pageNum: 1,
    pageSize: 10
  },

  // 表格数据
  tableData: [],
  loading: false,

  // 分页
  total: 0,

  // 分类列表
  categoryOptions: []
}
```

### ProductForm.vue 状态

```javascript
const state = {
  // 表单数据
  formData: {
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
    status: 1
  },

  // 表单验证规则
  rules: {
    name: [
      { required: true, message: '请输入商品名称', trigger: 'blur' },
      { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
    ],
    price: [
      { required: true, message: '请输入商品售价', trigger: 'blur' }
    ],
    categoryId: [
      { required: true, message: '请选择商品分类', trigger: 'change' }
    ]
  },

  // 图片上传状态
  mainImageUploading: false,
  imagesUploading: false,

  // 提交状态
  submitting: false
}
```

## Validation Strategy

### 前端验证

1. **表单字段验证**
   - 商品名称：必填，2-100字符
   - 售价：必填，大于0
   - 分类：必选
   - 库存：非负整数
   - 图片：仅支持 jpg/jpeg/png/gif，最大 5MB

2. **表单提交验证**
   - 使用 Element Plus 的 `el-form` 验证
   - 提交前验证所有必填字段

### 后端验证

后端已有完整的验证机制：
- `@Validated` 注解验证 DTO
- `BusinessException` 处理业务异常
- 自定义 `ResponseCode` 错误码

## Error Handling

### API 错误处理

```javascript
try {
  await createProduct(formData)
  ElMessage.success('商品创建成功')
  router.push('/admin/products')
} catch (error) {
  if (error.code === 'VALIDATION_ERROR') {
    // 显示字段级错误
    showFieldErrors(error.errors)
  } else {
    ElMessage.error(error.message || '操作失败')
  }
}
```

### 图片上传错误处理

```javascript
const handleUpload = async (file) => {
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
    const result = await uploadImage(file)
    formData.image = result.data.url
    return true
  } catch (error) {
    ElMessage.error('图片上传失败')
    return false
  }
}
```

## UX Considerations

### 列表页交互

1. **搜索反馈**
   - 输入框带搜索按钮
   - 支持回车键触发搜索
   - 搜索时显示加载状态

2. **表格操作**
   - 状态切换使用开关，即时生效
   - 删除操作需要二次确认
   - 长文本使用 tooltip 显示

3. **分页**
   - 显示总记录数
   - 支持快速跳转

### 表单页交互

1. **图片上传**
   - 拖拽上传支持
   - 上传进度显示
   - 图片预览缩略图
   - 删除图片按钮

2. **分类选择**
   - 级联选择
   - 支持搜索

3. **表单保存**
   - 保存时禁用按钮，防止重复提交
   - 成功后返回列表页
   - 失败时停留在当前页，显示错误信息

## Security Considerations

1. **路由守卫**
   - 管理员路由需要 `admin_token` cookie
   - 未登录自动跳转到登录页

2. **权限验证**
   - 后端使用 `@PreAuthorize("hasRole('ADMIN')")` 验证
   - 前端只做显示控制，不依赖前端验证

3. **图片安全**
   - 后端验证文件类型和内容
   - 使用 UUID 文件名避免路径遍历

## Performance Considerations

1. **图片懒加载**
   - 列表页使用缩略图
   - 图片加载失败时显示默认图

2. **分页加载**
   - 默认每页 10 条记录
   - 避免一次性加载大量数据

3. **防抖处理**
   - 搜索输入使用防抖，减少 API 调用

## Accessibility

1. **键盘导航**
   - 表格支持键盘选择
   - 表单支持 Tab 键导航

2. **语义化标签**
   - 使用 appropriate HTML5 elements

3. **视觉反馈**
   - 操作成功/失败有明确的提示信息
