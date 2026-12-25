<template>
  <div class="order-management">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><Goods /></el-icon>
        订单管理
      </h1>
      <p class="page-subtitle">共 {{ getTotalCount() }} 笔订单</p>
    </div>

    <div class="stats-grid">
      <div class="stat-card glass-card">
        <div class="stat-icon pending"><el-icon><Clock /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ getStatusCount('PENDING') }}</span>
          <span class="stat-label">待支付</span>
        </div>
      </div>
      <div class="stat-card glass-card">
        <div class="stat-icon confirmed"><el-icon><Box /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ getStatusCount('CONFIRMED') }}</span>
          <span class="stat-label">待发货</span>
        </div>
      </div>
      <div class="stat-card glass-card">
        <div class="stat-icon delivered"><el-icon><Van /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ getStatusCount('DELIVERED') }}</span>
          <span class="stat-label">待收货</span>
        </div>
      </div>
      <div class="stat-card glass-card">
        <div class="stat-icon completed"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ getStatusCount('COMPLETED') }}</span>
          <span class="stat-label">已完成</span>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="filter-section glass-card">
        <div class="filter-tabs">
          <div
            v-for="tab in orderTabs"
            :key="tab.value"
            :class="['filter-tab', { active: activeTab === tab.value }]"
            @click="handleTabChange(tab.value)"
          >
            {{ tab.label }}
            <span v-if="tab.count > 0" class="tab-count">{{ tab.count }}</span>
          </div>
        </div>
      </div>

      <div class="orders-container glass-card" v-loading="loading">
        <div v-if="orderList.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><Document /></el-icon>
          <p>暂无订单</p>
        </div>

        <div v-else class="order-list">
          <div
            v-for="(order, index) in orderList"
            :key="order.id"
            class="order-item"
            :style="{ animationDelay: `${index * 0.05}s` }"
          >
            <div class="order-image-section">
              <div class="product-images" v-if="order.items && order.items.length > 0">
                <div class="product-img" v-for="(item, idx) in order.items.slice(0, 4)" :key="idx">
                  <img :src="item.productImage" :alt="item.productName" />
                </div>
                <div class="product-count" v-if="order.items.length > 4">+{{ order.items.length - 4 }}</div>
              </div>
            </div>
            <div class="order-content">
              <div class="order-info">
                <div class="order-header">
                  <span class="order-no">{{ order.orderNo }}</span>
                  <span class="order-time">{{ formatTime(order.createdAt) }}</span>
                  <span :class="['status-tag', order.orderStatus?.toLowerCase()]">
                    {{ getOrderStatusText(order.orderStatus) }}
                  </span>
                </div>
                <div class="product-name" v-if="order.items && order.items.length > 0">
                  {{ order.items[0].productName }}
                  <span v-if="order.items.length > 1">等{{ order.items.length }}件商品</span>
                </div>
                <div class="user-row">
                  <el-avatar :size="18" :src="order.avatar || order.userAvatar">
                    {{ (order.nickname || order.username || 'U').charAt(0).toUpperCase() }}
                  </el-avatar>
                  <span class="username">{{ order.nickname || order.username || '用户' }}</span>
                </div>
              </div>
              <div class="order-side">
                <div class="order-price">¥{{ order.totalAmount }}</div>
                <div class="order-actions">
                  <el-button type="primary" link @click="handleView(order)">
                    <el-icon><View /></el-icon>
                    查看
                  </el-button>
                  <el-button
                    v-if="order.orderStatus === 'CONFIRMED'"
                    type="success" link
                    @click="openDeliverDialog(order)"
                  >
                    <el-icon><ChatDotRound /></el-icon>
                    去发货
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="pagination-wrapper" v-if="total > pageSize && activeTab === 'ALL'">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadOrders"
            @current-change="loadOrders"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="订单详情" width="600px" destroy-on-close class="order-dialog">
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-section">
          <h4 class="section-title">
            <el-icon><Document /></el-icon>
            订单信息
          </h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">订单号</span>
              <span class="detail-value mono">{{ currentOrder.orderNo }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">状态</span>
              <span :class="['status-badge', currentOrder.orderStatus?.toLowerCase()]">
                {{ getOrderStatusText(currentOrder.orderStatus) }}
              </span>
            </div>
            <div class="detail-item full">
              <span class="detail-label">创建时间</span>
              <span class="detail-value">{{ formatTime(currentOrder.createdAt) }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="section-title">
            <el-icon><Location /></el-icon>
            收货信息
          </h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">收货人</span>
              <span class="detail-value">{{ currentOrder.consignee || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">联系电话</span>
              <span class="detail-value">{{ currentOrder.consigneePhone || '-' }}</span>
            </div>
            <div class="detail-item full">
              <span class="detail-label">收货地址</span>
              <span class="detail-value">{{ currentOrder.address || '-' }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section" v-if="currentOrder.orderStatus === 'DELIVERED' || currentOrder.orderStatus === 'COMPLETED'">
          <h4 class="section-title">
            <el-icon><Van /></el-icon>
            物流信息
          </h4>
          <div class="detail-grid">
            <div class="detail-item">
              <span class="detail-label">快递公司</span>
              <span class="detail-value">{{ currentOrder.trackingCompany || '-' }}</span>
            </div>
            <div class="detail-item full">
              <span class="detail-label">快递单号</span>
              <span class="detail-value mono">{{ currentOrder.trackingNo || '-' }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section" v-if="currentOrder.orderItems && currentOrder.orderItems.length > 0">
          <h4 class="section-title">
            <el-icon><Goods /></el-icon>
            商品信息
          </h4>
          <div class="items-list">
            <div v-for="item in currentOrder.orderItems" :key="item.id" class="item-row">
              <span class="item-product">{{ item.productName }}</span>
              <span class="item-price">¥{{ item.price }} x {{ item.quantity }}</span>
              <span class="item-total">¥{{ item.totalPrice || (item.price * item.quantity).toFixed(2) }}</span>
            </div>
          </div>
          <div class="total-row">
            <span>合计</span>
            <span class="total-price">¥{{ currentOrder.totalAmount }}</span>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="deliverDialogVisible" title="订单发货" width="500px" destroy-on-close class="order-dialog">
      <el-form ref="deliverFormRef" :model="deliverForm" :rules="deliverRules" label-width="100px" class="deliver-form">
        <el-form-item label="发货仓库" prop="warehouseId">
          <el-select
            v-model="deliverForm.warehouseId"
            placeholder="请选择发货仓库"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="item in warehouseList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="快递公司" prop="trackingCompany">
          <el-select
            v-model="deliverForm.trackingCompany"
            placeholder="请选择快递公司"
            filterable
            style="width: 100%"
            @change="onCompanyChange"
          >
            <el-option
              v-for="item in expressCompanies"
              :key="item.name"
              :label="item.name"
              :value="item.name"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="快递单号" prop="trackingNo">
          <el-input v-model="deliverForm.trackingNo" placeholder="选择快递公司后自动生成" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="deliverDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleDeliver">
            <el-icon><Check /></el-icon>
            确认发货
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Goods,
  Clock,
  Box,
  Van,
  CircleCheck,
  Document,
  View,
  ChatDotRound,
  Location,
  Check
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const activeTab = ref('ALL')
const orderList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)
const statusCounts = reactive({
  PENDING: 0,
  CONFIRMED: 0,
  DELIVERED: 0,
  COMPLETED: 0,
  CANCELLED: 0
})

const orderTabs = ref([
  { label: '全部', value: 'ALL', count: 0 },
  { label: '待支付', value: 'PENDING', count: 0 },
  { label: '待发货', value: 'CONFIRMED', count: 0 },
  { label: '待收货', value: 'DELIVERED', count: 0 },
  { label: '已完成', value: 'COMPLETED', count: 0 },
  { label: '已取消', value: 'CANCELLED', count: 0 }
])

const getStatusCount = (status) => {
  return statusCounts[status] || 0
}

const getTotalCount = () => {
  return Object.values(statusCounts).reduce((sum, count) => sum + count, 0)
}

const updateTabCounts = () => {
  const totalCount = getTotalCount()
  orderTabs.value.forEach(tab => {
    if (tab.value === 'ALL') {
      tab.count = totalCount
    } else {
      tab.count = statusCounts[tab.value] || 0
    }
  })
}

const dialogVisible = ref(false)
const currentOrder = ref(null)

const warehouseList = ref([])
const deliverDialogVisible = ref(false)
const deliverForm = ref({
  orderId: null,
  trackingNo: '',
  trackingCompany: '',
  warehouseId: null
})
const deliverFormRef = ref(null)
const deliverRules = {
  warehouseId: [{ required: true, message: '请选择发货仓库', trigger: 'change' }],
  trackingNo: [{ required: true, message: '请输入快递单号', trigger: 'blur' }],
  trackingCompany: [{ required: true, message: '请选择快递公司', trigger: 'change' }]
}

const expressCompanies = [
  { name: '顺丰速运', prefix: 'SF', length: 13 },
  { name: '中通快递', prefix: '', length: 12 },
  { name: '圆通速递', prefix: 'YT', length: 13 },
  { name: '韵达速递', prefix: '', length: 13 },
  { name: '申通快递', prefix: '', length: 12 },
  { name: '极兔速递', prefix: 'JT', length: 13 },
  { name: '京东物流', prefix: 'JD', length: 13 },
  { name: '中国邮政 EMS', prefix: '', length: 13 },
  { name: '德邦快递', prefix: 'DPK', length: 12 }
]

const generateTrackingNo = (companyName) => {
  const exp = expressCompanies.find(e => e.name === companyName)
  if (!exp) return ''

  if (exp.name === '中国邮政 EMS') {
    return '1' + Math.random().toString().slice(2, 14)
  }
  if (exp.name === '京东物流') {
    return 'JDVB' + Math.random().toString().slice(2, 13)
  }

  const num = Math.random().toString().slice(2, 2 + exp.length)
  return exp.prefix + num
}

const onCompanyChange = (val) => {
  deliverForm.value.trackingCompany = val
  deliverForm.value.trackingNo = generateTrackingNo(val)
}

const getOrderStatusText = (status) => {
  const texts = {
    'PENDING': '待支付',
    'CONFIRMED': '待发货',
    'DELIVERED': '待收货',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return texts[status] || status
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

const handleTabChange = (tab) => {
  activeTab.value = tab
  pageNum.value = 1
  loadOrders()
}

const loadOrders = async () => {
  loading.value = true
  try {
    const params = {
      page: pageNum.value,
      size: pageSize.value
    }
    if (activeTab.value !== 'ALL') {
      params.status = activeTab.value
    }
    const res = await request({
      url: '/seller/orders',
      method: 'get',
      params
    })
    orderList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadStatusCounts = async () => {
  try {
    const res = await request({ url: '/seller/dashboard/order-status', method: 'get' })
    if (res.data) {
      res.data.forEach(item => {
        statusCounts[item.status] = item.count || 0
      })
      updateTabCounts()
    }
  } catch (e) {
    console.error(e)
  }
}

const handleView = async (row) => {
  try {
    const res = await request({ url: `/seller/orders/${row.id}`, method: 'get' })
    currentOrder.value = res.data
    dialogVisible.value = true
  } catch (e) {
    console.error(e)
  }
}

const loadWarehouseList = async () => {
  try {
    const res = await request({ url: '/warehouses', method: 'get' })
    warehouseList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

const openDeliverDialog = (row) => {
  deliverForm.value.orderId = row.id
  deliverForm.value.trackingNo = ''
  deliverForm.value.trackingCompany = ''
  deliverForm.value.warehouseId = null
  deliverDialogVisible.value = true
}

const handleDeliver = async () => {
  if (!deliverFormRef.value) return

  await deliverFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await request({
          url: `/seller/orders/${deliverForm.value.orderId}/deliver`,
          method: 'post', data: {
            trackingNo: deliverForm.value.trackingNo,
            trackingCompany: deliverForm.value.trackingCompany,
            warehouseId: deliverForm.value.warehouseId
          }
        })
        ElMessage.success('发货成功')
        deliverDialogVisible.value = false
        loadOrders()
        loadStatusCounts()
      } catch (e) {
        console.error(e)
        ElMessage.error('发货失败')
      }
    }
  })
}

onMounted(() => {
  loadOrders()
  loadStatusCounts()
  loadWarehouseList()
})
</script>

<style scoped>
.order-management {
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  padding: 24px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all var(--transition-fast);
  border: 1px solid var(--color-border);
  cursor: pointer;
}

.stat-card:hover {
  transform: translateY(-2px);
  border-color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #666 100%);
}

.stat-icon.pending {
  background: linear-gradient(135deg, #f59e0b, #d97706);
}

.stat-icon.confirmed {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
}

.stat-icon.delivered {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
}

.stat-icon.completed {
  background: linear-gradient(135deg, #22c55e, #16a34a);
}

.stat-icon .el-icon {
  font-size: 26px;
  color: #fff;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 32px;
  font-weight: 800;
  color: var(--color-text-primary);
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-tertiary);
  font-weight: 500;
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

.orders-container {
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

.order-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.order-item {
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

.order-item:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(102, 126, 234, 0.2);
  border-color: rgba(102, 126, 234, 0.3);
}

.order-image-section {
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

.product-count {
  width: 45px;
  height: 45px;
  border-radius: 6px;
  background: rgba(102, 126, 234, 0.15);
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  color: #667eea;
  font-weight: 600;
}

.order-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 8px 10px 10px 10px;
  gap: 8px;
}

.order-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-header {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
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

.status-tag {
  font-size: 9px;
  padding: 2px 6px;
  border-radius: 6px;
  font-weight: 600;
}

.status-tag.pending {
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.status-tag.confirmed {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.status-tag.delivered {
  background: rgba(139, 92, 246, 0.1);
  color: #8b5cf6;
}

.status-tag.completed {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.status-tag.cancelled {
  background: rgba(153, 153, 153, 0.1);
  color: #999;
  text-decoration: line-through;
}

.product-name {
  font-size: 12px;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-name span {
  color: var(--color-text-tertiary);
  font-size: 10px;
}

.user-row {
  display: flex;
  align-items: center;
  gap: 4px;
}

.username {
  font-size: 11px;
  color: var(--color-text-secondary);
}

.order-side {
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  align-items: flex-end;
  gap: 4px;
  min-width: 70px;
}

.order-price {
  font-size: 14px;
  font-weight: 700;
  color: #f5576c;
}

.order-actions {
  display: flex;
  gap: 4px;
}

.order-actions .el-button {
  padding: 4px 6px;
  font-size: 11px;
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

.order-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  background: var(--color-bg-primary);
}

.order-dialog :deep(.el-dialog__header) {
  background: var(--color-bg-secondary);
  padding: 18px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.order-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 600;
  font-size: 16px;
}

.order-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
}

.order-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--color-text-primary);
}

.order-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.order-detail {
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

.status-badge {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 10px;
  font-weight: 600;
  width: fit-content;
}

.status-badge.pending {
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.status-badge.confirmed {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.status-badge.delivered {
  background: rgba(139, 92, 246, 0.1);
  color: #8b5cf6;
}

.status-badge.completed {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.status-badge.cancelled {
  background: rgba(153, 153, 153, 0.1);
  color: #999;
}

.items-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.item-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px dashed var(--color-border);
}

.item-row:last-child {
  border-bottom: none;
}

.item-product {
  flex: 1;
  font-size: 13px;
  color: var(--color-text-primary);
}

.item-price {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin: 0 16px;
}

.item-total {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  min-width: 80px;
  text-align: right;
}

.total-row {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--color-border);
  font-size: 14px;
  color: var(--color-text-secondary);
}

.total-price {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.deliver-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--color-text-primary);
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1024px) {
  .order-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }

  .detail-item.full {
    grid-column: span 1;
  }
}
</style>
