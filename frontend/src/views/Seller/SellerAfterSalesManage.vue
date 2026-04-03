<template>
  <div class="after-sales-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-icon">
          <el-icon><Tickets /></el-icon>
        </div>
        <div class="header-text">
          <h2>售后服务</h2>
          <p>管理您的售后申请</p>
        </div>
      </div>
      <div class="header-stats">
        <div class="stat-item pending">
          <span class="stat-num">{{ counts.pending || 0 }}</span>
          <span class="stat-label">待处理</span>
        </div>
        <div class="stat-item completed">
          <span class="stat-num">{{ counts.completed || 0 }}</span>
          <span class="stat-label">已完成</span>
        </div>
        <div class="stat-item rejected">
          <span class="stat-num">{{ counts.rejected || 0 }}</span>
          <span class="stat-label">已拒绝</span>
        </div>
      </div>
    </div>

    <div class="main-card glass-card">
      <div class="filter-bar">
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
        <div class="filter-actions">
          <el-button @click="loadAfterSales" class="refresh-btn">
            <el-icon><RefreshRight /></el-icon>
            刷新
          </el-button>
        </div>
      </div>

      <div v-loading="loading" class="after-sales-list">
        <div v-if="afterSalesList.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><Tickets /></el-icon>
          <p>暂无售后申请</p>
        </div>

        <div
          v-else
          v-for="(item, index) in afterSalesList"
          :key="item.id"
          class="after-sales-item"
          :style="{ animationDelay: `${index * 0.05}s` }"
        >
          <div class="item-main">
            <div class="product-image">
              <img :src="item.productImage || '/images/default-product.png'" :alt="item.productName" />
            </div>
            <div class="item-info">
              <div class="item-header">
                <span class="after-sales-no">{{ item.afterSalesNo }}</span>
                <span class="item-time">{{ formatTime(item.createdAt) }}</span>
                <span :class="['status-tag', item.status?.toLowerCase()]">
                  {{ getStatusText(item.status) }}
                </span>
              </div>
              <div class="product-name">{{ item.productName || '商品' }}</div>
              <div class="service-info">
                <span class="service-type" :class="getTypeClass(item.type)">
                  {{ getTypeText(item.type) }}
                </span>
                <span class="service-amount" v-if="item.amount">￥{{ item.amount }}</span>
              </div>
              <div class="reason" v-if="item.reason">
                <span class="reason-label">原因：</span>
                <span class="reason-text">{{ item.reason }}</span>
              </div>
              <div class="description" v-if="item.description">
                <span class="desc-label">说明：</span>
                <span class="desc-text">{{ item.description }}</span>
              </div>
            </div>
          </div>

          <div class="item-actions" v-if="item.status === 'PENDING'">
            <el-button type="primary" size="small" @click="handleAfterSales(item, 'COMPLETED')">
              同意
            </el-button>
            <el-button type="danger" size="small" @click="handleAfterSales(item, 'REJECTED')">
              拒绝
            </el-button>
          </div>

          <div class="item-handle-info" v-else-if="item.handleRemark">
            <span class="handle-label">处理备注：</span>
            <span class="handle-text">{{ item.handleRemark }}</span>
          </div>
        </div>
      </div>

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadAfterSales"
        />
      </div>
    </div>

    <el-dialog v-model="handleDialogVisible" title="处理售后申请" width="400px">
      <div class="handle-form">
        <p class="handle-info">
          处理 <strong>{{ currentItem?.afterSalesNo }}</strong> 的售后申请
        </p>
        <el-form>
          <el-form-item label="处理结果">
            <el-radio-group v-model="handleStatus">
              <el-radio label="COMPLETED">同意退款</el-radio>
              <el-radio label="REJECTED">拒绝申请</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="处理备注">
            <el-input
              v-model="handleRemark"
              type="textarea"
              :rows="3"
              placeholder="请输入处理备注"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmHandle">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { RefreshRight, Tickets } from '@element-plus/icons-vue'
import { getSellerAfterSalesList, getSellerAfterSalesCounts, handleSellerAfterSales } from '@/api/seller'

const loading = ref(false)
const activeTab = ref('')
const afterSalesList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const counts = reactive({
  total: 0,
  pending: 0,
  completed: 0,
  rejected: 0
})

const handleDialogVisible = ref(false)
const currentItem = ref(null)
const handleStatus = ref('COMPLETED')
const handleRemark = ref('')

const tabs = [
  { label: '全部', value: '', count: counts.total },
  { label: '待处理', value: 'PENDING', count: counts.pending },
  { label: '已完成', value: 'COMPLETED', count: counts.completed },
  { label: '已拒绝', value: 'REJECTED', count: counts.rejected }
]

