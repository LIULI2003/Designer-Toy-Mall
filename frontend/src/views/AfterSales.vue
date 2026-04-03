<template>
  <div class="after-sales-page">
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

    <main class="main">
      <div class="container">
        <div class="page-header">
          <h1 class="page-title">
            <el-icon><Service /></el-icon>
            售后服务
          </h1>
        </div>

        <div class="tabs-wrapper glass">
          <div class="tabs">
            <button
              v-for="tab in tabs"
              :key="tab.value"
              class="tab-btn"
              :class="{ 'active': activeTab === tab.value }"
              @click="activeTab = tab.value; loadAfterSales()"
            >
              {{ tab.label }}
              <span v-if="tab.count !== undefined" class="tab-count">{{ tab.count }}</span>
            </button>
          </div>
        </div>

        <div class="after-sales-list" v-loading="loading">
          <div v-if="afterSalesList.length === 0" class="empty-state glass-card">
            <div class="empty-icon-wrapper">
              <el-icon class="empty-icon"><Service /></el-icon>
            </div>
            <h3 class="empty-title">暂无售后申请</h3>
            <p class="empty-desc">如有商品问题，可在订单完成后申请售后服务</p>
            <button class="btn btn-primary" @click="$router.push('/orders')">
              查看订单
            </button>
          </div>

          <template v-else>
            <div
              v-for="item in afterSalesList"
              :key="item.id"
              class="after-sales-card glass-card"
            >
              <div class="card-header">
                <div class="header-left">
                  <span class="after-sales-no">{{ item.afterSalesNo }}</span>
                  <span class="after-sales-time">{{ formatTime(item.createdAt) }}</span>
                </div>
                <div class="status-badge" :class="getStatusClass(item.status)">
                  <el-icon v-if="item.status === 'PENDING'"><Clock /></el-icon>
                  <el-icon v-else-if="item.status === 'PROCESSING'"><Loading /></el-icon>
                  <el-icon v-else-if="item.status === 'COMPLETED'"><CircleCheck /></el-icon>
                  <el-icon v-else-if="item.status === 'REJECTED'"><CircleClose /></el-icon>
                  <el-icon v-else-if="item.status === 'CANCELLED'"><Close /></el-icon>
                  <span>{{ getStatusText(item.status) }}</span>
                </div>
              </div>

              <div class="card-body">
                <div class="status-progress">
                  <div class="progress-step" :class="{ active: isStepActive(item.status, 1), completed: isStepCompleted(item.status, 1) }">
                    <div class="step-dot">
                      <el-icon v-if="isStepCompleted(item.status, 1)"><Check /></el-icon>
                      <span v-else>1</span>
                    </div>
                    <span class="step-label">提交申请</span>
                  </div>
                  <div class="progress-line" :class="{ active: isStepCompleted(item.status, 1) }"></div>
                  <div class="progress-step" :class="{ active: isStepActive(item.status, 2), completed: isStepCompleted(item.status, 2) }">
                    <div class="step-dot">
                      <el-icon v-if="isStepCompleted(item.status, 2)"><Check /></el-icon>
                      <span v-else>2</span>
                    </div>
                    <span class="step-label">商家处理</span>
                  </div>
                  <div class="progress-line" :class="{ active: isStepCompleted(item.status, 2) }"></div>
                  <div class="progress-step" :class="{ active: isStepActive(item.status, 3), completed: isStepCompleted(item.status, 3) }">
                    <div class="step-dot">
                      <el-icon v-if="isStepCompleted(item.status, 3)"><Check /></el-icon>
                      <span v-else>3</span>
                    </div>
                    <span class="step-label">{{ item.status === 'COMPLETED' ? '退款成功' : '完成' }}</span>
                  </div>
                </div>

                <div class="product-info-row">
                  <div class="product-image" @click="goToProduct(item.productId)">
                    <img :src="item.productImage || '/images/default-product.png'" :alt="item.productName" />
                  </div>
                  <div class="product-detail">
                    <h4 class="product-name" @click="goToProduct(item.productId)">{{ item.productName }}</h4>
                    <div class="product-meta">
                      <span class="service-type-tag" :class="getTypeClass(item.type)">
                        {{ getTypeText(item.type) }}
                      </span>
                      <span class="product-price">¥{{ item.amount || '0.00' }}</span>
                    </div>
                  </div>
                </div>

                <div class="service-info">
                  <div class="info-row">
                    <span class="info-label">申请原因</span>
                    <span class="info-value">{{ item.reason || '未填写' }}</span>
                  </div>
                  <div class="info-row" v-if="item.description">
                    <span class="info-label">详细说明</span>
                    <span class="info-value">{{ item.description }}</span>
                  </div>
                </div>

                <div class="handle-info" v-if="item.handleRemark">
                  <div class="handle-header">
                    <el-icon><SuccessFilled /></el-icon>
                    <span>处理结果</span>
                  </div>
                  <div class="handle-content">
                    {{ item.handleRemark }}
                  </div>
                </div>

                <div class="reject-info" v-if="item.status === 'REJECTED'">
                  <div class="reject-header">
                    <el-icon><WarningFilled /></el-icon>
                    <span>拒绝原因</span>
                  </div>
                  <div class="reject-content">
                    {{ item.handleRemark || '商家未提供拒绝原因' }}
                  </div>
                </div>
              </div>

              <div class="card-footer">
                <div class="footer-left">
                  <span class="total-text">
                    退款金额 <strong>¥{{ item.amount || '0.00' }}</strong>
                  </span>
                </div>
                <div class="footer-actions">
                  <button
                    v-if="item.status === 'PENDING'"
                    class="btn btn-outline"
                    @click="handleCancel(item.id)"
                  >
                    取消申请
                  </button>
                  <button
                    v-if="item.status === 'COMPLETED'"
                    class="btn btn-primary"
                    @click="handleApplyAgain(item)"
                  >
                    再次购买
                  </button>
                  <button
                    class="btn btn-outline"
                    @click="handleViewDetail(item)"
                  >
                    查看详情
                  </button>
                </div>
              </div>
            </div>

            <div class="pagination-wrapper glass" v-if="total > pageSize">
              <el-pagination
                v-model:current-page="pageNum"
                v-model:page-size="pageSize"
                :total="total"
                :page-sizes="[5, 10, 20]"
                layout="total, sizes, prev, pager, next"
                @size-change="loadAfterSales"
                @current-change="loadAfterSales"
              />
            </div>
          </template>
        </div>
      </div>
    </main>

    <footer class="footer">
      <div class="container">
        <div class="footer-content">
          <div class="footer-brand">
            <span class="footer-logo">DTM</span>
            <p class="footer-desc">探索设计师玩具的无限可能</p>
          </div>
          <div class="footer-links">
            <a @click="$router.push('/products')">全部商品</a>
            <a @click="$router.push('/orders')">我的订单</a>
            <a @click="$router.push('/profile')">个人中心</a>
          </div>
        </div>
        <div class="footer-bottom">
          <p>&copy; 2024 Designer Toy Mall. All rights reserved.</p>
        </div>
      </div>
    </footer>

    <el-dialog
      v-model="detailDialogVisible"
      title="售后详情"
      width="600px"
      :close-on-click-modal="false"
      class="detail-dialog"
    >
      <div v-if="currentAfterSales" class="detail-content">
        <div class="detail-section">
          <h4>售后信息</h4>
          <div class="detail-row">
            <span class="label">售后单号</span>
            <span class="value mono">{{ currentAfterSales.afterSalesNo }}</span>
          </div>
          <div class="detail-row">
            <span class="label">服务类型</span>
            <span class="value" :class="getTypeClass(currentAfterSales.type)">
              {{ getTypeText(currentAfterSales.type) }}
            </span>
          </div>
          <div class="detail-row">
            <span class="label">当前状态</span>
            <span class="value" :class="getStatusClass(currentAfterSales.status)">
              {{ getStatusText(currentAfterSales.status) }}
            </span>
          </div>
          <div class="detail-row">
            <span class="label">申请时间</span>
            <span class="value">{{ formatTime(currentAfterSales.createdAt) }}</span>
          </div>
        </div>

        <div class="detail-section" v-if="currentAfterSales.reason || currentAfterSales.description">
          <h4>申请信息</h4>
          <div class="detail-row" v-if="currentAfterSales.reason">
            <span class="label">申请原因</span>
            <span class="value">{{ currentAfterSales.reason }}</span>
          </div>
          <div class="detail-row" v-if="currentAfterSales.description">
            <span class="label">详细说明</span>
            <span class="value">{{ currentAfterSales.description }}</span>
          </div>
        </div>

        <div class="detail-section" v-if="currentAfterSales.handleRemark">
          <h4>处理信息</h4>
          <div class="detail-row">
            <span class="label">处理备注</span>
            <span class="value">{{ currentAfterSales.handleRemark }}</span>
          </div>
          <div class="detail-row" v-if="currentAfterSales.updatedAt">
            <span class="label">处理时间</span>
            <span class="value">{{ formatTime(currentAfterSales.updatedAt) }}</span>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft, Service, Clock, Loading, CircleCheck, CircleClose, Close,
  Check, SuccessFilled, WarningFilled
} from '@element-plus/icons-vue'
import { getAfterSalesList, cancelAfterSales } from '@/api/afterSales'

