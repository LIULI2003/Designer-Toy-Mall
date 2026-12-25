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
          <el-button @click="handleSearch" class="search-btn">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button class="add-btn" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加商品
          </el-button>
        </div>
      </div>

      <div class="products-container glass-card" v-loading="loading">
        <div v-if="products.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><Document /></el-icon>
          <p>暂无商品数据</p>
          <el-button class="empty-add-btn" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加第一个商品
          </el-button>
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
                <el-button class="action-btn edit-btn" @click="handleEdit(product)" title="编辑">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button class="action-btn status-btn" :class="{ 'active': product.status === 1 || product.status === true, 'inactive': !(product.status === 1 || product.status === true) }" @click="handleToggleStatus(product, !(product.status === 1 || product.status === true))" :title="(product.status === 1 || product.status === true) ? '下架' : '上架'">
                  <el-icon><RefreshRight /></el-icon>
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
            :props="cascaderProps"
            clearable
            class="category-cascader"
            popper-class="category-popper"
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
          <div class="upload-container">
            <el-upload
              class="image-uploader"
              :show-file-list="false"
              :on-success="handleImageSuccess"
              :before-upload="beforeImageUpload"
              :action="uploadUrl"
            >
              <img v-if="form.mainImage" :src="form.mainImage" class="image" />
              <el-icon v-else class="image-uploader-icon"><Plus /></el-icon>
            </el-upload>
            <el-input v-model="form.mainImage" placeholder="或输入商品图片URL" class="url-input" />
          </div>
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
import { Search, Plus, Goods, Document, Edit, RefreshRight } from '@element-plus/icons-vue'
import request from '@/utils/request'

const uploadUrl = '/api/upload'

const cascaderProps = {
  value: 'id',
  label: 'name',
  children: 'children',
  expandTrigger: 'hover',
  emitPath: false
}

const loading = ref(false)
const submitting = ref(false)
const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(24)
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
    const res = await request({ url: '/admin/categories/tree', method: 'get' })
    categoryOptions.value = res.data || []
    console.log('分类数据:', categoryOptions.value)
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
  Object.assign(form, { id: null, name: '', categoryId: '', price: 0, originalPrice: 0, stock: 0, mainImage: '', description: '', brand: '', sellerId: null, status: true })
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
    status: row.status === 1 || row.status === '1' || row.status === true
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
        // 确保status是布尔类型
        data.status = data.status === 1 || data.status === '1' || data.status === true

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
      data: { productId: row.id, status: targetStatus }
    })
    ElMessage.success(targetStatus ? '商品已上架' : '商品已下架')
    loadProducts()
  } catch (e) {
    console.error(e)
  }
}

const handleImageSuccess = (response) => {
  if (response.code === 200) {
    if (typeof response.data === 'string') {
      form.mainImage = response.data
    } else if (response.data && response.data.url) {
      form.mainImage = response.data.url
    }
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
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

.upload-container {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.image-uploader {
  flex-shrink: 0;
}

.image-uploader :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.image-uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}

.image-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 148px;
  height: 148px;
  text-align: center;
  line-height: 148px;
}

.image {
  width: 148px;
  height: 148px;
  display: block;
  object-fit: cover;
}

.url-input {
  flex: 1;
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

.search-btn,
.add-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 24px;
  border-radius: 50px;
  font-size: 14px;
  font-weight: 600;
  border: 1px solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.search-btn {
  background: rgba(102, 126, 234, 0.25);
  color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.15), inset 0 0 20px rgba(255, 255, 255, 0.1);
}

.search-btn:hover {
  background: rgba(102, 126, 234, 0.4);
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.3), inset 0 0 20px rgba(255, 255, 255, 0.15);
  color: #ffffff;
}

.search-btn:active {
  transform: translateY(0);
  background: rgba(102, 126, 234, 0.5);
}

.add-btn {
  background: rgba(245, 87, 108, 0.25);
  color: #f5576c;
  box-shadow: 0 4px 15px rgba(245, 87, 108, 0.15), inset 0 0 20px rgba(255, 255, 255, 0.1);
}

.add-btn:hover {
  background: rgba(245, 87, 108, 0.4);
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(245, 87, 108, 0.3), inset 0 0 20px rgba(255, 255, 255, 0.15);
  color: #ffffff;
}