const getStatusText = (status) => {
  const map = {
    'PENDING': '待处理',
    'COMPLETED': '已完成',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

const getTypeText = (type) => {
  const map = {
    'REFUND': '退款',
    'RETURN': '退货退款',
    'EXCHANGE': '换货'
  }
  return map[type] || type
}

const getTypeClass = (type) => {
  const map = {
    'REFUND': 'type-refund',
    'RETURN': 'type-return',
    'EXCHANGE': 'type-exchange'
  }
  return map[type] || ''
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const loadCounts = async () => {
  try {
    const res = await getSellerAfterSalesCounts()
    if (res.code === 200 && res.data) {
      counts.total = res.data.total || 0
      counts.pending = res.data.pending || 0
      counts.completed = res.data.completed || 0
      counts.rejected = res.data.rejected || 0
      tabs[0].count = counts.total
      tabs[1].count = counts.pending
      tabs[2].count = counts.completed
      tabs[3].count = counts.rejected
    }
  } catch (e) {
    console.error('加载统计失败:', e)
  }
}

const loadAfterSales = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value
    }
    if (activeTab.value) {
      params.status = activeTab.value
    }
    const res = await getSellerAfterSalesList(params)
    if (res.code === 200) {
      afterSalesList.value = res.data || []
      total.value = res.total || 0
    }
  } catch (e) {
    console.error('加载售后列表失败:', e)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleAfterSales = (item, status) => {
  currentItem.value = item
  handleStatus.value = status
  handleRemark.value = ''
  handleDialogVisible.value = true
}

const confirmHandle = async () => {
  if (!currentItem.value) return
  try {
    const res = await handleSellerAfterSales(currentItem.value.id, {
      status: handleStatus.value,
      handleRemark: handleRemark.value
    })
    if (res.code === 200) {
      ElMessage.success('处理成功')
      handleDialogVisible.value = false
      loadAfterSales()
      loadCounts()
    } else {
      ElMessage.error(res.message || '处理失败')
    }
  } catch (e) {
    console.error('处理售后失败:', e)
    ElMessage.error('处理失败')
  }
}

onMounted(() => {
  loadCounts()
  loadAfterSales()
})
</script>

<style scoped>
.after-sales-management {
  padding: 24px;
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px 24px;
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-glass);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}

.header-text h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.header-text p {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.header-stats {
  display: flex;
  gap: 24px;
}

.stat-item {
  text-align: center;
}

.stat-num {
  display: block;
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.stat-item.pending .stat-num {
  color: var(--color-warning);
}

.stat-item.completed .stat-num {
  color: var(--color-success);
}

.stat-item.rejected .stat-num {
  color: var(--color-danger);
}

.main-card {
  padding: 20px;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border-light);
}

.filter-tabs {
  display: flex;
  gap: 8px;
}

.filter-tab {
  padding: 8px 16px;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-size: 14px;
  color: var(--color-text-secondary);
  transition: all var(--transition-base);
  display: flex;
  align-items: center;
  gap: 6px;
}

.filter-tab:hover {
  color: var(--color-primary);
}

.filter-tab.active {
  background: var(--color-primary);
  color: white;
}

.tab-count {
  background: rgba(255, 255, 255, 0.3);
  padding: 2px 6px;
  border-radius: 10px;
  font-size: 12px;
}

.filter-tab:not(.active) .tab-count {
  background: var(--color-primary-light-2);
  color: var(--color-primary);
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 4px;
}

.after-sales-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: var(--color-text-secondary);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  color: var(--color-text-placeholder);
}

.after-sales-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
  background: var(--color-bg-primary);
  border-radius: var(--radius-md);
  animation: fadeInUp 0.3s ease forwards;
  opacity: 0;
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

.item-main {
  display: flex;
  gap: 16px;
  flex: 1;
}

.product-image {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-md);
  overflow: hidden;
  flex-shrink: 0;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.after-sales-no {
  font-weight: 600;
  color: var(--color-text-primary);
}

.item-time {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.status-tag {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.status-tag.pending {
  background: var(--color-warning-light);
  color: var(--color-warning);
}

.status-tag.completed {
  background: var(--color-success-light);
  color: var(--color-success);
}

.status-tag.rejected {
  background: var(--color-danger-light);
  color: var(--color-danger);
}

.product-name {
  font-size: 14px;
  color: var(--color-text-primary);
  margin-bottom: 8px;
}

.service-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.service-type {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.type-refund {
  background: #e3f2fd;
  color: #1976d2;
}

.type-return {
  background: #fff3e0;
  color: #f57c00;
}

.type-exchange {
  background: #e8f5e9;
  color: #388e3c;
}

.service-amount {
  font-weight: 600;
  color: var(--color-danger);
}

.reason, .description {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}

.reason-label, .desc-label {
  color: var(--color-text-tertiary);
}

.item-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.item-handle-info {
  font-size: 13px;
  color: var(--color-text-secondary);
  max-width: 200px;
  text-align: right;
}

.handle-label {
  color: var(--color-text-tertiary);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border-light);
}

.handle-form {
  padding: 16px 0;
}

.handle-info {
  margin: 0 0 16px;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.handle-info strong {
  color: var(--color-text-primary);
}
</style>
