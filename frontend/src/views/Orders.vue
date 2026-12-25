<template>
  <div class="orders-page">
    <!-- Header -->
    <header class="header glass">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">Designer Toy Mall</span>
        </div>

        <button class="back-btn" @click="handleGoBack">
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
            <el-icon><ShoppingBag /></el-icon>
            我的订单
          </h1>
        </div>

        <!-- Order Tabs -->
        <div class="tabs-wrapper glass">
          <div class="tabs">
            <button 
              v-for="tab in tabs" 
              :key="tab.value"
              class="tab-btn"
              :class="{ 'active': activeTab === tab.value }"
              @click="activeTab = tab.value; loadOrders()"
            >
              {{ tab.label }} <span class="tab-badge">{{ statusCounts[tab.value === null ? 'ALL' : tab.value] || 0 }}</span>
            </button>
          </div>
        </div>

        <!-- Order List -->
        <div class="orders-list" v-loading="loading">
          <div v-if="orderList.length === 0" class="empty-orders glass-card">
            <el-icon class="empty-icon"><ShoppingBag /></el-icon>
            <p>暂无订单</p>
            <button class="btn btn-primary" @click="$router.push('/products')">去购物</button>
          </div>

          <template v-else>
            <div 
              v-for="order in orderList" 
              :key="order.id" 
              class="order-card glass-card"
            >
              <div class="order-header" @click="handleViewOrder(order)">
                <div class="order-info">
                  <span class="order-no">订单号：{{ order.orderNo }}</span>
                  <span class="order-time">{{ order.createdAt }}</span>
                </div>
                <div class="order-status" :class="`status-${getStatusCode(order.orderStatus)}`">
                  {{ getStatusText(order.orderStatus) }}
                </div>
              </div>

              <div class="order-items">
                <div v-for="item in order.orderItems" :key="item.id" class="order-item">
                  <div class="item-image" @click="goToProduct(item.productId)">
                    <img :src="item.productImage" :alt="item.productName" />
                  </div>
                  <div class="item-info">
                    <h4 class="item-name" @click="goToProduct(item.productId)">{{ item.productName }}</h4>
                    <div class="item-meta">
                      <span class="item-price">¥{{ item.price }}</span>
                      <span class="item-quantity">x{{ item.quantity }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <div class="order-footer">
                <div class="order-total">
                  <span class="total-label">订单金额：</span>
                  <span class="total-price">¥{{ order.payAmount }}</span>
                </div>
                <div class="order-actions">
                  <button
                    class="btn btn-outline btn-sm"
                    @click.stop="handleViewOrder(order)"
                  >
                    查看详情
                  </button>
                  <button
                    v-if="getStatusText(order.orderStatus) === '待付款'"
                    class="btn btn-outline btn-sm"
                    @click.stop="openCancelOrderDialog(order.id)"
                  >
                    取消订单
                  </button>
                  <button
                    v-if="getStatusText(order.orderStatus) === '待付款'"
                    class="btn btn-primary btn-sm"
                    @click.stop="handlePay(order)"
                  >
                    去付款
                  </button>
                  <button
                    v-if="getStatusText(order.orderStatus) === '待发货'"
                    class="btn btn-outline btn-sm"
                    @click.stop="handleApplyAfterSales(order)"
                  >
                    申请售后
                  </button>
                  <button
                    v-if="getStatusText(order.orderStatus) === '待收货'"
                    class="btn btn-primary btn-sm"
                    @click.stop="openConfirmReceiptDialog(order.id)"
                  >
                    确认收货
                  </button>
                  <button
                    v-if="getStatusText(order.orderStatus) === '待收货'"
                    class="btn btn-outline btn-sm"
                    @click.stop="handleApplyAfterSales(order)"
                  >
                    申请售后
                  </button>
                  <button
                    v-if="getStatusText(order.orderStatus) === '已完成'"
                    class="btn btn-outline btn-sm"
                    @click.stop="handleApplyAfterSales(order)"
                  >
                    申请售后
                  </button>
                  <button
                    v-if="order.trackingNo"
                    class="btn btn-primary btn-sm"
                    @click.stop="handleViewTracking(order)"
                  >
                    查看物流
                  </button>
                  <button
                    v-if="getStatusText(order.orderStatus) === '已完成'"
                    class="btn btn-primary btn-sm"
                    @click.stop="handleOpenReview(order, order.orderItems[0])"
                  >
                    去评价
                  </button>
                </div>
              </div>
            </div>

            <el-pagination
              v-model:current-page="pageNum"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[5, 10, 20]"
              layout="total, sizes, prev, pager, next"
              @current-change="loadOrders"
              @size-change="loadOrders"
              class="pagination"
            />
          </template>
        </div>
      </div>
    </main>

    <!-- 支付弹窗 -->
    <el-dialog
      v-model="paymentDialogVisible"
      title="订单支付"
      width="500px"
      :close-on-click-modal="false"
      class="pay-dialog"
    >
      <div class="pay-content" v-if="currentOrderAmount">
        <div class="pay-amount">
          <span class="pay-label">应付金额</span>
          <span class="pay-value">¥{{ currentOrderAmount }}</span>
        </div>

        <div class="payment-methods">
          <div
            class="payment-method"
            :class="{ active: selectedPaymentMethod === 'wechat' }"
            @click="selectedPaymentMethod = 'wechat'"
          >
            <div class="method-icon wechat">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M8.5,14.5A1.5,1.5 0 0,1 7,13A1.5,1.5 0 0,1 8.5,11.5A1.5,1.5 0 0,1 10,13A1.5,1.5 0 0,1 8.5,14.5M15.5,14.5A1.5,1.5 0 0,1 14,13A1.5,1.5 0 0,1 15.5,11.5A1.5,1.5 0 0,1 17,13A1.5,1.5 0 0,1 15.5,14.5M12,2C6.5,2 2,6 2,11C2,13.5 3.2,15.8 5.1,17.4C5,18.2 4.5,20.2 4.5,20.2C4.5,20.2 6.8,19.3 7.8,18.7C9.1,19.2 10.5,19.5 12,19.5C17.5,19.5 22,15.5 22,10.5C22,5.5 17.5,2 12,2Z"/>
              </svg>
            </div>
            <span class="method-name">微信支付</span>
            <div class="check-icon" v-if="selectedPaymentMethod === 'wechat'">
              <el-icon><Check /></el-icon>
            </div>
          </div>

          <div
            class="payment-method"
            :class="{ active: selectedPaymentMethod === 'alipay' }"
            @click="selectedPaymentMethod = 'alipay'"
          >
            <div class="method-icon alipay">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M12,2C6.48,2 2,6.48 2,12C2,17.52 6.48,22 12,22C17.52,22 22,17.52 22,12C22,6.48 17.52,2 12,2M12,20C7.59,20 4,16.41 4,12C4,7.59 7.59,4 12,4C16.41,4 20,7.59 20,12C20,16.41 16.41,20 12,20M12.5,7H11V13L16.2,16.2L17,14.9L12.5,12.2V7Z"/>
              </svg>
            </div>
            <span class="method-name">支付宝</span>
            <div class="check-icon" v-if="selectedPaymentMethod === 'alipay'">
              <el-icon><Check /></el-icon>
            </div>
          </div>
        </div>

        <div class="qr-code-section" v-if="selectedPaymentMethod">
          <div class="qr-code-wrapper">
            <img
              :src="selectedPaymentMethod === 'wechat' ? '/payment/wechat-pay.png' : '/payment/alipay.png'"
              :alt="selectedPaymentMethod === 'wechat' ? '微信支付码' : '支付宝收款码'"
              class="qr-code"
            />
          </div>
          <p class="qr-code-tip">
            请使用{{ selectedPaymentMethod === 'wechat' ? '微信' : '支付宝' }}扫一扫完成支付
          </p>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="paymentDialogVisible = false">取消支付</el-button>
          <el-button
            @click="confirmPayment"
            class="confirm-btn"
            :disabled="!selectedPaymentMethod"
          >
            确认支付
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 售后申请弹窗 -->
    <el-dialog
      v-model="afterSalesDialogVisible"
      title="申请售后"
      width="500px"
      :close-on-click-modal="false"
      class="after-sales-dialog"
    >
      <div class="after-sales-form" v-if="currentAfterSalesOrder">
        <div class="form-product-info">
          <img :src="currentAfterSalesOrder.productImage" :alt="currentAfterSalesOrder.productName" class="product-thumb" />
          <div class="product-detail">
            <h4>{{ currentAfterSalesOrder.productName }}</h4>
            <p>¥{{ currentAfterSalesOrder.price }} x {{ currentAfterSalesOrder.quantity }}</p>
          </div>
        </div>

        <el-form :model="afterSalesForm" :rules="afterSalesRules" ref="afterSalesFormRef" label-position="top">
          <el-form-item label="服务类型" prop="type">
            <el-select v-model="afterSalesForm.type" placeholder="请选择服务类型" style="width: 100%;">
              <el-option label="仅退款" value="REFUND" />
              <el-option label="退货退款" value="RETURN" />
              <el-option label="换货" value="EXCHANGE" />
            </el-select>
          </el-form-item>

          <el-form-item label="申请原因" prop="reason">
            <el-input
              v-model="afterSalesForm.reason"
              type="textarea"
              :rows="3"
              placeholder="请简述申请原因"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="详细说明（选填）">
            <el-input
              v-model="afterSalesForm.description"
              type="textarea"
              :rows="2"
              placeholder="如有补充说明请填写"
              maxlength="500"
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="afterSalesDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitAfterSales" :loading="submitting">提交申请</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 订单详情弹窗 -->
    <el-dialog
      v-model="orderDetailDialogVisible"
      title="订单详情"
      width="600px"
      :close-on-click-modal="false"
      class="order-detail-dialog"
    >
      <div class="order-detail" v-if="currentOrderDetail">
        <div class="detail-section">
          <h4 class="section-title">订单信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">订单编号</span>
              <span class="info-value">{{ currentOrderDetail.orderNo }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">订单状态</span>
              <span class="info-value status-text" :class="`status-${getStatusCode(currentOrderDetail.orderStatus)}`">
                {{ getStatusText(currentOrderDetail.orderStatus) }}
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">下单时间</span>
              <span class="info-value">{{ currentOrderDetail.createdAt }}</span>
            </div>
            <div class="info-item" v-if="currentOrderDetail.payTime">
              <span class="info-label">支付时间</span>
              <span class="info-value">{{ currentOrderDetail.payTime }}</span>
            </div>
            <div class="info-item" v-if="currentOrderDetail.deliveryTime">
              <span class="info-label">发货时间</span>
              <span class="info-value">{{ currentOrderDetail.deliveryTime }}</span>
            </div>
            <div class="info-item" v-if="currentOrderDetail.receiveTime">
              <span class="info-label">收货时间</span>
              <span class="info-value">{{ currentOrderDetail.receiveTime }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section" v-if="currentOrderDetail.trackingNo">
          <h4 class="section-title">物流信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">物流公司</span>
              <span class="info-value">{{ currentOrderDetail.trackingCompany || '未知' }}</span>
            </div>
            <div class="info-item full-width">
              <span class="info-label">物流单号</span>
              <span class="info-value tracking-no">{{ currentOrderDetail.trackingNo }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="section-title">商品信息</h4>
          <div class="product-list">
            <div v-for="item in currentOrderDetail.orderItems" :key="item.id" class="detail-product-item">
              <img :src="item.productImage" :alt="item.productName" class="detail-product-image" @click="goToProduct(item.productId)" />
              <div class="detail-product-info">
                <span class="detail-product-name" @click="goToProduct(item.productId)">{{ item.productName }}</span>
                <span class="detail-product-price">¥{{ item.price }} x {{ item.quantity }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4 class="section-title">收货信息</h4>
          <div class="info-grid">
            <div class="info-item full-width">
              <span class="info-label">收货地址</span>
              <span class="info-value">{{ currentOrderDetail.address || '未填写' }}</span>
            </div>
            <div class="info-item" v-if="currentOrderDetail.remark">
              <span class="info-label">订单备注</span>
              <span class="info-value">{{ currentOrderDetail.remark }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section total-section">
          <div class="total-row">
            <span>商品金额</span>
            <span>¥{{ currentOrderDetail.totalAmount }}</span>
          </div>
          <div class="total-row" v-if="currentOrderDetail.freightAmount > 0">
            <span>运费</span>
            <span>+ ¥{{ currentOrderDetail.freightAmount }}</span>
          </div>
          <div class="total-row" v-if="currentOrderDetail.discountAmount > 0">
            <span>优惠</span>
            <span>- ¥{{ currentOrderDetail.discountAmount }}</span>
          </div>
          <div class="total-row final-total">
            <span>实付金额</span>
            <span class="final-price">¥{{ currentOrderDetail.payAmount }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="orderDetailDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 确认收货弹窗 -->
    <el-dialog
      v-model="confirmReceiptDialogVisible"
      title="确认收货"
      width="420px"
      :close-on-click-modal="false"
      class="confirm-receipt-dialog"
    >
      <div class="confirm-receipt-content">
        <div class="confirm-icon">
          <el-icon><Check /></el-icon>
        </div>
        <p class="confirm-text">确认已收到商品吗？</p>
        <p class="confirm-subtext">请确保您已收到商品且商品完好无损</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn btn-outline" @click="confirmReceiptDialogVisible = false">取消</button>
          <button class="btn btn-primary" @click="handleConfirmReceipt">确认收货</button>
        </div>
      </template>
    </el-dialog>

    <!-- 取消订单弹窗 -->
    <el-dialog
      v-model="cancelOrderDialogVisible"
      title="取消订单"
      width="420px"
      :close-on-click-modal="false"
      class="cancel-order-dialog"
    >
      <div class="confirm-receipt-content">
        <div class="confirm-icon warning">
          <el-icon><Warning /></el-icon>
        </div>
        <p class="confirm-text">确定要取消订单吗？</p>
        <p class="confirm-subtext">取消后订单将无法恢复</p>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn btn-outline" @click="cancelOrderDialogVisible = false">取消</button>
          <button class="btn btn-danger" @click="handleConfirmCancel">确认取消</button>
        </div>
      </template>
    </el-dialog>

    <!-- Review Dialog -->
    <ReviewDialog
      v-model="reviewDialogVisible"
      v-if="currentReviewItem"
      :product-id="currentReviewItem.productId"
      :product-name="currentReviewItem.productName"
      :product-image="currentReviewItem.productImage"
      :product-price="currentReviewItem.productPrice"
      :product-quantity="currentReviewItem.productQuantity"
      :order-id="currentReviewItem.orderId"
      @success="handleReviewSuccess"
    />

    <!-- 物流详情弹窗 -->
    <TrackingDetail
      :visible="trackingDialogVisible"
      :order-id="currentTrackingOrderId"
      @close="trackingDialogVisible = false"
    />
  </div>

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
          <a @click="$router.push('/after-sales')">售后服务</a>
          <a @click="$router.push('/profile')">个人中心</a>
        </div>
      </div>
      <div class="footer-bottom">
        <p>&copy; 2024 Designer Toy Mall. All rights reserved.</p>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ShoppingBag, Check, Wallet, Warning, Van } from '@element-plus/icons-vue'
import { getOrderList, payOrder, confirmReceive, cancelOrder, getOrderDetail } from '@/api/order'
import { createAfterSales } from '@/api/afterSales'
import ReviewDialog from '@/components/ReviewDialog.vue'
import TrackingDetail from './TrackingDetail.vue'

const router = useRouter()
const route = useRoute()

// 返回按钮逻辑
const handleGoBack = () => {
  // 检查是否是从商品详情页立即购买后支付成功的
  const returnToProduct = sessionStorage.getItem('returnToProduct')
  if (returnToProduct) {
    // 清除标记
    sessionStorage.removeItem('returnToProduct')
    // 标记是从订单页回到商品详情页的
    sessionStorage.setItem('justBackFromOrder', 'true')
    // 返回商品详情页，使用 replace 替换历史记录
    router.replace(`/product/${returnToProduct}`)
  } else if (sessionStorage.getItem('fromPayment') === 'true') {
    // 从购物车支付成功的，返回首页
    sessionStorage.removeItem('fromPayment')
    router.replace('/')
  } else if (window.history.length > 1) {
    // 其他情况正常返回
    router.go(-1)
  } else {
    router.replace('/')
  }
}

const tabs = [
  { label: '全部订单', value: null },
  { label: '待付款', value: 0 },
  { label: '待发货', value: 1 },
  { label: '待收货', value: 2 },
  { label: '已完成', value: 3 }
]

const activeTab = ref(null)
const orderList = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const statusCounts = ref({ ALL: 0, 0: 0, 1: 0, 2: 0, 3: 0, 4: 0 })

// 支付相关
const paymentDialogVisible = ref(false)
const selectedPaymentMethod = ref('')
const currentOrderId = ref(null)
const currentOrderAmount = ref(0)

// 售后相关
const afterSalesDialogVisible = ref(false)
const currentAfterSalesOrder = ref(null)
const afterSalesFormRef = ref(null)
const submitting = ref(false)
const afterSalesForm = reactive({
  type: '',
  reason: '',
  description: ''
})
const afterSalesRules = {
  type: [{ required: true, message: '请选择服务类型', trigger: 'change' }],
  reason: [{ required: true, message: '请输入申请原因', trigger: 'blur' }]
}

// 订单详情相关
const orderDetailDialogVisible = ref(false)
const currentOrderDetail = ref(null)

// 确认收货弹窗
const confirmReceiptDialogVisible = ref(false)
const confirmReceiptOrderId = ref(null)

// 取消订单弹窗
const cancelOrderDialogVisible = ref(false)
const cancelOrderId = ref(null)

// 评价弹窗
const reviewDialogVisible = ref(false)
const currentReviewItem = ref(null)

// 物流详情弹窗
const trackingDialogVisible = ref(false)
const currentTrackingOrderId = ref(null)

onMounted(async () => {
  // 检查URL参数是否有orderId，如果有则显示支付弹窗
  const orderId = route.query.orderId
  const paid = route.query.paid
  
  if (orderId && !paid) {
    currentOrderId.value = orderId
    // 清除 URL 中的 orderId 参数
    router.replace({ query: { ...route.query, orderId: undefined } })
    // 获取订单详情以显示正确的支付金额
    try {
      const orderDetail = await getOrderDetail(orderId)
      currentOrderAmount.value = orderDetail.data.payAmount
      // 只有当订单状态为待付款时才显示支付弹窗
      if (orderDetail.data.orderStatus === 'PENDING') {
        selectedPaymentMethod.value = ''
        paymentDialogVisible.value = true
      }
    } catch (e) {
      console.error('获取订单详情失败:', e)
      currentOrderAmount.value = 0
    }
  }
  await loadOrders()
})

const loadOrders = async () => {
  loading.value = true
  try {
    // 状态映射：前端tab索引 -> 后端状态字符串
    const statusMap = {
      0: 'PENDING',    // 待付款
      1: 'CONFIRMED',  // 待发货
      2: 'DELIVERED',  // 待收货
      3: 'COMPLETED',  // 已完成
      4: 'CANCELLED'   // 已取消
    }
    
    // 先获取所有订单来计算状态数量
    const allOrdersRes = await getOrderList({ pageNum: 1, pageSize: 1000 })
    const allOrders = allOrdersRes.data.records
    
    // 计算各状态数量
    const counts = { ALL: 0, 0: 0, 1: 0, 2: 0, 3: 0, 4: 0 }
    allOrders.forEach(order => {
      counts.ALL++
      const statusCode = getStatusText(order.orderStatus) === '待付款' ? 0 : 
                        getStatusText(order.orderStatus) === '待发货' ? 1 :
                        getStatusText(order.orderStatus) === '待收货' ? 2 :
                        getStatusText(order.orderStatus) === '已完成' ? 3 :
                        getStatusText(order.orderStatus) === '已取消' ? 4 : null
      if (statusCode !== null) {
        counts[statusCode]++
      }
    })
    statusCounts.value = counts
    
    // 然后获取当前分页数据
    const res = await getOrderList({
      status: activeTab.value === null ? '' : statusMap[activeTab.value],
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    orderList.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const getStatusText = (status) => {
  const statusMap = {
    'PENDING': 0,    // 待付款
    'CONFIRMED': 1,  // 待发货
    'DELIVERED': 2,  // 待收货
    'COMPLETED': 3,  // 已完成
    'CANCELLED': 4   // 已取消
  }
  const texts = { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消' }
  const statusCode = statusMap[status] !== undefined ? statusMap[status] : status
  return texts[statusCode] || '未知'
}

const getStatusCode = (status) => {
  const statusMap = {
    'PENDING': 0,
    'CONFIRMED': 1,
    'DELIVERED': 2,
    'COMPLETED': 3,
    'CANCELLED': 4
  }
  return statusMap[status] !== undefined ? statusMap[status] : status
}

const handleViewOrder = async (order) => {
  try {
    const res = await getOrderDetail(order.id)
    currentOrderDetail.value = res.data
    orderDetailDialogVisible.value = true
  } catch (e) {
    console.error('获取订单详情失败:', e)
    ElMessage.error('获取订单详情失败')
  }
}

const goToProduct = (productId) => {
  router.push(`/product/${productId}`)
}

const handlePay = async (order) => {
  currentOrderId.value = order.id
  currentOrderAmount.value = order.payAmount
  selectedPaymentMethod.value = ''
  paymentDialogVisible.value = true
}

const confirmPayment = async () => {
  if (!selectedPaymentMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }

  try {
    await payOrder(currentOrderId.value, { payType: selectedPaymentMethod.value })
    ElMessage.success('支付成功')
    paymentDialogVisible.value = false
    await loadOrders()
  } catch (e) {
    console.error(e)
    ElMessage.error('支付失败，请稍后重试')
  }
}

const openConfirmReceiptDialog = (id) => {
  confirmReceiptOrderId.value = id
  confirmReceiptDialogVisible.value = true
}

const handleConfirmReceipt = async () => {
  try {
    await confirmReceive(confirmReceiptOrderId.value)
    ElMessage.success('确认收货成功')
    confirmReceiptDialogVisible.value = false
    await loadOrders()
  } catch (e) {
    console.error(e)
    ElMessage.error('确认收货失败')
  }
}

const openCancelOrderDialog = (id) => {
  cancelOrderId.value = id
  cancelOrderDialogVisible.value = true
}

const handleConfirmCancel = async () => {
  try {
    await cancelOrder(cancelOrderId.value, { reason: '其他' })
    ElMessage.success('订单已取消')
    cancelOrderDialogVisible.value = false
    await loadOrders()
  } catch (e) {
    console.error(e)
    ElMessage.error('取消订单失败')
  }
}

const handleApplyAfterSales = (order) => {
  currentAfterSalesOrder.value = order.orderItems[0]
  afterSalesForm.type = ''
  afterSalesForm.reason = ''
  afterSalesForm.description = ''
  afterSalesDialogVisible.value = true
}

const submitAfterSales = async () => {
  if (!afterSalesFormRef.value) return
  await afterSalesFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await createAfterSales({
          orderId: currentAfterSalesOrder.value.orderId,
          productId: currentAfterSalesOrder.value.productId,
          type: afterSalesForm.type,
          reason: afterSalesForm.reason,
          description: afterSalesForm.description,
          amount: currentAfterSalesOrder.value.price * currentAfterSalesOrder.value.quantity
        })
        ElMessage.success('售后申请已提交')
        afterSalesDialogVisible.value = false
        await loadOrders()
      } catch (e) {
        console.error(e)
        ElMessage.error('提交失败，请稍后重试')
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleOpenReview = (order, item) => {
  currentReviewItem.value = {
    orderId: order.id,
    productId: item.productId,
    productName: item.productName,
    productImage: item.productImage,
    productPrice: item.price,
    productQuantity: item.quantity
  }
  reviewDialogVisible.value = true
}

const handleReviewSuccess = () => {
  loadOrders()
}

const handleViewTracking = (order) => {
  currentTrackingOrderId.value = order.id
  trackingDialogVisible.value = true
}
</script>

<style scoped>
.orders-page {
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

/* Tabs */
.tabs-wrapper {
  padding: 8px;
  border-radius: var(--radius-lg);
  margin-bottom: 24px;
}

.tabs {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tab-btn {
  padding: 10px 20px;
  background: transparent;
  border: 1px solid transparent;
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  gap: 8px;
}

.tab-btn:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
}

.tab-btn.active {
  color: var(--color-bg-primary);
  background: var(--color-text-primary);
  border-color: var(--color-text-primary);
  font-weight: 600;
}

.tab-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 6px;
  margin-left: 6px;
  background: rgba(255, 255, 255, 0.2);
  color: var(--color-bg-primary);
  font-size: 11px;
  font-weight: 600;
  border-radius: 9px;
  line-height: 1;
}

.tab-btn.active .tab-badge {
  background: rgba(255, 255, 255, 0.95);
  color: var(--color-text-primary);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.tab-btn:not(.active) .tab-badge {
  background: var(--color-bg-glass);
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
}

.tab-btn:not(.active):hover .tab-badge {
  background: var(--color-bg-glass-hover);
  color: var(--color-text-primary);
}

/* Empty Orders */
.empty-orders {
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

.empty-orders p {
  font-size: 16px;
  color: var(--color-text-secondary);
  margin-bottom: 24px;
}

/* Order Card */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  overflow: hidden;
}

.order-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: var(--color-bg-glass);
  border-bottom: 1px solid var(--color-border);
}

.order-info {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.order-no {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.order-time {
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.order-status {
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.status-0 {
  background: rgba(255, 193, 7, 0.15);
  color: #ffc107;
}

.status-1 {
  background: rgba(33, 150, 243, 0.15);
  color: #2196f3;
}

.status-2 {
  background: rgba(156, 39, 176, 0.15);
  color: #9c27b0;
}

.status-3 {
  background: rgba(76, 175, 80, 0.15);
  color: #4caf50;
}

.status-4 {
  background: rgba(158, 158, 158, 0.15);
  color: #9e9e9e;
}

/* Order Items */
.order-items {
  padding: 20px;
}

.order-item {
  display: flex;
  gap: 16px;
  padding: 12px 0;
  border-bottom: 1px solid var(--color-border);
}

.order-item:last-child {
  border-bottom: none;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-md);
  overflow: hidden;
  flex-shrink: 0;
  cursor: pointer;
  background: var(--color-bg-tertiary);
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-base);
}

.item-image:hover img {
  transform: scale(1.05);
}

.item-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.item-name {
  font-size: 15px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
  cursor: pointer;
  transition: color var(--transition-fast);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-name:hover {
  color: var(--color-accent-hover);
}

.item-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.item-price {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.item-quantity {
  font-size: 13px;
  color: var(--color-text-tertiary);
}

/* Order Footer */
.order-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: var(--color-bg-glass);
  border-top: 1px solid var(--color-border);
}

.order-total {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.total-label {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.total-price {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.order-actions {
  display: flex;
  gap: 12px;
}

/* Pagination */
.pagination {
  justify-content: center;
  margin-top: 32px;
}

/* Buttons */
.btn {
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

/* Payment Dialog Styles */
.pay-dialog :deep(.el-dialog) {
  border-radius: var(--radius-xl);
  overflow: hidden;
}

.pay-dialog :deep(.el-dialog__header) {
  background: var(--color-text-primary);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.pay-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.pay-dialog :deep(.el-dialog__body) {
  padding: 32px;
}

.pay-dialog :deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

.pay-content {
  text-align: center;
}

.pay-amount {
  text-align: center;
  margin-bottom: 24px;
}

.pay-label {
  display: block;
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
}

.pay-value {
  font-size: 36px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.payment-methods {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 20px;
}

.payment-method {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  border-radius: var(--radius-lg);
  border: 2px solid var(--color-border);
  background: var(--color-bg-glass);
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}

.payment-method:hover {
  border-color: var(--color-border-hover);
  transform: translateY(-2px);
}

.payment-method.active {
  border-color: var(--color-text-primary);
  background: rgba(255, 255, 255, 0.1);
}

.method-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.method-icon svg {
  width: 24px;
  height: 24px;
}

.method-icon.wechat {
  background: #07c160;
  color: #fff;
}

.method-icon.alipay {
  background: #1677ff;
  color: #fff;
}

.method-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  flex: 1;
}

.check-icon {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--color-text-primary);
}

.qr-code-section {
  text-align: center;
  padding: 24px;
  background: var(--color-bg-glass);
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border);
}

.qr-code-wrapper {
  width: 280px;
  height: auto;
  margin: 0 auto 16px;
}

.qr-code {
  width: 100%;
  height: auto;
  object-fit: contain;
  border-radius: var(--radius-md);
}

.qr-code-tip {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0;
}

.dialog-footer {
  display: flex;
  justify-content: center;
  gap: 24px;
}

.pay-dialog :deep(.confirm-btn) {
  background: #000000 !important;
  border-color: #000000 !important;
  color: #fff !important;
}

.pay-dialog :deep(.confirm-btn:hover:not(:disabled)) {
  background: #333333 !important;
  border-color: #333333 !important;
}

/* After-Sales Dialog Styles */
.after-sales-dialog :deep(.el-dialog) {
  border-radius: var(--radius-xl);
  overflow: hidden;
}

.after-sales-dialog :deep(.el-dialog__header) {
  background: var(--color-text-primary);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.after-sales-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.after-sales-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.after-sales-dialog :deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

.confirm-receipt-dialog :deep(.el-dialog) {
  border-radius: var(--radius-xl);
  overflow: hidden;
}

.confirm-receipt-dialog :deep(.el-dialog__header) {
  background: var(--color-text-primary);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.confirm-receipt-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.confirm-receipt-dialog :deep(.el-dialog__body) {
  padding: 32px;
}

.confirm-receipt-dialog :deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

.confirm-receipt-content {
  text-align: center;
}

.confirm-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 20px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  justify-content: center;
}

.confirm-icon .el-icon {
  font-size: 32px;
  color: var(--color-text-primary);
}

.confirm-text {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.confirm-subtext {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0;
}

.confirm-icon.warning {
  background: rgba(231, 76, 60, 0.1);
}

.confirm-icon.warning .el-icon {
  color: #e74c3c;
}

.cancel-order-dialog :deep(.el-dialog) {
  border-radius: var(--radius-xl);
  overflow: hidden;
}

.cancel-order-dialog :deep(.el-dialog__header) {
  background: var(--color-text-primary);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.cancel-order-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.cancel-order-dialog :deep(.el-dialog__body) {
  padding: 32px;
}

.cancel-order-dialog :deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

.btn-danger {
  background: #e74c3c;
  color: #fff;
}

.btn-danger:hover {
  background: #c0392b;
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(231, 76, 60, 0.3);
}

.after-sales-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-product-info {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: rgba(0, 0, 0, 0.02);
  border-radius: var(--radius-md);
}

.product-thumb {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-md);
  object-fit: cover;
  background: var(--color-bg-tertiary);
}

.form-product-info .product-detail {
  flex: 1;
}

.form-product-info .product-detail h4 {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.form-product-info .product-detail p {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0;
}

/* Order Detail Dialog Styles */
.order-detail-dialog :deep(.el-dialog) {
  border-radius: var(--radius-xl);
  overflow: hidden;
}

.order-detail-dialog :deep(.el-dialog__header) {
  background: var(--color-text-primary);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.order-detail-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.order-detail-dialog :deep(.el-dialog__body) {
  padding: 0;
  max-height: 70vh;
  overflow-y: auto;
}

.order-detail {
  padding: 0;
}

.detail-section {
  padding: 20px 24px;
  border-bottom: 1px solid var(--color-border);
}

.detail-section:last-child {
  border-bottom: none;
}

.detail-section .section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--color-border);
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 24px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.info-value {
  font-size: 14px;
  color: var(--color-text-primary);
  word-break: break-all;
}

.info-value.status-text {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  display: inline-block;
  width: fit-content;
}

.info-value.status-text.status-0 {
  background: rgba(255, 193, 7, 0.15);
  color: #ffc107;
}

.info-value.status-text.status-1 {
  background: rgba(33, 150, 243, 0.15);
  color: #2196f3;
}

.info-value.status-text.status-2 {
  background: rgba(156, 39, 176, 0.15);
  color: #9c27b0;
}

.info-value.status-text.status-3 {
  background: rgba(76, 175, 80, 0.15);
  color: #4caf50;
}

.info-value.status-text.status-4 {
  background: rgba(158, 158, 158, 0.15);
  color: #9e9e9e;
}

.tracking-no {
  font-family: monospace;
  background: var(--color-bg-glass);
  padding: 8px 12px;
  border-radius: var(--radius-md);
}

.product-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-product-item {
  display: flex;
  gap: 16px;
  align-items: center;
  padding: 12px;
  background: var(--color-bg-glass);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: background var(--transition-fast);
}

.detail-product-item:hover {
  background: var(--color-bg-glass-hover);
}

.detail-product-image {
  width: 60px;
  height: 60px;
  border-radius: var(--radius-md);
  object-fit: cover;
  flex-shrink: 0;
}

.detail-product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-product-name {
  font-size: 14px;
  color: var(--color-text-primary);
  cursor: pointer;
  transition: color var(--transition-fast);
}

.detail-product-name:hover {
  color: var(--color-accent-hover);
}

.detail-product-price {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.total-section {
  background: var(--color-bg-secondary);
}

.total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.total-row.final-total {
  padding-top: 16px;
  margin-top: 8px;
  border-top: 1px solid var(--color-border);
  font-weight: 600;
  color: var(--color-text-primary);
}

.final-price {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.order-header {
  cursor: pointer;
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

/* Responsive */
@media (max-width: 992px) {
  .header {
    left: 16px;
    right: 16px;
  }
  
  .order-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .order-footer {
    flex-direction: column;
    gap: 16px;
  }
  
  .order-actions {
    width: 100%;
    justify-content: flex-end;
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

  .footer-content {
    flex-direction: column;
    gap: 32px;
  }

  .footer-links {
    flex-wrap: wrap;
  }

  .tabs {
    gap: 6px;
  }

  .tab-btn {
    padding: 8px 14px;
    font-size: 13px;
  }

  .order-items {
    padding: 16px;
  }

  .item-image {
    width: 64px;
    height: 64px;
  }

  .order-actions {
    flex-wrap: wrap;
    justify-content: flex-start;
  }
}
</style>