const router = useRouter()

const tabs = reactive([
  { label: '全部', value: null, count: 0 },
  { label: '待处理', value: 'PENDING', count: 0 },
  { label: '处理中', value: 'PROCESSING', count: 0 },
  { label: '已完成', value: 'COMPLETED', count: 0 },
  { label: '已拒绝', value: 'REJECTED', count: 0 },
  { label: '已取消', value: 'CANCELLED', count: 0 }
])

const activeTab = ref(null)
const afterSalesList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const detailDialogVisible = ref(false)
const currentAfterSales = ref({})

onMounted(() => {
  loadAfterSales()
})

const loadAfterSales = async () => {
  loading.value = true
  try {
    const params = {
      page: pageNum.value,
      size: pageSize.value
    }
    if (activeTab.value) {
      params.status = activeTab.value
    }
    const res = await getAfterSalesList(params)
    afterSalesList.value = res.data.records || []
    total.value = res.data.total || 0

    updateTabCounts(res.data.records || [])
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const updateTabCounts = (records) => {
  const counts = {
    null: records.length,
    PENDING: 0,
    PROCESSING: 0,
    COMPLETED: 0,
    REJECTED: 0,
    CANCELLED: 0
  }
  records.forEach(item => {
    if (counts[item.status] !== undefined) {
      counts[item.status]++
    }
  })
  tabs.forEach(tab => {
    if (tab.value === null) {
      tab.count = records.length
    } else {
      const statusCount = records.filter(r => r.status === tab.value).length
      tab.count = statusCount
    }
  })
}

const isStepActive = (status, step) => {
  const statusOrder = ['PENDING', 'PROCESSING', 'COMPLETED', 'REJECTED', 'CANCELLED']
  const currentIndex = statusOrder.indexOf(status)
  if (status === 'CANCELLED' || status === 'REJECTED') {
    return step === 2
  }
  if (step === 1) return true
  if (step === 2) return currentIndex >= 1
  if (step === 3) return currentIndex >= 2
  return false
}

const isStepCompleted = (status, step) => {
  const statusOrder = ['PENDING', 'PROCESSING', 'COMPLETED']
  const currentIndex = statusOrder.indexOf(status)
  if (status === 'CANCELLED' || status === 'REJECTED') {
    return step < 2
  }
  return currentIndex >= step
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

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

const goToProduct = (productId) => {
  if (productId) {
    router.push(`/product/${productId}`)
  }
}

const handleViewDetail = (item) => {
  currentAfterSales.value = item
  detailDialogVisible.value = true
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消此售后申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelAfterSales(id)
    ElMessage.success('已取消申请')
    await loadAfterSales()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const handleApplyAgain = (item) => {
  router.push(`/product/${item.productId}`)
}
</script>

<style scoped>
.after-sales-page {
  min-height: 100vh;
  background: var(--color-bg-primary);
}

.header {
  position: fixed;
  top: 16px;
  left: 24px;
  right: 24px;
  z-index: 1000;
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border);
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
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.back-btn:hover {
  color: var(--color-text-primary);
  border-color: rgba(255, 255, 255, 0.7);
  background: rgba(255, 255, 255, 0.7);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-1px);
}

.main {
  padding-top: 120px;
  padding-bottom: 80px;
}

.page-header {
  margin-bottom: 32px;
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

.tabs-wrapper {
  padding: 8px;
  margin-bottom: 24px;
  border-radius: var(--radius-lg);
}

.tabs {
  display: flex;
  gap: 4px;
}

.tab-btn {
  padding: 10px 20px;
  background: transparent;
  border: none;
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
}

.tab-count {
  background: rgba(0, 0, 0, 0.06);
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
}

.tab-btn:hover:not(.active) {
  color: var(--color-text-primary);
  background: rgba(0, 0, 0, 0.03);
}

.tab-btn:hover:not(.active) .tab-count {
  background: rgba(0, 0, 0, 0.1);
}

.tab-btn.active {
  color: #fff;
  background: var(--color-text-primary);
}

.tab-btn.active .tab-count {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.tab-btn.active::after {
  content: '';
  position: absolute;
  bottom: 6px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 2px;
  background: #fff;
  border-radius: 2px;
}

.after-sales-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 40px;
  text-align: center;
}

.empty-icon-wrapper {
  width: 100px;
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.03);
  border-radius: 50%;
  margin-bottom: 24px;
}

.empty-icon {
  font-size: 48px;
  color: var(--color-text-tertiary);
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.empty-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0 0 24px 0;
}

.after-sales-card {
  overflow: hidden;
  border-radius: var(--radius-lg);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  background: rgba(0, 0, 0, 0.02);
  border-bottom: 1px solid var(--color-border);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.after-sales-no {
  font-family: 'Courier New', monospace;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.after-sales-time {
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.status-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
}

.status-badge .el-icon {
  font-size: 14px;
}

.status-pending {
  background: rgba(245, 166, 35, 0.1);
  border: 1px solid rgba(245, 166, 35, 0.3);
  color: #f5a623;
}

.status-processing {
  background: rgba(24, 144, 255, 0.1);
  border: 1px solid rgba(24, 144, 255, 0.3);
  color: #1890ff;
}

.status-completed {
  background: rgba(82, 196, 26, 0.1);
  border: 1px solid rgba(82, 196, 26, 0.3);
  color: #52c41a;
}

.status-rejected {
  background: rgba(255, 77, 79, 0.1);
  border: 1px solid rgba(255, 77, 79, 0.3);
  color: #ff4d4f;
}

.status-cancelled {
  background: rgba(153, 153, 153, 0.1);
  border: 1px solid rgba(153, 153, 153, 0.3);
  color: #999;
}

.card-body {
  padding: 16px 20px;
}

.status-progress {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px 0;
  margin-bottom: 16px;
}

.progress-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  position: relative;
  z-index: 1;
}

.step-dot {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.08);
  border: 2px solid rgba(0, 0, 0, 0.12);
  color: var(--color-text-tertiary);
  font-size: 11px;
  font-weight: 600;
  transition: all var(--transition-fast);
}

.step-dot .el-icon {
  font-size: 12px;
}

.progress-step.active .step-dot {
  background: var(--color-text-primary);
  border-color: var(--color-text-primary);
  color: #fff;
}

.progress-step.completed .step-dot {
  background: #52c41a;
  border-color: #52c41a;
  color: #fff;
}

.step-label {
  font-size: 11px;
  color: var(--color-text-tertiary);
  transition: all var(--transition-fast);
}

.progress-step.active .step-label,
.progress-step.completed .step-label {
  color: var(--color-text-primary);
  font-weight: 500;
}

.progress-line {
  width: 50px;
  height: 2px;
  background: rgba(0, 0, 0, 0.08);
  margin: 0 4px;
  margin-bottom: 20px;
  transition: all var(--transition-fast);
}

.progress-line.active {
  background: #52c41a;
}

.product-info-row {
  display: flex;
  gap: 14px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--color-border);
  margin-bottom: 14px;
}

.product-image {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-md);
  overflow: hidden;
  cursor: pointer;
  background: var(--color-bg-tertiary);
  flex-shrink: 0;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-base);
}

