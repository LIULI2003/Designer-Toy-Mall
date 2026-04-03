<template>
  <div class="product-management">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><Goods /></el-icon>
        商品管理
      </h1>
      <p class="page-subtitle">共 {{ total }} 件商品</p>
    </div>

    <div class="main-content">
      <div class="filter-section glass-card">
        <div class="search-bar-wrapper">
          <el-input
            v-model="keyword"
            placeholder="搜索商品名称..."
            :prefix-icon="Search"
            clearable
            @keyup.enter="handleSearch"
            class="search-input"
          />
          <el-button type="primary" @click="handleSearch" class="search-btn">搜索</el-button>
          <el-button type="primary" class="add-btn" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加商品
          </el-button>
        </div>
      </div>

      <div class="products-container glass-card" v-loading="loading">
        <div v-if="products.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><Document /></el-icon>
          <p>暂无商品数据</p>
          <el-button type="primary" @click="handleAdd">添加第一个商品</el-button>
        </div>

        <div v-else class="product-list">
          <div
            v-for="(product, index) in products"
            :key="product.id"
            class="product-card"
            :style="{ animationDelay: `${index * 0.05}s` }"
          >
            <div class="product-image">
              <img :src="product.mainImage || product.image" :alt="product.name" />
            </div>
            <div class="product-info">
              <div class="product-name">{{ product.name }}</div>
              <div class="product-category">
                <span class="category-tag">{{ product.categoryName || '-' }}</span>
              </div>
              <div class="product-price">
                <span>¥{{ product.price }}</span>
                <span class="original-price" v-if="product.originalPrice && product.originalPrice > product.price">
                  ¥{{ product.originalPrice }}
                </span>
              </div>
              <div class="product-stats">
                <span class="stock-value" :class="product.stock < 10 ? 'low' : ''">库存: {{ product.stock }}</span>
                <span class="sales-value">销量: {{ product.sales_count || 0 }}</span>
              </div>
            </div>
            <div class="product-side">
              <div class="status-badge" :class="product.status === 1 || product.status === true ? 'active' : 'inactive'">
                {{ product.status === 1 || product.status === true ? '已上架' : '已下架' }}
              </div>
              <div class="product-actions">
                <el-button type="primary" link @click="handleEdit(product)">
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-button
                  :type="product.status === 1 || product.status === true ? 'warning' : 'success'"
                  link
                  @click="handleToggleStatus(product, !(product.status === 1 || product.status === true))"
                >
                  {{ product.status === 1 || product.status === true ? '下架' : '上架' }}
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="pagination-wrapper" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadProducts"
            @current-change="loadProducts"
          />
        </div>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑商品' : '添加商品'"
      width="600px"
      destroy-on-close
      class="product-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="product-form">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-cascader
            v-model="form.categoryId"
            :options="categoryOptions"
            placeholder="请选择分类"
            :props="{ expandTrigger: 'hover' }"
          />
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input v-model.number="form.price" placeholder="请输入商品价格" type="number" />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input v-model.number="form.originalPrice" placeholder="请输入原价" type="number" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input v-model.number="form.stock" placeholder="请输入库存" type="number" />
        </el-form-item>
        <el-form-item label="商品图片" prop="mainImage">
          <el-input v-model="form.mainImage" placeholder="请输入商品图片URL" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input v-model="form.description" placeholder="请输入商品描述" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="品牌" prop="brand">
          <el-input v-model="form.brand" placeholder="请输入品牌" />
        </el-form-item>
        <el-form-item label="商家" prop="sellerId">
          <el-select v-model="form.sellerId" placeholder="请选择商家" clearable>
            <el-option
              v-for="seller in sellerOptions"
              :key="seller.id"
              :label="seller.sellerName + ' (' + seller.brandName + ')'"
              :value="seller.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Plus, Goods, Document, Edit } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)
