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
        <div class="stat-item" :class="{ active: activeTab === '' }" @click="activeTab = ''; loadAfterSales()">
          <span class="stat-num">{{ counts.total || 0 }}</span>
          <span class="stat-label">全部</span>
        </div>
        <div class="stat-item pending" :class="{ active: activeTab === 'PENDING' }" @click="activeTab = 'PENDING'; loadAfterSales()">
          <span class="stat-num">{{ counts.pending || 0 }}</span>
          <span class="stat-label">待处理</span>
        </div>
        <div class="stat-item completed" :class="{ active: activeTab === 'COMPLETED' }" @click="activeTab = 'COMPLETED'; loadAfterSales()">
          <span class="stat-num">{{ counts.completed || 0 }}</span>
          <span class="stat-label">已完成</span>
        </div>
        <div class="stat-item rejected" :class="{ active: activeTab === 'REJECTED' }" @click="activeTab = 'REJECTED'; loadAfterSales()">
          <span class="stat-num">{{ counts.rejected || 0 }}</span>
          <span class="stat-label">已拒绝</span>
        </div>
      </div>
      <div class="header-actions">
        <el-button :type="autoRefresh ? 'success' : 'default'" size="small" @click="toggleAutoRefresh">
          <el-icon><Timer /></el-icon>
          {{ autoRefresh ? '自动刷新中' : '自动刷新' }}
        </el-button>
      </div>
    </div>

    <div class="main-card glass-card">
      <div class="filter-bar">
        <div class="filter-left">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            size="default"
            class="date-picker"
            @change="handleDateChange"
            clearable
          />
        </div>
        <div class="filter-actions">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索售后单号/原因"
            class="search-input"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button @click="handleSearch" class="search-btn">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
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
          <div class="item-header-row">
            <div class="user-info" v-if="item.userNickname">
              <div class="user-avatar">
                <img v-if="item.userAvatar" :src="item.userAvatar" alt="" />
                <el-icon v-else><User /></el-icon>
              </div>
              <span class="user-name">{{ item.userNickname }}</span>
            </div>
            <span class="after-sales-no">售后单号：{{ item.afterSalesNo }}</span>
            <span class="item-time">{{ formatTime(item.createdAt) }}</span>
          </div>

          <div class="item-main">
            <div class="product-image">
              <img :src="item.productImage || '/images/default-product.png'" :alt="item.productName" />
            </div>
            <div class="item-info">
              <div class="product-name">{{ item.productName || '商品' }}</div>
              <div class="order-info" v-if="item.orderNo">
                <span class="order-label">关联订单：</span>
                <span class="order-no">{{ item.orderNo }}</span>
              </div>
              <div class="product-detail" v-if="item.quantity || item.orderItemPrice">
                <span class="detail-item">数量：{{ item.quantity }}</span>
                <span class="detail-item">单价：<span class="price">￥{{ item.orderItemPrice }}</span></span>
              </div>
              <div class="service-info">
                <span class="service-type" :class="getTypeClass(item.type)">
                  {{ getTypeText(item.type) }}
                </span>
                <span class="service-amount" v-if="item.amount">退款金额：<span class="amount">￥{{ item.amount }}</span></span>
              </div>
              <div class="reason" v-if="item.reason">
                <span class="reason-label">申请原因：</span>
                <span class="reason-text">{{ item.reason }}</span>
              </div>
              <div class="description" v-if="item.description">
                <span class="desc-label">详细说明：</span>
                <span class="desc-text">{{ item.description }}</span>
              </div>
              <div class="images-preview" v-if="item.images">
                <span class="images-label">凭证图片：</span>
                <div class="images-list">
                  <el-image
                    v-for="(img, idx) in item.images.split(',')"
                    :key="idx"
                    :src="img"
                    class="evidence-image"
                    :preview-src-list="item.images.split(',')"
                    fit="cover"
                  />
                </div>
              </div>
            </div>
          </div>

          <div class="item-footer">
            <div class="footer-left">
              <span :class="['status-tag', item.status?.toLowerCase()]">
                {{ getStatusText(item.status) }}
              </span>
              <el-button link type="primary" @click="viewDetail(item)" class="detail-link">
                <el-icon><View /></el-icon>
                查看详情
              </el-button>
            </div>
            <div class="footer-right">
              <div class="item-actions" v-if="item.status === 'PENDING'">
                <el-button type="primary" size="small" @click="handleAfterSales(item, 'COMPLETED')">
                  <el-icon><Check /></el-icon>
                  同意退款
                </el-button>
                <el-button type="danger" size="small" @click="handleAfterSales(item, 'REJECTED')">
                  <el-icon><Close /></el-icon>
                  拒绝申请
                </el-button>
              </div>
              <div class="item-handle-info" v-else-if="item.handleRemark">
                <span class="handle-label">处理备注：</span>
                <span class="handle-text">{{ item.handleRemark }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadAfterSales"
        />
      </div>
    </div>

    <el-dialog v-model="detailDialogVisible" title="售后详情" width="600px" class="detail-dialog">
      <div class="detail-content" v-if="currentItem">
        <div class="detail-section">
          <h4 class="section-title">用户信息</h4>
          <div class="info-row">
            <div class="user-avatar-large">
              <img v-if="currentItem.userAvatar" :src="currentItem.userAvatar" alt="" />
              <el-icon v-else><User /></el-icon>
            </div>
            <div class="user-details">
              <p class="user-name">{{ currentItem.userNickname || '未知用户' }}</p>
              <p class="user-id">用户ID: {{ currentItem.userId }}</p>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="section-title">售后信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">售后单号：</span>
              <span class="value">{{ currentItem.afterSalesNo }}</span>
            </div>
            <div class="info-item">
              <span class="label">售后类型：</span>
              <el-tag :type="getTypeTag(currentItem.type)" size="small">
                {{ getTypeText(currentItem.type) }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="label">售后状态：</span>
              <span :class="['status-tag', currentItem.status?.toLowerCase()]">
                {{ getStatusText(currentItem.status) }}
              </span>
            </div>
            <div class="info-item">
              <span class="label">申请时间：</span>
              <span class="value">{{ formatTime(currentItem.createdAt) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="section-title">商品信息</h4>
          <div class="product-card">
            <div class="product-image">
              <img :src="currentItem.productImage || '/images/default-product.png'" :alt="currentItem.productName" />
            </div>
            <div class="product-info">
              <p class="product-name">{{ currentItem.productName || '商品' }}</p>
              <p class="product-meta" v-if="currentItem.orderNo">订单号：{{ currentItem.orderNo }}</p>
              <p class="product-meta" v-if="currentItem.quantity">数量：{{ currentItem.quantity }}</p>
              <p class="product-meta" v-if="currentItem.orderItemPrice">单价：<span class="price">￥{{ currentItem.orderItemPrice }}</span></p>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="section-title">退款信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">退款金额：</span>
              <span class="value amount">￥{{ currentItem.amount || '0.00' }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="section-title">申请原因</h4>
          <div class="reason-content">
            <p class="reason-text">{{ currentItem.reason || '无' }}</p>
            <div class="description-text" v-if="currentItem.description">
              <p>{{ currentItem.description }}</p>
            </div>
          </div>
        </div>

        <div class="detail-section" v-if="currentItem.images">
          <h4 class="section-title">凭证图片</h4>
          <div class="images-gallery">
            <el-image
              v-for="(img, idx) in currentItem.images.split(',')"
              :key="idx"
              :src="img"
              class="gallery-image"
              :preview-src-list="currentItem.images.split(',')"
              fit="cover"
            />
          </div>
        </div>

        <div class="detail-section" v-if="currentItem.handleRemark">
          <h4 class="section-title">处理信息</h4>
          <div class="handle-info">
            <div class="info-item">
              <span class="label">处理状态：</span>
              <span :class="['status-tag', currentItem.status?.toLowerCase()]">
                {{ getStatusText(currentItem.status) }}
              </span>
            </div>
            <div class="info-item">
              <span class="label">处理备注：</span>
              <span class="value">{{ currentItem.handleRemark }}</span>
            </div>
            <div class="info-item" v-if="currentItem.updatedAt">
              <span class="label">处理时间：</span>
              <span class="value">{{ formatTime(currentItem.updatedAt) }}</span>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer-buttons">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          <div class="action-buttons" v-if="currentItem?.status === 'PENDING'">
            <el-button type="danger" @click="contactUser">
              <el-icon><Message /></el-icon>
              联系买家
            </el-button>
            <el-button type="primary" @click="goToHandle">
              <el-icon><Edit /></el-icon>
              处理申请
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="handleDialogVisible" title="处理售后申请" width="500px">
      <div class="handle-form">
        <p class="handle-info">
          处理售后单 <strong>{{ currentItem?.afterSalesNo }}</strong>
        </p>
        <el-form label-width="100px">
          <el-form-item label="售后类型">
            <el-tag :type="getTypeTag(currentItem?.type)">
              {{ getTypeText(currentItem?.type) }}
            </el-tag>
          </el-form-item>
          <el-form-item label="退款金额" v-if="currentItem?.amount">
            <span class="amount-value">￥{{ currentItem.amount }}</span>
          </el-form-item>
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
              placeholder="请输入处理备注，说明处理原因"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmHandle">确认处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { RefreshRight, Tickets, User, Search, Timer, Message, View, Check, Close, Edit } from '@element-plus/icons-vue'
import { getSellerAfterSalesList, getSellerAfterSalesCounts, handleSellerAfterSales } from '@/api/seller'

const loading = ref(false)
const activeTab = ref('')
const searchKeyword = ref('')
const dateRange = ref([])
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

const autoRefresh = ref(false)
let autoRefreshTimer = null

const detailDialogVisible = ref(false)
const handleDialogVisible = ref(false)
const currentItem = ref(null)
const handleStatus = ref('COMPLETED')
const handleRemark = ref('')

const tabs = computed(() => [
  { label: '全部', value: '', count: counts.total },
  { label: '待处理', value: 'PENDING', count: counts.pending },
  { label: '已完成', value: 'COMPLETED', count: counts.completed },
  { label: '已拒绝', value: 'REJECTED', count: counts.rejected }
])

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
    'REFUND': '仅退款',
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

const getTypeTag = (type) => {
  const map = {
    'REFUND': 'warning',
    'RETURN': 'danger',
    'EXCHANGE': 'success'
  }
  return map[type] || 'info'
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
      size: pageSize.value
    }
    if (activeTab.value) {
      params.status = activeTab.value
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0].toISOString().split('T')[0]
      params.endDate = dateRange.value[1].toISOString().split('T')[0]
    }
    const res = await getSellerAfterSalesList(params)
    if (res.code === 200) {
      afterSalesList.value = res.data?.records || []
      total.value = res.data?.total || 0
    }
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } catch (e) {
    console.error('加载售后列表失败:', e)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadAfterSales()
}

const handleDateChange = () => {
  currentPage.value = 1
  loadAfterSales()
}

const toggleAutoRefresh = () => {
  autoRefresh.value = !autoRefresh.value
  if (autoRefresh.value) {
    autoRefreshTimer = setInterval(() => {
      loadAfterSales()
      loadCounts()
    }, 30000)
    ElMessage.success('已开启30秒自动刷新')
  } else {
    stopAutoRefresh()
  }
}

const stopAutoRefresh = () => {
  if (autoRefreshTimer) {
    clearInterval(autoRefreshTimer)
    autoRefreshTimer = null
  }
  autoRefresh.value = false
}

const viewDetail = (item) => {
  currentItem.value = item
  detailDialogVisible.value = true
}

const goToHandle = () => {
  detailDialogVisible.value = false
  handleAfterSales(currentItem.value, 'COMPLETED')
}

const contactUser = () => {
  ElMessage.info('即将跳转到消息页面...')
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

onUnmounted(() => {
  stopAutoRefresh()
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
  gap: 20px;
  margin-bottom: 24px;
  padding: 20px 24px;
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-glass);
  flex-wrap: wrap;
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
  gap: 8px;
  flex-wrap: wrap;
}

.header-actions {
  flex-shrink: 0;
}

.stat-item {
  text-align: center;
  padding: 8px 16px;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-base);
  min-width: 70px;
}

.stat-item:hover {
  background: var(--color-bg-secondary);
}

.stat-item.active {
  background: var(--color-primary-light-2);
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
  gap: 16px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border-light);
  flex-wrap: wrap;
}

.filter-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.date-picker {
  width: 260px;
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

.search-input {
  width: 200px;
}

.search-btn {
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

.item-header-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--color-border-light);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--color-bg-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  color: var(--color-text-tertiary);
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.after-sales-no {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.item-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-left: auto;
}

.item-main {
  display: flex;
  gap: 16px;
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

.product-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 6px;
}

.order-info {
  font-size: 13px;
  margin-bottom: 6px;
}

.order-label {
  color: var(--color-text-tertiary);
}

.order-no {
  color: var(--color-primary);
}

.product-detail {
  display: flex;
  gap: 16px;
  font-size: 13px;
  margin-bottom: 6px;
}

.detail-item {
  color: var(--color-text-secondary);
}

.detail-item .price {
  color: var(--color-text-primary);
  font-weight: 500;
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
  background: #fff3e0;
  color: #f57c00;
}

.type-return {
  background: #ffebee;
  color: #e53935;
}

.type-exchange {
  background: #e8f5e9;
  color: #43a047;
}

.service-amount {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.service-amount .amount {
  font-weight: 600;
  color: var(--color-danger);
  font-size: 14px;
}

.reason, .description {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 4px;
  line-height: 1.5;
}

.reason-label, .desc-label, .images-label {
  color: var(--color-text-tertiary);
}

.images-preview {
  margin-top: 8px;
}

.images-list {
  display: flex;
  gap: 8px;
  margin-top: 4px;
}

.evidence-image {
  width: 60px;
  height: 60px;
  border-radius: var(--radius-sm);
  cursor: pointer;
}

.item-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--color-border-light);
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.footer-right {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex: 1;
  min-width: 0;
}

.detail-link {
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.status-tag {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-tag.pending {
  background: #fff3e0;
  color: #f57c00;
}

.status-tag.completed {
  background: #e8f5e9;
  color: #43a047;
}

.status-tag.rejected {
  background: #ffebee;
  color: #e53935;
}

.item-actions {
  display: flex;
  gap: 8px;
}

.item-handle-info {
  font-size: 13px;
  color: var(--color-text-secondary);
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

.amount-value {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-danger);
}

.detail-content {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border-light);
}

.detail-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 12px;
  padding-left: 8px;
  border-left: 3px solid var(--color-primary);
}

.info-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar-large {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: var(--color-bg-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  color: var(--color-text-tertiary);
}

.user-avatar-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-details .user-name {
  margin: 0;
  font-size: 15px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.user-details .user-id {
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.info-item {
  display: flex;
  align-items: center;
  font-size: 13px;
}

.info-item .label {
  color: var(--color-text-tertiary);
  min-width: 80px;
}

.info-item .value {
  color: var(--color-text-primary);
}

.info-item .value.amount {
  font-weight: 600;
  color: var(--color-danger);
  font-size: 16px;
}

.product-card {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: var(--color-bg-secondary);
  border-radius: var(--radius-md);
}

.product-card .product-image {
  width: 60px;
  height: 60px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  flex-shrink: 0;
}

.product-card .product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-card .product-info {
  flex: 1;
}

.product-card .product-name {
  margin: 0 0 4px;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.product-card .product-meta {
  margin: 0;
  font-size: 12px;
  color: var(--color-text-secondary);
}

.product-card .product-meta .price {
  color: var(--color-danger);
  font-weight: 500;
}

.reason-content {
  padding: 12px;
  background: var(--color-bg-secondary);
  border-radius: var(--radius-md);
}

.reason-text {
  margin: 0;
  font-size: 14px;
  color: var(--color-text-primary);
  line-height: 1.6;
}

.description-text {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed var(--color-border-light);
}

.description-text p {
  margin: 0;
  font-size: 13px;
  color: var(--color-text-secondary);
  line-height: 1.5;
}

.images-gallery {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.gallery-image {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-sm);
  cursor: pointer;
}

.handle-info .info-item {
  margin-bottom: 8px;
}

.handle-info .info-item:last-child {
  margin-bottom: 0;
}

.dialog-footer-buttons {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.action-buttons {
  display: flex;
  gap: 8px;
}
</style>
