<template>
  <div class="product-management">
    <!-- Page Header -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-icon">
          <el-icon><Goods /></el-icon>
        </div>
        <div class="header-text">
          <h2>商品管理</h2>
          <p>共 {{ total }} 件商品</p>
        </div>
      </div>
      <div class="header-stats">
        <div class="stat-item">
          <span class="stat-num">{{ activeProducts }}</span>
          <span class="stat-label">已上架</span>
        </div>
        <div class="stat-item">
          <span class="stat-num">{{ inactiveProducts }}</span>
          <span class="stat-label">已下架</span>
        </div>
        <div class="stat-item warning" v-if="lowStockCount > 0">
          <span class="stat-num">{{ lowStockCount }}</span>
          <span class="stat-label">库存预警</span>
        </div>
      </div>
      <el-button type="primary" class="add-btn" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        <span>添加商品</span>
      </el-button>
    </div>

    <!-- Main Content -->
    <div class="main-card glass-card">
      <!-- Search & Filter Bar -->
      <div class="toolbar">
        <div class="search-section">
          <el-input
            v-model="keyword"
            placeholder="搜索商品名称、品牌..."
            clearable
            @keyup.enter="handleSearch"
            class="search-input"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="statusFilter" placeholder="全部状态" clearable class="filter-select">
            <el-option label="已上架" :value="1" />
            <el-option label="已下架" :value="0" />
          </el-select>
          <el-select v-model="stockFilter" placeholder="库存状态" clearable class="filter-select">
            <el-option label="库存充足" :value="'normal'" />
            <el-option label="库存紧张" :value="'low'" />
          </el-select>
          <el-button type="primary" @click="handleSearch" class="search-btn">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
        <div class="action-section">
          <el-button text @click="clearFilters">
            <el-icon><RefreshRight /></el-icon>
            重置筛选
          </el-button>
        </div>
      </div>

      <!-- Loading State -->
      <div v-if="loading" class="loading-state">
        <el-icon class="loading-icon"><Loading /></el-icon>
        <span>加载中...</span>
      </div>

      <!-- Product Grid -->
      <div v-else class="product-grid">
        <div
          v-for="product in products"
          :key="product.id"
          :class="['product-card', { 
            'low-stock': product.stock < 10,
            'inactive': !(product.status === 1 || product.status === true)
          }]"
        >
          <!-- Product Image -->
          <div class="product-image-wrapper">
            <img :src="product.mainImage || product.image" :alt="product.name" class="product-image" />
            <div class="image-overlay">
              <el-button type="primary" circle @click="handleEdit(product)">
                <el-icon><Edit /></el-icon>
              </el-button>
            </div>
            <!-- Status Badge -->
            <div :class="['status-badge', product.status === 1 || product.status === true ? 'active' : 'inactive']">
              {{ product.status === 1 || product.status === true ? '上架中' : '已下架' }}
            </div>
            <!-- Stock Warning -->
            <div v-if="product.stock < 10" class="stock-warning">
              <el-icon><Warning /></el-icon>
              库存紧张
            </div>
          </div>

          <!-- Product Info -->
          <div class="product-info">
            <div class="product-header">
              <h3 class="product-name" :title="product.name">{{ product.name }}</h3>
              <span class="product-brand" v-if="product.brand">{{ product.brand }}</span>
            </div>

            <div class="product-price">
              <span class="current-price">¥{{ product.price }}</span>
              <span class="original-price" v-if="product.originalPrice && product.originalPrice > product.price">
                ¥{{ product.originalPrice }}
              </span>
            </div>

            <div class="product-stats">
              <div class="stat-box">
                <span class="stat-label">库存</span>
                <span class="stat-value" :class="{ 'warning': product.stock < 10 }">{{ product.stock }}</span>
              </div>
              <div class="stat-box">
                <span class="stat-label">销量</span>
                <span class="stat-value">{{ product.salesCount || 0 }}</span>
              </div>
            </div>

            <!-- Actions -->
            <div class="product-actions">
              <el-button 
                :type="product.status === 1 || product.status === true ? 'warning' : 'success'"
                size="small"
                @click="handleToggleStatus(product, !(product.status === 1 || product.status === true))"
              >
                <el-icon v-if="product.status === 1 || product.status === true"><Hide /></el-icon>
                <el-icon v-else><View /></el-icon>
                {{ product.status === 1 || product.status === true ? '下架' : '上架' }}
              </el-button>
              <el-button type="primary" size="small" @click="handleEdit(product)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
            </div>
          </div>
        </div>

        <!-- Empty State -->
        <div v-if="products.length === 0" class="empty-state">
          <div class="empty-icon">
            <el-icon><Goods /></el-icon>
          </div>
          <p>暂无商品数据</p>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加第一个商品
          </el-button>
        </div>
      </div>

      <!-- Pagination -->
      <div class="pagination-wrapper" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[12, 24, 48]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadProducts"
          @current-change="loadProducts"
        />
      </div>
    </div>

    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑商品' : '添加商品'"
      width="650px"
      destroy-on-close
      class="product-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="product-form">
        <div class="form-row">
          <el-form-item label="商品名称" prop="name" class="form-item-full">
            <el-input v-model="form.name" placeholder="请输入商品名称" maxlength="50" show-word-limit />
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item label="商品分类" prop="categoryId">
            <el-cascader
              v-model="form.categoryId"
              :options="categoryOptions"
              placeholder="请选择分类"
              :props="{ expandTrigger: 'hover', value: 'id', label: 'name' }"
              class="full-width"
            />
          </el-form-item>
          <el-form-item label="品牌" prop="brand">
            <el-input v-model="form.brand" placeholder="请输入品牌" />
          </el-form-item>
        </div>

        <div class="form-row">
          <el-form-item label="售价" prop="price">
            <el-input-number v-model="form.price" :min="0" :precision="2" placeholder="请输入售价" class="full-width" />
          </el-form-item>
          <el-form-item label="原价" prop="originalPrice">
            <el-input-number v-model="form.originalPrice" :min="0" :precision="2" placeholder="请输入原价" class="full-width" />
          </el-form-item>
          <el-form-item label="库存" prop="stock">
            <el-input-number v-model="form.stock" :min="0" :precision="0" placeholder="请输入库存" class="full-width" />
          </el-form-item>
        </div>

        <el-form-item label="商品图片" prop="image">
          <div class="image-upload-wrapper">
            <el-input v-model="form.image" placeholder="请输入商品图片URL" class="image-input" />
            <div v-if="form.image" class="image-preview">
              <img :src="form.image" alt="预览" />
            </div>
          </div>
        </el-form-item>

        <el-form-item label="商品描述" prop="description">
          <el-input 
            v-model="form.description" 
            placeholder="请输入商品描述" 
            type="textarea" 
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            <el-icon><Check /></el-icon>
            确定
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Search, 
  Loading, 
  Edit, 
  Warning, 
  Plus, 
  Goods,
  View,
  Hide,
  Check,
  RefreshRight
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const keyword = ref('')
const statusFilter = ref(null)
const stockFilter = ref(null)
const categoryOptions = ref([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  categoryId: null,
  price: 0,
  originalPrice: 0,
  stock: 0,
  image: '',
  description: '',
  brand: ''
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  image: [{ required: true, message: '请输入商品图片', trigger: 'blur' }]
}

// Statistics
const activeProducts = computed(() => products.value.filter(p => p.status === 1 || p.status === true).length)
const inactiveProducts = computed(() => products.value.filter(p => !(p.status === 1 || p.status === true)).length)
const lowStockCount = computed(() => products.value.filter(p => p.stock < 10).length)

const loadProducts = async () => {
  loading.value = true
  try {
    const params = {
      page: pageNum.value,
      size: pageSize.value,
      keyword: keyword.value,
      status: statusFilter.value
    }
    if (stockFilter.value === 'low') {
      params.lowStock = true
    }
    
    const res = await request({
      url: '/seller/products',
      method: 'get',
      params
    })
    products.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    const res = await request({ url: '/admin/categories', method: 'get' })
    categoryOptions.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadProducts()
}

const clearFilters = () => {
  keyword.value = ''
  statusFilter.value = null
  stockFilter.value = null
  pageNum.value = 1
  loadProducts()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { 
    id: null, 
    name: '', 
    categoryId: null, 
    price: 0, 
    originalPrice: 0, 
    stock: 0, 
    image: '', 
    description: '', 
    brand: '' 
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    categoryId: row.categoryId,
    price: row.price,
    originalPrice: row.originalPrice,
    stock: row.stock,
    image: row.mainImage || row.image,
    description: row.description,
    brand: row.brand
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const data = { ...form }
        if (Array.isArray(data.categoryId)) {
          data.categoryId = data.categoryId[data.categoryId.length - 1]
        }

        if (isEdit.value) {
          await request({ url: `/seller/products/${data.id}`, method: 'put', data })
          ElMessage.success('修改成功')
        } else {
          await request({ url: '/seller/products', method: 'post', data })
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadProducts()
      } catch (e) {
        console.error(e)
        ElMessage.error('操作失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleToggleStatus = async (row, targetStatus) => {
  try {
    await request({
      url: `/seller/products/${row.id}/status`,
      method: 'put',
      data: { status: targetStatus ? 1 : 0 }
    })
    ElMessage.success(targetStatus ? '商品已上架' : '商品已下架')
    loadProducts()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadProducts()
  loadCategories()
})
</script>

<style scoped>
.product-management {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 20px 0;
}

/* Page Header */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 28px;
  background: linear-gradient(135deg, var(--color-bg-glass) 0%, var(--color-bg-secondary) 100%);
  border-radius: 20px;
  border: 1px solid var(--color-border);
  backdrop-filter: blur(20px);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-icon {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #666 100%);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-icon .el-icon {
  font-size: 28px;
  color: var(--color-bg-primary);
}

.header-text h2 {
  margin: 0;
  font-size: 26px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.header-text p {
  margin: 4px 0 0;
  font-size: 14px;
  color: var(--color-text-tertiary);
}

.header-stats {
  display: flex;
  gap: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: var(--color-bg-glass);
  padding: 12px 20px;
  border-radius: 12px;
  min-width: 80px;
  border: 1px solid var(--color-border);
  transition: all var(--transition-fast);
}

.stat-item:hover {
  background: var(--color-bg-glass-hover);
  transform: translateY(-2px);
}

.stat-item.warning {
  background: rgba(239, 68, 68, 0.1);
  border-color: rgba(239, 68, 68, 0.3);
}

.stat-num {
  font-size: 24px;
  font-weight: 800;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-top: 2px;
}

.add-btn {
  background: var(--color-text-primary);
  border: none;
  color: var(--color-bg-primary);
  padding: 12px 24px;
  border-radius: 12px;
  font-weight: 600;
  font-size: 14px;
  transition: all var(--transition-fast);
}

.add-btn:hover {
  background: var(--color-accent-hover);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.add-btn .el-icon {
  margin-right: 6px;
}

/* Main Card */
.main-card {
  padding: 24px;
}

/* Toolbar */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--color-border);
}

.search-section {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  width: 280px;
}

.search-input :deep(.el-input__wrapper) {
  background: var(--color-bg-secondary);
  border-radius: 20px;
  border: 1px solid var(--color-border);
  box-shadow: none;
  transition: all var(--transition-fast);
}

.search-input :deep(.el-input__wrapper:hover),
.search-input :deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-text-primary);
  background: var(--color-bg-glass);
}

.filter-select {
  width: 140px;
}

.filter-select :deep(.el-input__wrapper) {
  background: var(--color-bg-secondary);
  border-radius: 20px;
  border: 1px solid var(--color-border);
  box-shadow: none;
}

.filter-select :deep(.el-input__wrapper:hover),
.filter-select :deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-text-primary);
}

.search-btn {
  background: var(--color-text-primary);
  border: none;
  color: var(--color-bg-primary);
  padding: 10px 20px;
  border-radius: 20px;
  font-weight: 500;
  transition: all var(--transition-fast);
}

.search-btn:hover {
  background: var(--color-accent-hover);
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.action-section {
  display: flex;
  gap: 8px;
}

/* Loading State */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: var(--color-text-tertiary);
  gap: 16px;
}

.loading-icon {
  font-size: 48px;
  animation: spin 1s linear infinite;
  color: var(--color-text-secondary);
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* Product Grid */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}

.product-card {
  background: var(--color-bg-secondary);
  border-radius: 16px;
  overflow: hidden;
  transition: all var(--transition-fast);
  border: 1px solid var(--color-border);
  animation: fadeInUp 0.4s ease-out both;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-text-tertiary);
  background: var(--color-bg-glass);
}