.add-btn:active {
  transform: translateY(0);
  background: rgba(245, 87, 108, 0.5);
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

.empty-add-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 12px 32px;
  border-radius: 50px;
  font-size: 15px;
  font-weight: 600;
  border: 1px solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  background: rgba(102, 126, 234, 0.25);
  color: #667eea;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.15), inset 0 0 20px rgba(255, 255, 255, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.empty-add-btn:hover {
  background: rgba(102, 126, 234, 0.4);
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.3), inset 0 0 20px rgba(255, 255, 255, 0.15);
  color: #ffffff;
}

.empty-add-btn:active {
  transform: translateY(0);
  background: rgba(102, 126, 234, 0.5);
}

.product-list {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 20px;
  padding: 4px;
}

.product-card {
  display: flex;
  flex-direction: column;
  background: #ffffff;
  border-radius: 16px;
  padding: 0;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  animation: fadeInUp 0.4s ease-out both;
  position: relative;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid rgba(0, 0, 0, 0.06);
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
  transform: translateY(-12px) scale(1.02);
  box-shadow: 0 24px 48px rgba(64, 158, 255, 0.2), 0 8px 16px rgba(0, 0, 0, 0.08);
  border-color: rgba(64, 158, 255, 0.3);
}

.product-card:hover .product-image img {
  transform: scale(1.12);
}

.product-card:hover .product-name {
  color: #409EFF;
}

.product-card:hover .product-price {
  transform: scale(1.08);
}

.product-image {
  width: 100%;
  height: 110px;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.product-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 12px;
}

.product-name {
  font-size: 14px;
  font-weight: 700;
  color: #1a1a1a;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
  transition: all 0.3s ease;
  letter-spacing: 0.3px;
  margin: 0;
}

.product-category {
  margin-bottom: 2px;
}

.category-tag {
  display: inline-block;
  padding: 2px 8px;
  background: rgba(64, 158, 255, 0.1);
  color: #409EFF;
  border-radius: 8px;
  font-size: 10px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.category-tag:hover {
  background: #409EFF;
  color: #fff;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.product-price {
  font-size: 18px;
  font-weight: 800;
  color: #f56c6c;
  transition: all 0.3s ease;
  font-family: 'Arial', sans-serif;
  display: flex;
  align-items: baseline;
  gap: 4px;
  margin: 0;
}

.product-price::before {
  content: '¥';
  font-size: 12px;
  font-weight: 600;
  color: #f56c6c;
}

.original-price {
  font-size: 11px;
  color: #b0b0b0;
  text-decoration: line-through;
  font-weight: 400;
}

.product-stats {
  display: flex;
  gap: 10px;
  font-size: 11px;
  color: #888;
  font-weight: 500;
  margin: 0;
}

.stock-value {
  transition: color 0.3s ease;
  display: flex;
  align-items: center;
}

.stock-value::before {
  content: '';
  display: inline-block;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #52c41a;
  margin-right: 3px;
}

.stock-value.low {
  color: #f56c6c;
  font-weight: 700;
}

.stock-value.low::before {
  background: #f56c6c;
}

.sales-value {
  display: flex;
  align-items: center;
}

.sales-value::before {
  content: '';
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #409EFF;
  margin-right: 4px;
}

.product-side {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 12px;
  border-top: 1px solid rgba(0, 0, 0, 0.04);
  gap: 10px;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 10px;
  font-size: 10px;
  font-weight: 700;
  transition: all 0.3s ease;
  letter-spacing: 0.3px;
}

.status-badge.active {
  background: #22c55e;
  color: #ffffff;
  box-shadow: 0 2px 8px rgba(34, 197, 94, 0.3);
}

.status-badge.active:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(34, 197, 94, 0.4);
}

.status-badge.inactive {
  background: #9ca3af;
  color: #ffffff;
}

.status-badge.inactive:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(156, 163, 175, 0.3);
}

.product-actions {
  display: flex;
  flex-direction: row;
  gap: 8px;
}

