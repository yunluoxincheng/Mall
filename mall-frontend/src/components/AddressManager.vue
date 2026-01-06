<template>
  <div class="address-manager">
    <div class="address-header">
      <h3>收货地址管理</h3>
      <el-button type="primary" @click="showAddDialog" :disabled="addresses.length >= 20">
        <el-icon><Plus /></el-icon>
        添加新地址
      </el-button>
    </div>

    <el-empty v-if="addresses.length === 0" description="暂无收货地址，请添加" />

    <div v-else class="address-list">
      <div
        v-for="address in addresses"
        :key="address.id"
        class="address-card"
        :class="{ 'is-default': address.isDefault === 1 }"
      >
        <div class="address-content">
          <div class="address-header-line">
            <span class="receiver-name">{{ address.receiverName }}</span>
            <span class="receiver-phone">{{ address.receiverPhone }}</span>
            <el-tag v-if="address.isDefault === 1" type="success" size="small">默认</el-tag>
          </div>
          <div class="address-detail">
            {{ formatAddress(address) }}
          </div>
        </div>
        <div class="address-actions">
          <el-button
            v-if="address.isDefault !== 1"
            type="primary"
            link
            @click="setDefault(address.id)"
          >
            设为默认
          </el-button>
          <el-button type="primary" link @click="editAddress(address)">编辑</el-button>
          <el-button type="danger" link @click="confirmDelete(address)">删除</el-button>
        </div>
      </div>
    </div>

    <!-- 添加/编辑地址对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑地址' : '添加新地址'"
      width="500px"
    >
      <el-form :model="addressForm" :rules="rules" ref="addressFormRef" label-width="90px">
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="addressForm.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="receiverPhone">
          <el-input v-model="addressForm.receiverPhone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="地区" prop="region">
          <el-cascader
            v-model="addressForm.region"
            :options="regionOptions"
            placeholder="请选择省市区"
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input
            v-model="addressForm.detailAddress"
            type="textarea"
            :rows="3"
            placeholder="请输入详细地址（街道、门牌号等）"
          />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addressForm.isDefault" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddress" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAddressList,
  addAddress,
  updateAddress,
  deleteAddress,
  setDefaultAddress
} from '../api/manager'

const addresses = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const currentEditId = ref(null)
const addressFormRef = ref(null)

const addressForm = reactive({
  receiverName: '',
  receiverPhone: '',
  region: [],
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: false
})

const rules = {
  receiverName: [
    { required: true, message: '请输入收货人姓名', trigger: 'blur' }
  ],
  receiverPhone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  detailAddress: [
    { required: true, message: '请输入详细地址', trigger: 'blur' }
  ]
}

// 简化的地区选项（实际项目应使用完整数据）
const regionOptions = [
  {
    value: '北京市',
    label: '北京市',
    children: [
      {
        value: '北京市',
        label: '北京市',
        children: [
          { value: '朝阳区', label: '朝阳区' },
          { value: '海淀区', label: '海淀区' },
          { value: '东城区', label: '东城区' },
          { value: '西城区', label: '西城区' }
        ]
      }
    ]
  },
  {
    value: '上海市',
    label: '上海市',
    children: [
      {
        value: '上海市',
        label: '上海市',
        children: [
          { value: '浦东新区', label: '浦东新区' },
          { value: '黄浦区', label: '黄浦区' },
          { value: '徐汇区', label: '徐汇区' },
          { value: '长宁区', label: '长宁区' }
        ]
      }
    ]
  },
  {
    value: '广东省',
    label: '广东省',
    children: [
      {
        value: '广州市',
        label: '广州市',
        children: [
          { value: '天河区', label: '天河区' },
          { value: '越秀区', label: '越秀区' },
          { value: '海珠区', label: '海珠区' }
        ]
      },
      {
        value: '深圳市',
        label: '深圳市',
        children: [
          { value: '福田区', label: '福田区' },
          { value: '南山区', label: '南山区' },
          { value: '罗湖区', label: '罗湖区' }
        ]
      }
    ]
  }
]

const loadAddresses = async () => {
  try {
    const res = await getAddressList()
    if (res.data && res.data.success) {
      addresses.value = res.data.data || []
    }
  } catch (error) {
    console.error('加载地址列表失败:', error)
    ElMessage.error('加载地址列表失败')
  }
}

const formatAddress = (address) => {
  const parts = []
  if (address.province) parts.push(address.province)
  if (address.city && address.city !== address.province) parts.push(address.city)
  if (address.district) parts.push(address.district)
  parts.push(address.detailAddress)
  return parts.join(' ')
}

const showAddDialog = () => {
  isEdit.value = false
  currentEditId.value = null
  Object.assign(addressForm, {
    receiverName: '',
    receiverPhone: '',
    region: [],
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    isDefault: false
  })
  dialogVisible.value = true
}

const editAddress = (address) => {
  isEdit.value = true
  currentEditId.value = address.id
  const region = []
  if (address.province) region.push(address.province)
  if (address.city) region.push(address.city)
  if (address.district) region.push(address.district)

  Object.assign(addressForm, {
    receiverName: address.receiverName,
    receiverPhone: address.receiverPhone,
    region,
    province: address.province,
    city: address.city,
    district: address.district,
    detailAddress: address.detailAddress,
    isDefault: address.isDefault === 1
  })
  dialogVisible.value = true
}

const submitAddress = async () => {
  await addressFormRef.value.validate()

  submitting.value = true
  try {
    const [province, city, district] = addressForm.region
    const data = {
      receiverName: addressForm.receiverName,
      receiverPhone: addressForm.receiverPhone,
      province,
      city,
      district,
      detailAddress: addressForm.detailAddress,
      isDefault: addressForm.isDefault ? 1 : 0
    }

    if (isEdit.value) {
      await updateAddress(currentEditId.value, data)
      ElMessage.success('地址修改成功')
    } else {
      await addAddress(data)
      ElMessage.success('地址添加成功')
    }

    dialogVisible.value = false
    await loadAddresses()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

const setDefault = async (id) => {
  try {
    await setDefaultAddress(id)
    ElMessage.success('已设为默认地址')
    await loadAddresses()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const confirmDelete = (address) => {
  ElMessageBox.confirm(
    `确定要删除该地址吗？${address.isDefault === 1 ? '(这是默认地址)' : ''}`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteAddress(address.id)
      ElMessage.success('删除成功')
      await loadAddresses()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

onMounted(() => {
  loadAddresses()
})
</script>

<style scoped>
.address-manager {
  padding: 20px;
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.address-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
}

.address-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 16px;
}

.address-card {
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  padding: 16px;
  transition: all 0.3s;
}

.address-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.address-card.is-default {
  border-color: var(--el-color-success);
  background-color: var(--el-color-success-light-9);
}

.address-content {
  margin-bottom: 12px;
}

.address-header-line {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.receiver-name {
  font-weight: 500;
  font-size: 16px;
}

.receiver-phone {
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

.address-detail {
  color: var(--el-text-color-regular);
  font-size: 14px;
  line-height: 1.6;
}

.address-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid var(--el-border-color-lighter);
}
</style>
