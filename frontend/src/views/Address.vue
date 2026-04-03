<template>
  <div class="address-page">
    <!-- Header -->
    <header class="header glass">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">Designer Toy Mall</span>
        </div>
        
        <button class="back-btn" @click="$router.go(-1)">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </button>
      </div>
    </header>

    <!-- Main Content -->
    <main class="main">
      <div class="container main-content">
        <div class="page-header">
          <h1 class="page-title">
            <el-icon><Location /></el-icon>
            收货地址
          </h1>
          <button class="btn btn-primary btn-sm" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增地址
          </button>
        </div>

        <!-- Address List -->
        <div class="address-list" v-if="addressList.length > 0">
          <div 
            v-for="address in addressList" 
            :key="address.id" 
            class="address-card glass-card"
            :class="{ 'default': address.isDefault === 1 }"
          >
            <div class="address-header">
              <div class="receiver-info">
                <span class="receiver-name">{{ address.receiverName }}</span>
                <span class="receiver-phone">{{ address.receiverPhone }}</span>
              </div>
              <div v-if="address.isDefault === 1" class="default-badge">默认</div>
            </div>

            <div class="address-detail">
              {{ address.province }}{{ address.city }}{{ address.district }}{{ address.township }}{{ address.detailAddress }}
            </div>

            <div class="address-actions">
              <button class="action-btn" @click="handleEdit(address)">
                <el-icon><Edit /></el-icon>
                编辑
              </button>
              <button class="action-btn delete" @click="handleDelete(address.id)">
                <el-icon><Delete /></el-icon>
                删除
              </button>
            </div>
          </div>
        </div>

        <!-- Empty State -->
        <div v-else class="empty-state glass-card">
          <el-icon class="empty-icon"><Location /></el-icon>
          <p>暂无收货地址</p>
          <button class="btn btn-primary" @click="handleAdd">添加地址</button>
        </div>
      </div>
    </main>

    <!-- Address Dialog -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="500px"
      class="address-dialog"
      :close-on-click-modal="false"
    >
      <el-form :model="addressForm" :rules="rules" ref="addressFormRef" label-width="80px">
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="addressForm.receiverName" placeholder="请输入收货人" />
        </el-form-item>
        <el-form-item label="手机号" prop="receiverPhone">
          <el-input v-model="addressForm.receiverPhone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="省市区" prop="province">
          <div class="region-selects">
            <el-select
              v-model="addressForm.province"
              placeholder="省份"
              filterable
              clearable
              @change="handleProvinceChange"
              class="region-select-item"
            >
              <el-option
                v-for="p in regionOptions"
                :key="p.value"
                :label="p.label"
                :value="p.label"
              />
            </el-select>
            <el-select
              v-model="addressForm.city"
              placeholder="城市"
              filterable
              clearable
              :disabled="!addressForm.province"
              @change="handleCityChange"
              class="region-select-item"
            >
              <el-option
                v-for="c in currentCities"
                :key="c.value"
                :label="c.label"
                :value="c.label"
              />
            </el-select>
            <el-select
              v-model="addressForm.district"
              placeholder="区县"
              filterable
              clearable
              :disabled="!addressForm.city"
              @change="handleDistrictChange"
              class="region-select-item"
            >
              <el-option
                v-for="d in currentDistricts"
                :key="d.value"
                :label="d.label"
                :value="d.label"
              />
            </el-select>
          </div>
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input v-model="addressForm.detailAddress" type="textarea" :rows="3" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="isDefault" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn btn-outline" @click="dialogVisible = false">取消</button>
          <button class="btn btn-primary" @click="handleSubmit">确定</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Location, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getAddressList, addAddress, updateAddress, deleteAddress } from '@/api/address'
import { pcaTextArr } from '@/utils/chinaRegions'

const addressList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增地址')
const isEdit = ref(false)
const isDefault = ref(false)
const addressFormRef = ref(null)

const addressForm = reactive({
  id: null,
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  township: '',
  detailAddress: ''
})

const regionOptions = pcaTextArr