const keyword = ref('')
const categoryOptions = ref([])
const sellerOptions = ref([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  categoryId: '',
  price: 0,
  originalPrice: 0,
  stock: 0,
  mainImage: '',
  description: '',
  brand: '',
  sellerId: null,
  status: '1'
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  mainImage: [{ required: true, message: '请输入商品图片', trigger: 'blur' }]
}

const loadProducts = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/admin/products',
      method: 'get',
      params: {
        page: pageNum.value,
        size: pageSize.value,
        keyword: keyword.value
      }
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

const loadSellers = async () => {
  try {
    const res = await request({ url: '/admin/sellers', method: 'get', params: { size: 100 } })
    sellerOptions.value = res.data.records || []
  } catch (e) {
    console.error(e)
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadProducts()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', categoryId: '', price: 0, originalPrice: 0, stock: 0, mainImage: '', description: '', brand: '', sellerId: null, status: '1' })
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
    mainImage: row.mainImage || row.image,
    description: row.description,
    brand: row.brand,
    sellerId: row.sellerId,
    status: row.status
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
          await request({ url: `/admin/products/${data.id}`, method: 'put', data })
          ElMessage.success('修改成功')
        } else {
          await request({ url: '/admin/products', method: 'post', data })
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
      url: '/admin/products/status',
      method: 'put',
      data: { productId: row.id, status: targetStatus ? 1 : 0 }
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
  loadSellers()
})
</script>

<style scoped>
.product-management {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 20px 0;
}

.page-header {
  margin-bottom: 8px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.page-title .el-icon {
  font-size: 32px;
  color: var(--color-text-secondary);
}

.page-subtitle {
  margin: 0;
  font-size: 14px;
  color: var(--color-text-tertiary);
}

.main-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-section {
  padding: 20px;
  border-radius: 16px;
  border: 1px solid var(--color-border);
}

.search-bar-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  flex: 1;
  max-width: 400px;
}

.add-btn {
  background: var(--color-text-primary);
  border-color: var(--color-text-primary);
}

.products-container {
  padding: 20px;
  border-radius: 16px;
  border: 1px solid var(--color-border);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: var(--color-text-tertiary);
  gap: 16px;
}

.empty-icon {
  font-size: 48px;
  opacity: 0.5;
}

.empty-state p {
  margin: 0;
  font-size: 15px;
}

.product-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.product-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  background: var(--color-bg-secondary);
  border-radius: 12px;
  padding: 16px;
  transition: all var(--transition-fast);
  border: 1px solid var(--color-border);
  animation: fadeInUp 0.4s ease-out both;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.product-card:hover {
  border-color: var(--color-text-tertiary);
  transform: translateY(-2px);
  background: var(--color-bg-glass);
}

.product-image {
  width: 100%;
  height: 120px;
  border-radius: 12px;
  overflow: hidden;
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.product-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-category {
  margin-bottom: 2px;
}

.category-tag {
  display: inline-block;
  padding: 2px 8px;
  background: rgba(78, 205, 196, 0.1);
  color: #4ECDC4;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 500;
}

.product-price {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.original-price {
  font-size: 12px;
  color: var(--color-text-tertiary);
  text-decoration: line-through;
  margin-left: 6px;
}

.product-stats {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.stock-value.low {
  color: #ff6b6b;
}

.product-side {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding-top: 12px;
  border-top: 1px solid var(--color-border);
  gap: 8px;
}

.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.status-badge.active {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.status-badge.inactive {
  background: rgba(153, 153, 153, 0.1);
  color: #999;
}

.product-actions {
  display: flex;
  gap: 8px;
}

.product-actions .el-button {
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 13px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 20px;
  margin-top: 20px;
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

.product-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  background: var(--color-bg-primary);
}

.product-dialog :deep(.el-dialog__header) {
  background: var(--color-bg-secondary);
  padding: 18px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.product-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 600;
  font-size: 16px;
}

.product-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
}

.product-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--color-text-primary);
}

.product-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.product-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--color-text-secondary);
}

@media (max-width: 1600px) {
  .product-list {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 1400px) {
  .product-list {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1024px) {
  .product-list {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .product-list {
    grid-template-columns: 1fr;
  }
}
</style>