.product-image:hover img {
  transform: scale(1.05);
}

.product-detail {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
  cursor: pointer;
  transition: color var(--transition-fast);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-name:hover {
  color: var(--color-accent-hover);
}

.product-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.service-type-tag {
  padding: 2px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.type-refund {
  background: rgba(24, 144, 255, 0.1);
  color: #1890ff;
}

.type-return {
  background: rgba(245, 166, 35, 0.1);
  color: #f5a623;
}

.type-exchange {
  background: rgba(82, 196, 26, 0.1);
  color: #52c41a;
}

.product-price {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.service-info {
  padding: 12px;
  background: rgba(0, 0, 0, 0.02);
  border-radius: var(--radius-md);
  margin-bottom: 12px;
}

.info-row {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-label {
  font-size: 13px;
  color: var(--color-text-tertiary);
  min-width: 60px;
  flex-shrink: 0;
}

.info-value {
  font-size: 14px;
  color: var(--color-text-primary);
  flex: 1;
}

.handle-info {
  padding: 16px;
  background: rgba(82, 196, 26, 0.05);
  border: 1px solid rgba(82, 196, 26, 0.2);
  border-radius: var(--radius-md);
  margin-bottom: 16px;
}

.handle-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #52c41a;
  margin-bottom: 8px;
}

.handle-content {
  font-size: 14px;
  color: var(--color-text-primary);
  line-height: 1.6;
}

.reject-info {
  padding: 12px;
  background: rgba(255, 77, 79, 0.05);
  border: 1px solid rgba(255, 77, 79, 0.2);
  border-radius: var(--radius-md);
  margin-bottom: 12px;
}

.reject-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #ff4d4f;
  margin-bottom: 8px;
}

.reject-content {
  font-size: 14px;
  color: var(--color-text-primary);
  line-height: 1.6;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
  background: rgba(0, 0, 0, 0.02);
  border-top: 1px solid var(--color-border);
}

.total-text {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.total-text strong {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-left: 8px;
}

.footer-actions {
  display: flex;
  gap: 12px;
}

.btn {
  padding: 10px 24px;
  font-size: 14px;
  font-weight: 600;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
  outline: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.btn-primary {
  background: var(--color-text-primary);
  color: #fff;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.btn-primary:hover {
  background: var(--color-accent-hover);
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.2);
  transform: translateY(-2px);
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

.pagination-wrapper {
  padding: 16px 20px;
  display: flex;
  justify-content: center;
}

.footer {
  padding: 80px 0 40px;
  background: var(--color-bg-secondary);
  border-top: 1px solid var(--color-border);
}

.footer-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 48px;
}

.footer-logo {
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -2px;
  color: var(--color-text-primary);
}

.footer-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 8px 0 0 0;
}

.footer-links {
  display: flex;
  gap: 32px;
}

.footer-links a {
  font-size: 14px;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
  padding: 8px 12px;
  border-radius: var(--radius-md);
}

.footer-links a:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
}

.footer-bottom {
  padding-top: 32px;
  border-top: 1px solid var(--color-border);
  text-align: center;
}

.footer-bottom p {
  font-size: 13px;
  color: var(--color-text-muted);
  margin: 0;
}

.detail-dialog :deep(.el-dialog) {
  border-radius: var(--radius-xl);
  overflow: hidden;
}

.detail-dialog :deep(.el-dialog__header) {
  background: var(--color-text-primary);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.detail-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.detail-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.detail-dialog :deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-section {
  padding: 16px;
  background: rgba(0, 0, 0, 0.02);
  border-radius: var(--radius-md);
}

.detail-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 12px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--color-border);
}

