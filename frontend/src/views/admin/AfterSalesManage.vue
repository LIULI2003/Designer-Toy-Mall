<template>
  <div class="after-sales-management">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><Tickets /></el-icon>
        售后管理
      </h1>
      <p class="page-subtitle">共 {{ total }} 条售后记录</p>
    </div>

    <div class="main-content">
      <div class="filter-section glass-card">
        <div class="search-bar-wrapper">
          <div class="filter-tabs">
            <div
              v-for="tab in tabs"
              :key="tab.value"
              :class="['filter-tab', { active: activeTab === tab.value }]"
              @click="activeTab = tab.value; loadAfterSales()"
            >
              {{ tab.label }}
              <span v-if="tab.count > 0" class="tab-count">{{ tab.count }}</span>
            </div>
          </div>
          <el-input
            v-model="keyword"
            placeholder="搜索订单号或用户..."
            :prefix-icon="Search"
            clearable
            style="width: 300px; margin-left: 16px;"
            @keyup.enter="handleSearch"
          />
          <el-button type="primary" @click="handleSearch" class="search-btn">搜索</el-button>
        </div>
      </div>

      <div class="after-sales-container glass-card" v-loading="loading">
        <div v-if="afterSalesList.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><Tickets /></el-icon>
          <p>暂无售后记录</p>
        </div>

        <div v-else class="after-sales-list">
          <div
            v-for="(item, index) in afterSalesList"
            :key="item.id"
            class="after-sales-item"
            :style="{ animationDelay: `${index * 0.05}s` }"
          >
            <div class="item-image-section">
              <div class="product-images">
                <div class="product-img">
                  <img :src="item.productImage || '/images/default-product.png'" :alt="item.productName" />
                </div>
              </div>
            </div>
            <div class="item-content">
              <div class="item-header">
                <span class="order-no">{{ item.afterSalesNo }}</span>
                <span class="order-time">{{ formatTime(item.createdAt) }}</span>
              </div>
              <div class="product-name">
                {{ item.productName }}
              </div>
              <div class="item-tags">
                <span :class="['status-tag', item.status?.toLowerCase()]">
                  {{ getStatusText(item.status) }}
                </span>
                <span class="service-type-tag" :class="getTypeClass(item.type)">
                  {{ getTypeText(item.type) }}
                </span>
              </div>
              <div class="item-meta">
                <el-avatar :size="18" :src="item.avatar || item.userAvatar">
                  {{ (item.userNickname || item.username || 'U').charAt(0).toUpperCase() }}
                </el-avatar>
                <span class="username">{{ item.userNickname || item.username || '用户' }}</span>
                <span v-if="item.reason" class="reason">{{ item.reason }}</span>
              </div>
              <div class="item-actions">
                <el-button type="primary" link @click="handleView(item)">
                  <el-icon><View /></el-icon>
                  查看
                </el-button>
                <el-button
                  v-if="item.status === 'PENDING' || item.status === 'PROCESSING'"
                  type="success" link
                  @click="handleProcess(item)"
                >
                  <el-icon><Edit /></el-icon>
                  处理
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
            :page-sizes="[12, 24, 48]"
            layout="total, prev, pager, next"
            @size-change="loadAfterSales"
            @current-change="loadAfterSales"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="viewDialogVisible" title="售后详情" width="600px" destroy-on-close class="detail-dialog">
      <div v-if="currentAfterSales" class="after-sales-detail">
        <div class="detail-section">
          <h4 class="section-title">
            <el-icon><Document /></el-icon>
            基本信息
          </h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">售后单号</span>
              <span class="detail-value mono">{{ currentAfterSales.afterSalesNo }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">订单号</span>
              <span class="detail-value mono">{{ currentAfterSales.orderNo }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">商品名称</span>
              <span class="detail-value">{{ currentAfterSales.productName }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">用户</span>
              <span class="detail-value">{{ currentAfterSales.username }}</span>
            </div>
            <div class="detail-item full">
              <span class="detail-label">申请时间</span>
              <span class="detail-value">{{ formatTime(currentAfterSales.createdAt) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="section-title">
            <el-icon><Tickets /></el-icon>
            申请信息
          </h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">服务类型</span>
              <span class="service-type-tag" :class="getTypeClass(currentAfterSales.type)">
                {{ getTypeText(currentAfterSales.type) }}
              </span>
            </div>
            <div class="detail-item">
              <span class="detail-label">当前状态</span>
              <span class="status-badge" :class="getStatusClass(currentAfterSales.status)">
                {{ getStatusText(currentAfterSales.status) }}
              </span>
            </div>
            <div class="detail-item full">
              <span class="detail-label">申请原因</span>
              <span class="detail-value">{{ currentAfterSales.reason || '-' }}</span>
            </div>
            <div class="detail-item full" v-if="currentAfterSales.description">
              <span class="detail-label">详细说明</span>
              <span class="detail-value">{{ currentAfterSales.description }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section" v-if="currentAfterSales.handleRemark">
          <h4 class="section-title">
            <el-icon><Edit /></el-icon>
            处理信息
          </h4>
          <div class="detail-grid">
            <div class="detail-item full">
              <span class="detail-label">处理备注</span>
              <span class="detail-value">{{ currentAfterSales.handleRemark }}</span>
            </div>
            <div class="detail-item full" v-if="currentAfterSales.updatedAt">
              <span class="detail-label">处理时间</span>
              <span class="detail-value">{{ formatTime(currentAfterSales.updatedAt) }}</span>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="processDialogVisible" title="处理售后" width="500px" destroy-on-close class="process-dialog">
      <el-form :model="processForm" :rules="processRules" ref="processFormRef" label-width="100px" class="process-form">
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="processForm.status" placeholder="选择处理状态" style="width: 100%;">
            <el-option label="处理中" value="PROCESSING" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理备注" prop="handleRemark">
          <el-input
            v-model="processForm.handleRemark"
            type="textarea"
            :rows="4"
            placeholder="请输入处理备注"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="processDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitProcess" :loading="submitting">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search, Loading, Tickets, Clock, CircleCheck, CircleClose, Close,
  View, Edit, Document
} from '@element-plus/icons-vue'
import * as afterSalesApi from '@/api/afterSales'

const loading = ref(false)
const submitting = ref(false)
const afterSalesList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const keyword = ref('')
const activeTab = ref(null)

const tabs = ref([
  { label: '全部', value: null, count: 0 },
  { label: '待处理', value: 'PENDING', count: 0 },
  { label: '处理中', value: 'PROCESSING', count: 0 },
  { label: '已完成', value: 'COMPLETED', count: 0 },
  { label: '已拒绝', value: 'REJECTED', count: 0 },
  { label: '已取消', value: 'CANCELLED', count: 0 }
])

const viewDialogVisible = ref(false)
const processDialogVisible = ref(false)
const currentAfterSales = ref({})
const processFormRef = ref(null)

const processForm = reactive({
  id: null,
  status: '',
  handleRemark: ''
})

const processRules = {
  status: [{ required: true, message: '请选择处理状态', trigger: 'blur' }],
  handleRemark: [{ required: true, message: '请输入处理备注', trigger: 'blur' }]
}

const pendingCount = computed(() => afterSalesList.value.filter(item => item.status === 'PENDING').length || 0)
const processingCount = computed(() => afterSalesList.value.filter(item => item.status === 'PROCESSING').length || 0)

const getStatusText = (status) => {
  const texts = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'COMPLETED': '已完成',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消'
  }
  return texts[status] || status
}

const getStatusClass = (status) => {
  return `status-${status.toLowerCase()}`
}

const getTypeText = (type) => {
  const texts = {
    'REFUND': '仅退款',
    'RETURN': '退货退款',
    'EXCHANGE': '换货'
  }
  return texts[type] || type
}

const getTypeClass = (type) => {
  return `type-${type.toLowerCase()}`
}

const loadAfterSales = async () => {
  loading.value = true
  try {
    const allRes = await afterSalesApi.getAdminAfterSalesList({
      page: 1,
      size: 1000,
      keyword: keyword.value,
      status: null
    })
    
    updateTabCounts(allRes.data.records || [])
    
    const filteredRes = await afterSalesApi.getAdminAfterSalesList({
      page: pageNum.value,
      size: pageSize.value,
      keyword: keyword.value,
      status: activeTab.value
    })
    
    afterSalesList.value = filteredRes.data.records || []
    total.value = filteredRes.data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const updateTabCounts = (records) => {
  tabs.value.forEach(tab => {
    if (tab.value === null) {
      tab.count = records.length
    } else {
      tab.count = records.filter(r => r.status === tab.value).length
    }
  })
}

const handleSearch = () => {
  pageNum.value = 1
  loadAfterSales()
}

const handleView = (row) => {
  currentAfterSales.value = row
  viewDialogVisible.value = true
}

const handleProcess = (row) => {
  currentAfterSales.value = row
  processForm.id = row.id
  processForm.status = ''
  processForm.handleRemark = ''
  processDialogVisible.value = true
}

const handleSubmitProcess = async () => {
  if (!processFormRef.value) return
  await processFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await afterSalesApi.handleAfterSales({
          id: processForm.id,
          status: processForm.status,
          handleRemark: processForm.handleRemark
        })
        ElMessage.success('处理成功')
        processDialogVisible.value = false
        loadAfterSales()
      } catch (e) {
        console.error(e)
        ElMessage.error('处理失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

onMounted(() => {
  loadAfterSales()
})
</script>

<style scoped>
.after-sales-management {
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
  flex-wrap: wrap;
}

.filter-tabs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-tab {
  padding: 10px 18px;
  border-radius: 12px;
  font-size: 14px;
  color: var(--color-text-tertiary);
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.filter-tab:hover {
  background: var(--color-bg-glass);
  color: var(--color-text-secondary);
}

.filter-tab.active {
  background: var(--color-bg-glass-hover);
  color: var(--color-text-primary);
  font-weight: 600;
}

.tab-count {
  background: var(--color-bg-glass);
  color: var(--color-text-secondary);
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 18px;
  text-align: center;
  font-weight: 600;
}

.filter-tab.active .tab-count {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.search-btn {
  background: var(--color-text-primary);
  border-color: var(--color-text-primary);
}

.after-sales-container {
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

.after-sales-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.after-sales-item {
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
  gap: 0;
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

.after-sales-item:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.3);
}

.item-image-section {
  width: 100%;
  padding: 10px 10px 0 10px;
}

.product-images {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.product-img {
  width: 45px;
  height: 45px;
  border-radius: 6px;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.product-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-content {
  display: flex;
  flex-direction: column;
  padding: 8px 10px 10px 10px;
  gap: 6px;
}

.item-header {
  display: flex;
  align-items: center;
  gap: 6px;
}

.order-no {
  font-size: 11px;
  font-weight: 600;
  color: var(--color-text-primary);
  font-family: 'Courier New', monospace;
}

.order-time {
  font-size: 10px;
  color: var(--color-text-tertiary);
}

.product-name {
  font-size: 12px;
  font-weight: 600;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-tags {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.status-tag {
  font-size: 9px;
  padding: 2px 6px;
  border-radius: 6px;
  font-weight: 600;
}

.status-tag.pending,
.status-tag.processing {
  background: rgba(245, 158, 11, 0.15);
  color: #f59e0b;
}

.status-tag.approved,
.status-tag.completed {
  background: rgba(34, 197, 94, 0.15);
  color: #22c55e;
}

.status-tag.rejected {
  background: rgba(245, 87, 108, 0.15);
  color: #f5576c;
}

.service-type-tag {
  font-size: 9px;
  padding: 2px 6px;
  border-radius: 6px;
  font-weight: 600;
}

.service-type-tag.refund {
  background: rgba(245, 87, 108, 0.15);
  color: #f5576c;
}

.service-type-tag.return {
  background: rgba(102, 126, 234, 0.15);
  color: #667eea;
}

.service-type-tag.exchange {
  background: rgba(34, 197, 94, 0.15);
  color: #22c55e;
}

.item-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: wrap;
}

.username {
  font-size: 10px;
  color: var(--color-text-secondary);
}

.reason {
  font-size: 10px;
  color: var(--color-text-tertiary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 120px;
}

.item-actions {
  display: flex;
  gap: 4px;
  margin-top: auto;
}

.item-actions .el-button {
  padding: 4px 6px;
  font-size: 11px;
}

.product-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.order-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.order-header {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.order-no {
  font-family: 'Courier New', monospace;
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.order-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.status-tag {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 10px;
  font-weight: 600;
}

.status-tag.pending {
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.status-tag.processing {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.status-tag.completed {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.status-tag.rejected {
  background: rgba(153, 153, 153, 0.1);
  color: #999;
}

.status-tag.cancelled {
  background: rgba(153, 153, 153, 0.1);
  color: #999;
  text-decoration: line-through;
}

.product-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.username {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.service-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.service-meta .meta-item {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.order-side {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
}

.order-actions {
  display: flex;
  gap: 8px;
}

.order-actions .el-button {
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 13px;
}

.service-type-tag {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 10px;
  font-weight: 600;
}

.type-refund {
  background: rgba(78, 205, 196, 0.1);
  color: #4ECDC4;
}

.type-return {
  background: rgba(139, 92, 246, 0.1);
  color: #8B5CF6;
}

.type-exchange {
  background: rgba(251, 146, 60, 0.1);
  color: #FB923C;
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

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.detail-dialog :deep(.el-dialog),
.process-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  background: var(--color-bg-primary);
}

.detail-dialog :deep(.el-dialog__header),
.process-dialog :deep(.el-dialog__header) {
  background: var(--color-bg-secondary);
  padding: 18px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.detail-dialog :deep(.el-dialog__title),
.process-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 600;
  font-size: 16px;
}

.detail-dialog :deep(.el-dialog__headerbtn .el-dialog__close),
.process-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
}

.detail-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close),
.process-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--color-text-primary);
}

.detail-dialog :deep(.el-dialog__body),
.process-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.after-sales-detail {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-section {
  background: var(--color-bg-secondary);
  border-radius: 12px;
  padding: 16px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 16px 0;
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.section-title .el-icon {
  color: var(--color-text-secondary);
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-item.full {
  grid-column: span 2;
}

.detail-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.detail-value {
  font-size: 14px;
  color: var(--color-text-primary);
}

.detail-value.mono {
  font-family: 'Courier New', monospace;
}

.process-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--color-text-primary);
}

@media (max-width: 1024px) {
  .after-sales-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }

  .detail-item.full {
    grid-column: span 1;
  }
}
</style>