.action-btn {
  width: 30px;
  height: 30px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: 2px solid transparent;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

.action-btn .el-icon {
  font-size: 14px;
  transition: transform 0.3s ease;
}

.edit-btn {
  background: rgba(102, 126, 234, 0.3) !important;
  color: #667eea !important;
  border: 1px solid rgba(102, 126, 234, 0.3) !important;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2), inset 0 0 15px rgba(255, 255, 255, 0.1);
}

.edit-btn:hover {
  background: rgba(102, 126, 234, 0.5) !important;
  transform: translateY(-2px) scale(1.1);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.35);
  color: #ffffff !important;
}

.edit-btn:hover .el-icon {
  transform: rotate(-15deg) scale(1.2);
}

.status-btn {
  background: rgba(17, 153, 142, 0.3) !important;
  color: #11998e !important;
  border: 1px solid rgba(17, 153, 142, 0.3) !important;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  box-shadow: 0 2px 8px rgba(17, 153, 142, 0.2), inset 0 0 15px rgba(255, 255, 255, 0.1);
}

.status-btn:hover {
  background: rgba(17, 153, 142, 0.5) !important;
  transform: translateY(-2px) scale(1.1);
  box-shadow: 0 6px 20px rgba(17, 153, 142, 0.35);
  color: #ffffff !important;
}

.status-btn:hover .el-icon {
  transform: rotate(180deg) scale(1.2);
}

.status-btn.inactive {
  background: rgba(235, 51, 73, 0.3) !important;
  color: #eb3349 !important;
  border: 1px solid rgba(235, 51, 73, 0.3) !important;
  box-shadow: 0 2px 8px rgba(235, 51, 73, 0.2), inset 0 0 15px rgba(255, 255, 255, 0.1);
}

.status-btn.inactive:hover {
  background: rgba(235, 51, 73, 0.5) !important;
  box-shadow: 0 6px 20px rgba(235, 51, 73, 0.35);
  color: #ffffff !important;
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

<style>
/* 分类选择器样式 */
.category-cascader :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 0 0 1px var(--color-border) inset;
  background: var(--color-bg-secondary);
  transition: all var(--transition-fast);
  padding: 8px 16px;
}

.category-cascader :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--color-text-primary) inset;
}

.category-cascader :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--color-text-primary) inset, 0 0 0 4px rgba(102, 126, 234, 0.1);
  background: var(--color-bg-primary);
}

.category-cascader :deep(.el-input__inner) {
  color: var(--color-text-primary);
  font-weight: 500;
}

.category-cascader :deep(.el-input__inner::placeholder) {
  color: var(--color-text-tertiary);
  font-weight: 400;
}

/* 分类下拉弹出框样式 */
.category-popper {
  border-radius: 16px !important;
  border: none !important;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.12), 0 2px 10px rgba(0, 0, 0, 0.08) !important;
  overflow: hidden;
}

.category-popper .el-cascader-menu {
  border: none;
  background: var(--color-bg-primary);
  padding: 8px 0;
}

.category-popper .el-cascader-menu__wrap {
  max-height: 320px;
}

.category-popper .el-cascader-node {
  margin: 2px 8px;
  border-radius: 10px;
  padding: 10px 16px;
  transition: all var(--transition-fast);
  color: var(--color-text-secondary);
  font-weight: 500;
}

.category-popper .el-cascader-node:hover {
  background: var(--color-bg-secondary);
  color: var(--color-text-primary);
}

.category-popper .el-cascader-node.is-active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15) 0%, rgba(118, 75, 162, 0.12) 100%);
  color: var(--color-text-primary);
  font-weight: 600;
}

.category-popper .el-cascader-node__postfix {
  color: var(--color-text-tertiary);
  transition: all var(--transition-fast);
}

.category-popper .el-cascader-node:hover .el-cascader-node__postfix,
.category-popper .el-cascader-node.is-active .el-cascader-node__postfix {
  color: var(--color-text-primary);
  transform: translateX(3px);
}

.category-popper .el-cascader-menu:first-child {
  border-right: 1px solid var(--color-border);
}

.category-popper .el-scrollbar__thumb {
  background: rgba(0, 0, 0, 0.15);
  border-radius: 4px;
}

.category-popper .el-scrollbar__thumb:hover {
  background: rgba(0, 0, 0, 0.25);
}
</style>
