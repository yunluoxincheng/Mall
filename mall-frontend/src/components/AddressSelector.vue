<template>
  <div class="address-selector">
    <div class="selector-header">
      <el-radio-group v-model="selectedMode" @change="handleModeChange">
        <el-radio label="saved">选择已保存地址</el-radio>
        <el-radio label="manual">手动输入地址</el-radio>
      </el-radio-group>
    </div>

    <!-- 已保存地址列表 -->
    <div v-if="selectedMode === 'saved'" class="saved-addresses">
      <el-empty v-if="addresses.length === 0" description="暂无收货地址" :image-size="100">
        <el-button type="primary" @click="switchToManual">手动输入地址</el-button>
      </el-empty>

      <el-radio-group v-else v-model="selectedAddressId" class="address-list">
        <div
          v-for="address in addresses"
          :key="address.id"
          class="address-option"
          :class="{ 'is-selected': selectedAddressId === address.id, 'is-default': address.isDefault === 1 }"
        >
          <el-radio :label="address.id" class="address-radio">
            <div class="address-info">
              <div class="address-line">
                <span class="receiver-name">{{ address.receiverName }}</span>
                <span class="receiver-phone">{{ address.receiverPhone }}</span>
                <el-tag v-if="address.isDefault === 1" type="success" size="small">默认</el-tag>
              </div>
              <div class="address-text">{{ formatAddress(address) }}</div>
            </div>
          </el-radio>
        </div>
      </el-radio-group>
    </div>

    <!-- 手动输入表单 -->
    <div v-else class="manual-input">
      <el-form :model="manualForm" :rules="rules" ref="manualFormRef" label-width="100px">
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="manualForm.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="receiverPhone">
          <el-input v-model="manualForm.receiverPhone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="收货地址" prop="detailAddress">
          <el-input
            v-model="manualForm.detailAddress"
            type="textarea"
            :rows="3"
            placeholder="请输入详细地址（街道、门牌号等）"
          />
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { getAddressList } from '../api/manager'

const props = defineProps({
  modelValue: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update:modelValue'])

const selectedMode = ref('saved')
const addresses = ref([])
const selectedAddressId = ref(null)
const manualFormRef = ref(null)

const manualForm = reactive({
  receiverName: '',
  receiverPhone: '',
  detailAddress: ''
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

// 加载地址列表
const loadAddresses = async () => {
  try {
    const res = await getAddressList()
    if (res.data && res.data.success) {
      addresses.value = res.data.data || []
      // 默认选中第一个地址或默认地址
      if (addresses.value.length > 0) {
        const defaultAddr = addresses.value.find(a => a.isDefault === 1)
        selectedAddressId.value = defaultAddr?.id || addresses.value[0].id
      }
    }
  } catch (error) {
    console.error('加载地址列表失败:', error)
  }
}

// 格式化地址
const formatAddress = (address) => {
  const parts = []
  if (address.province) parts.push(address.province)
  if (address.city && address.city !== address.province) parts.push(address.city)
  if (address.district) parts.push(address.district)
  parts.push(address.detailAddress)
  return parts.join(' ')
}

// 切换模式
const switchToManual = () => {
  selectedMode.value = 'manual'
}

const handleModeChange = () => {
  if (selectedMode.value === 'saved' && addresses.value.length === 0) {
    switchToManual()
  }
}

// 获取当前选中的地址数据
const getSelectedAddress = () => {
  if (selectedMode.value === 'manual') {
    return {
      mode: 'manual',
      receiverName: manualForm.receiverName,
      receiverPhone: manualForm.receiverPhone,
      receiverAddress: manualForm.detailAddress
    }
  } else {
    const address = addresses.value.find(a => a.id === selectedAddressId.value)
    if (address) {
      return {
        mode: 'saved',
        addressId: address.id,
        receiverName: address.receiverName,
        receiverPhone: address.receiverPhone,
        receiverAddress: formatAddress(address)
      }
    }
  }
  return null
}

// 验证表单
const validate = async () => {
  if (selectedMode.value === 'manual') {
    await manualFormRef.value?.validate()
  } else if (addresses.value.length === 0) {
    throw new Error('请选择或输入收货地址')
  }
  return true
}

// 监听选中地址变化，通知父组件
watch([selectedAddressId, selectedMode, manualForm], () => {
  emit('update:modelValue', getSelectedAddress())
}, { deep: true })

onMounted(() => {
  loadAddresses()
})

// 暴露方法给父组件
defineExpose({
  getSelectedAddress,
  validate
})
</script>

<style scoped>
.address-selector {
  padding: 20px;
  background: #f9f9f9;
  border-radius: 8px;
}

.selector-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.saved-addresses {
  min-height: 100px;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
}

.address-option {
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  padding: 16px;
  transition: all 0.3s;
  background: white;
}

.address-option:hover {
  border-color: var(--el-color-primary);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.address-option.is-selected {
  border-color: var(--el-color-primary);
  background-color: var(--el-color-primary-light-9);
}

.address-option.is-default {
  border-color: var(--el-color-success);
}

.address-option.is-default.is-selected {
  background-color: var(--el-color-success-light-9);
}

.address-radio {
  width: 100%;
}

.address-radio :deep(.el-radio__label) {
  width: 100%;
  padding-left: 8px;
}

.address-info {
  width: 100%;
}

.address-line {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.receiver-name {
  font-weight: 500;
  font-size: 16px;
  color: var(--el-text-color-primary);
}

.receiver-phone {
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

.address-text {
  color: var(--el-text-color-regular);
  font-size: 14px;
  line-height: 1.6;
}

.manual-input {
  background: white;
  padding: 20px;
  border-radius: 8px;
}
</style>