.detail-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 8px;
  font-size: 14px;
}

.detail-row:last-child {
  margin-bottom: 0;
}

.detail-row .label {
  color: var(--color-text-tertiary);
  min-width: 70px;
  flex-shrink: 0;
}

.detail-row .value {
  color: var(--color-text-primary);
  flex: 1;
}

.detail-row .value.mono {
  font-family: 'Courier New', monospace;
}

@media (max-width: 992px) {
  .header {
    left: 16px;
    right: 16px;
  }

  .card-footer {
    flex-direction: column;
    gap: 16px;
  }

  .footer-actions {
    width: 100%;
    justify-content: flex-end;
  }

  .status-progress {
    padding: 16px 8px;
  }

  .progress-line {
    width: 40px;
  }
}

@media (max-width: 768px) {
  .header-content {
    height: 56px;
  }

  .logo-subtitle {
    display: none;
  }

  .main {
    padding-top: 100px;
  }

  .tabs {
    flex-wrap: wrap;
  }

  .tab-btn {
    padding: 10px 14px;
    font-size: 13px;
    min-height: 44px;
    min-width: 44px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .tab-count {
    display: none;
  }

  .status-progress {
    flex-wrap: wrap;
    gap: 8px;
  }

  .progress-line {
    display: none;
  }

  .footer-content {
    flex-direction: column;
    gap: 32px;
  }

  .footer-links {
    flex-wrap: wrap;
  }
}

@media (max-width: 576px) {
  .header {
    left: 12px;
    right: 12px;
  }

  .back-btn span {
    display: none;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .status-badge {
    align-self: flex-start;
  }

  .product-info {
    flex-direction: column;
  }

  .product-image {
    width: 100%;
    height: 120px;
  }

  .product-image img {
    object-fit: contain;
  }
}
</style>