.product-card.inactive {
  opacity: 0.7;
}

.product-card.inactive .product-image {
  filter: grayscale(0.5);
}

/* Product Image */
.product-image-wrapper {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  background: var(--color-bg-primary);
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.product-card:hover .product-image {
  transform: scale(1.08);
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.product-card:hover .image-overlay {
  opacity: 1;
}

.status-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 600;
  backdrop-filter: blur(10px);
}

.status-badge.active {
  background: rgba(34, 197, 94, 0.9);
  color: #fff;
}

.status-badge.inactive {
  background: rgba(153, 153, 153, 0.9);
  color: #fff;
}

.stock-warning {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: rgba(239, 68, 68, 0.9);
  color: #fff;
  font-size: 11px;
  font-weight: 600;
  border-radius: 20px;
  backdrop-filter: blur(10px);
}

/* Product Info */
.product-info {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.product-header {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.product-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin: 0;
}

.product-brand {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.current-price {
  font-size: 20px;
  font-weight: 800;
  color: var(--color-text-primary);
}

.original-price {
  font-size: 13px;
  color: var(--color-text-tertiary);
  text-decoration: line-through;
}

.product-stats {
  display: flex;
  gap: 12px;
  padding: 10px;
  background: var(--color-bg-primary);
  border-radius: 10px;
  border: 1px solid var(--color-border);
}

.stat-box {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1;
  text-align: center;
}

.stat-box .stat-label {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.stat-box .stat-value {
  font-size: 15px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.stat-box .stat-value.warning {
  color: #ef4444;
}

.product-actions {
  display: flex;
  gap: 8px;
}

.product-actions .el-button {
  flex: 1;
  padding: 8px 10px;
  font-size: 13px;
  border-radius: 10px;
}

/* Empty State */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: var(--color-text-tertiary);
  gap: 20px;
  grid-column: 1 / -1;
}

.empty-icon {
  width: 100px;
  height: 100px;
  background: var(--color-bg-secondary);
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid var(--color-border);
}

.empty-icon .el-icon {
  font-size: 48px;
  color: var(--color-text-tertiary);
}

.empty-state p {
  margin: 0;
  font-size: 16px;
  color: var(--color-text-secondary);
}

/* Pagination */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 24px;
  margin-top: 24px;
  border-top: 1px solid var(--color-border);
}

.pagination-wrapper :deep(.el-pagination) {
  --el-pagination-button-color: var(--color-text-secondary);
  --el-pagination-button-bg-color: var(--color-bg-secondary);
  --el-pagination-button-border-color: var(--color-border);
}

.pagination-wrapper :deep(.el-pagination.is-background .el-pager li:not(.is-active):hover) {
  color: var(--color-text-primary);
}

.pagination-wrapper :deep(.el-pagination.is-background .el-pager li.is-active) {
  background: var(--color-text-primary);
}

/* Dialog */
.product-dialog :deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
  background: var(--color-bg-primary);
}

.product-dialog :deep(.el-dialog__header) {
  background: var(--color-bg-secondary);
  padding: 20px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.product-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 700;
  font-size: 18px;
}

.product-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
}

.product-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--color-text-primary);
}

.product-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.product-dialog :deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

/* Form */
.product-form .form-row {
  display: flex;
  gap: 16px;
}

.product-form .form-row .el-form-item {
  flex: 1;
}

.product-form .form-item-full {
  width: 100%;
}

.product-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: var(--color-text-secondary);
}

.full-width {
  width: 100%;
}

.image-upload-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.image-preview {
  width: 140px;
  height: 140px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid var(--color-border);
  background: var(--color-bg-secondary);
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* Responsive */
@media (max-width: 1200px) {
  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .header-stats {
    order: 3;
  }

  .toolbar {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }

  .search-section {
    flex-wrap: wrap;
  }

  .search-input,
  .filter-select {
    width: 100%;
  }

  .product-grid {
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
    gap: 12px;
  }

  .product-form .form-row {
    flex-direction: column;
    gap: 0;
  }
}
</style>