const currentCities = computed(() => {
  const province = regionOptions.find(p => p.label === addressForm.province)
  return province?.children || []
})

const currentDistricts = computed(() => {
  const city = currentCities.value.find(c => c.label === addressForm.city)
  return city?.children || []
})

const handleProvinceChange = () => {
  addressForm.city = ''
  addressForm.district = ''
  addressForm.township = ''
}

const handleCityChange = () => {
  addressForm.district = ''
  addressForm.township = ''
}

const handleDistrictChange = () => {
  addressForm.township = ''
}

const rules = {
  receiverName: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  receiverPhone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  province: [{ required: true, message: '请选择省份', trigger: 'change' }],
  city: [{ required: true, message: '请选择城市', trigger: 'change' }],
  district: [{ required: true, message: '请选择区县', trigger: 'change' }],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

onMounted(async () => {
  await loadAddresses()
})

const loadAddresses = async () => {
  try {
    const res = await getAddressList()
    addressList.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增地址'
  Object.assign(addressForm, { id: null, receiverName: '', receiverPhone: '', province: '', city: '', district: '', township: '', detailAddress: '' })
  isDefault.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑地址'
  Object.assign(addressForm, { ...row })
  isDefault.value = row.isDefault === 1
  dialogVisible.value = true
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAddress(id)
    ElMessage.success('删除成功')
    await loadAddresses()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const handleSubmit = async () => {
  if (!addressFormRef.value) return

  await addressFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const data = {
          consignee: addressForm.receiverName,
          phone: addressForm.receiverPhone,
          province: addressForm.province,
          city: addressForm.city,
          district: addressForm.district,
          address: addressForm.detailAddress,
          isDefault: isDefault.value ? 1 : 0
        }
        if (isEdit.value) {
          await updateAddress(data)
          ElMessage.success('更新成功')
        } else {
          await addAddress(data)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        await loadAddresses()
      } catch (e) {
        console.error(e)
      }
    }
  })
}
</script>

<style scoped>
.address-page {
  min-height: 100vh;
  background: var(--color-bg-primary);
}

/* Header */
.header {
  position: fixed;
  top: 16px;
  left: 24px;
  right: 24px;
  z-index: 1000;
  border-radius: var(--radius-xl);
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 8px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 0 16px;
}

.logo-text {
  font-size: 26px;
  font-weight: 800;
  letter-spacing: -1px;
  color: var(--color-text-primary);
}

.logo-subtitle {
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 2px;
  text-transform: uppercase;
  color: var(--color-text-tertiary);
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.back-btn:hover {
  color: var(--color-text-primary);
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass);
}

/* Main */
.main {
  padding-top: 120px;
  padding-bottom: 60px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.page-title .el-icon {
  font-size: 28px;
  color: var(--color-text-secondary);
}

/* Address List */
.address-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.address-card {
  padding: 20px;
  transition: all var(--transition-fast);
  border: 1px solid transparent;
}

.address-card.default {
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass-hover);
}

.address-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.receiver-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.receiver-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.receiver-phone {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.default-badge {
  padding: 4px 12px;
  background: rgba(76, 175, 80, 0.15);
  color: #4caf50;
  font-size: 12px;
  font-weight: 600;
  border-radius: 20px;
}

.address-detail {
  font-size: 14px;
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin-bottom: 16px;
}

.address-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.action-btn:hover {
  color: var(--color-text-primary);
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass);
}

.action-btn.delete:hover {
  color: #ff4d4f;
  border-color: #ff4d4f;
  background: rgba(255, 77, 79, 0.1);
}

/* Empty State */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 40px;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  color: var(--color-text-tertiary);
  margin-bottom: 20px;
}

.empty-state p {
  font-size: 16px;
  color: var(--color-text-secondary);
  margin-bottom: 24px;
}

/* Dialog */
:deep(.address-dialog .el-dialog) {
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

:deep(.address-dialog .el-dialog__header) {
  border-bottom: 1px solid var(--color-border);
  padding: 20px 24px;
  margin: 0;
}

:deep(.address-dialog .el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 600;
}

:deep(.address-dialog .el-dialog__body) {
  padding: 24px;
}

::deep(.address-dialog .el-dialog__footer) {
  border-top: 1px solid var(--color-border);
  padding: 16px 24px;
}

.dialog-footer {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

:deep(.address-dialog .el-form-item__label) {
  color: var(--color-text-secondary);
}

:deep(.address-dialog .el-input__wrapper) {
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  box-shadow: none;
}

:deep(.address-dialog .el-input__inner) {
  color: var(--color-text-primary);
}

.region-selects {
  display: flex;
  gap: 8px;
  width: 100%;
}

.region-select-item {
  flex: 1;
}

.region-select-item :deep(.el-select__wrapper) {
  background-color: rgba(255, 255, 255, 0.7) !important;
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1), 0 1px 2px rgba(0, 0, 0, 0.05), inset 0 1px 0 rgba(255, 255, 255, 0.6) !important;
  border-radius: 12px !important;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
  min-height: 40px;
}

.region-select-item :deep(.el-select__wrapper:hover) {
  background-color: rgba(255, 255, 255, 0.85) !important;
  border-color: rgba(102, 126, 234, 0.3) !important;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.15), 0 1px 2px rgba(0, 0, 0, 0.05) !important;
  transform: translateY(-1px);
}

.region-select-item :deep(.el-select__wrapper.is-focused) {
  background-color: rgba(255, 255, 255, 0.9) !important;
  border-color: #667eea !important;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.2), 0 4px 16px rgba(102, 126, 234, 0.15) !important;
}

.region-select-item :deep(.el-select-dropdown) {
  background-color: rgba(255, 255, 255, 0.85) !important;
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.5) !important;
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.15), 0 4px 12px rgba(0, 0, 0, 0.1) !important;
  border-radius: 16px !important;
  overflow: hidden;
  padding: 8px;
  margin-top: 4px;
}

.region-select-item :deep(.el-select-dropdown__item) {
  border-radius: 10px !important;
  margin: 2px 4px;
  padding: 10px 14px !important;
  transition: all 0.2s ease;
  color: rgba(0, 0, 0, 0.7);
}

.region-select-item :deep(.el-select-dropdown__item:hover) {
  background-color: rgba(255, 255, 255, 0.6) !important;
  backdrop-filter: blur(12px);
  color: #000 !important;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08) !important;
  transform: translateY(-1px);
}

.region-select-item :deep(.el-select-dropdown__item.is-selected) {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15) 0%, rgba(118, 75, 162, 0.15) 100%) !important;
  color: #667eea !important;
  font-weight: 600;
}

.region-select-item :deep(.el-scrollbar__thumb) {
  background: rgba(102, 126, 234, 0.3);
  border-radius: 4px;
  transition: background-color 0.2s ease;
}

.region-select-item :deep(.el-scrollbar__thumb:hover) {
  background: #667eea;
}

.region-select-item :deep(.el-select__placeholder) {
  text-align: center;
  color: rgba(0, 0, 0, 0.5);
}

:deep(.address-dialog .el-textarea__inner) {
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  color: var(--color-text-primary);
}

/* Buttons */
.btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 24px;
  font-size: 14px;
  font-weight: 600;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
  outline: none;
}

.btn-sm {
  padding: 8px 16px;
  font-size: 13px;
}

.btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.btn-primary:hover {
  background: var(--color-accent-hover);
  box-shadow: 0 4px 20px rgba(255, 255, 255, 0.2);
}

.btn-outline {
  background: transparent;
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
}

.btn-outline:hover {
  color: var(--color-text-primary);
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass);
}

/* Responsive */
@media (max-width: 992px) {
  .header {
    left: 16px;
    right: 16px;
  }
}

@media (max-width: 576px) {
  .header {
    left: 12px;
    right: 12px;
  }
  
  .header-content {
    height: 56px;
  }
  
  .logo-subtitle {
    display: none;
  }
  
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .address-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
