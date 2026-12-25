<template>
  <div class="order-page">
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

    <main class="main">
      <div class="container">
        <div class="page-header">
          <h2 class="page-title">确认订单</h2>
        </div>

        <div class="order-content">
          <div class="content-left">
            <div class="glass-card address-card">
              <div class="card-header">
                <div class="header-left">
                  <el-icon><Location /></el-icon>
                  <h3>收货地址</h3>
                </div>
                <el-button type="primary" text @click="$router.push('/address')" class="manage-btn">
                  管理地址
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>
              <div class="card-body">
                <div v-if="addressList.length > 0" class="address-list">
                  <div
                    v-for="addr in addressList"
                    :key="addr.id"
                    :class="['address-item', { selected: selectedAddressId === addr.id }]"
                    @click="selectedAddressId = addr.id"
                  >
                    <div class="address-radio">
                      <div :class="['radio-dot', { active: selectedAddressId === addr.id }]"></div>
                    </div>
                    <div class="address-content">
                      <div class="address-main">
                        <span class="receiver-name">{{ addr.receiverName }}</span>
                        <span class="receiver-phone">{{ addr.receiverPhone }}</span>
                        <el-tag v-if="addr.isDefault === 1" size="small" class="default-tag">默认</el-tag>
                      </div>
                      <div class="address-detail">
                        {{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.detailAddress }}
                      </div>
                    </div>
                  </div>
                </div>
                <div v-else class="empty-address">
                  <el-icon :size="48"><Location /></el-icon>
                  <p>暂无收货地址</p>
                  <el-button type="primary" @click="$router.push('/address')">添加地址</el-button>
                </div>
              </div>
            </div>

            <div class="glass-card goods-card">
              <div class="card-header">
                <div class="header-left">
                  <el-icon><ShoppingBag /></el-icon>
                  <h3>商品清单</h3>
                </div>
                <el-button type="primary" text @click="$router.push('/cart')" class="manage-btn">
                  返回购物车
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>
              <div class="card-body">
                <div class="goods-list">
                  <div v-for="item in cartItems" :key="item.id" class="goods-item">
                    <div class="goods-image">
                      <img :src="item.product.image" :alt="item.product.name" />
                    </div>
                    <div class="goods-info">
                      <div class="goods-name">{{ item.product.name }}</div>
                      <div class="goods-brand" v-if="item.product.brand">{{ item.product.brand }}</div>
                    </div>
                    <div class="goods-price">¥{{ item.product.price }}</div>
                    <div class="goods-quantity">x{{ item.quantity }}</div>
                    <div class="goods-subtotal">¥{{ (item.product.price * item.quantity).toFixed(2) }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="content-right">
            <div class="glass-card summary-card">
              <div class="card-header">
                <div class="header-left">
                  <el-icon><Ticket /></el-icon>
                  <h3>订单摘要</h3>
                </div>
              </div>
              <div class="card-body">
                <div class="summary-row">
                  <span class="label">商品总额</span>
                  <span class="value">¥{{ totalPrice.toFixed(2) }}</span>
                </div>
                <div class="summary-row">
                  <span class="label">运费</span>
                  <span class="value free">免运费</span>
                </div>
                <div class="summary-row">
                  <span class="label">优惠</span>
                  <span class="value discount">-¥0.00</span>
                </div>
                <div class="summary-divider"></div>
                <div class="summary-row total">
                  <span class="label">实付款</span>
                  <span class="value total-amount">¥{{ totalPrice.toFixed(2) }}</span>
                </div>
                <div class="remark-section">
                  <label>订单备注</label>
                  <el-input
                    v-model="remark"
                    type="textarea"
                    placeholder="选填，可备注特殊需求..."
                    :rows="2"
                    maxlength="100"
                    show-word-limit
                  />
                </div>
                <div class="action-buttons">
                  <el-button type="primary" class="submit-btn" @click="handleSubmit" :disabled="!selectedAddressId">
                    <span>提交订单</span>
                    <el-icon><ArrowRight /></el-icon>
                  </el-button>
                </div>
              </div>
            </div>

            <div class="glass-card tips-card">
              <div class="tips-header">
                <el-icon><InfoFilled /></el-icon>
                <span>温馨提示</span>
              </div>
              <ul class="tips-list">
                <li>请仔细核对收货地址和联系方式</li>
                <li>订单提交后，商家将在24小时内发货</li>
                <li>如有疑问，请联系客服</li>
              </ul>
            </div>
          </div>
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
      v-model="payDialogVisible"
      title="订单支付"
      width="500px"
      :close-on-click-modal="false"
      class="pay-dialog"
    >
      <div class="pay-content" v-if="currentOrder">
        <div class="pay-amount">
          <span class="pay-label">应付金额</span>
          <span class="pay-value">¥{{ currentOrder.totalAmount }}</span>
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
          <el-button @click="handleCancelPay">取消支付</el-button>
          <el-button
            @click="handleConfirmPay"
            class="confirm-btn"
            :disabled="!selectedPaymentMethod"
          >
            确认支付
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, ArrowRight, Location, ShoppingBag, Ticket, InfoFilled, Wallet, Check } from '@element-plus/icons-vue'
import { getCartList } from '@/api/cart'
import { getAddressList } from '@/api/address'
import { createOrder, payOrder } from '@/api/order'

const router = useRouter()
const route = useRoute()

const goBack = () => {
  if (window.history.length > 1) {
    router.go(-1)
  } else {
    router.push('/cart')
  }
}

const handleGoBack = () => {
  goBack()
}

const cartItems = ref([])
const addressList = ref([])
const selectedAddressId = ref(null)
const remark = ref('')
const payDialogVisible = ref(false)
const currentOrder = ref(null)
const selectedPaymentMethod = ref('')
const isBuyNow = ref(false)

onMounted(async () => {
  const buyNowData = sessionStorage.getItem('buyNowItem')
  if (buyNowData) {
    try {
      isBuyNow.value = true
      cartItems.value = [JSON.parse(buyNowData)]
    } catch (e) {
      console.error(e)
    }
  } else {
    await loadCartItems()
  }
  await loadAddresses()
})

const loadCartItems = async () => {
  try {
    const res = await getCartList()
    cartItems.value = res.data.filter(item => item.checked)
    if (cartItems.value.length === 0 && !isBuyNow.value) {
      const fromCancelPay = sessionStorage.getItem('fromCancelPay')
      if (fromCancelPay) {
        sessionStorage.removeItem('fromCancelPay')
        router.push('/orders')
        return
      }
      // 只提示不自动跳转，让用户自己返回购物车
      ElMessage.warning('购物车没有选中的商品，请先返回购物车选择')
    }
  } catch (e) {
    console.error(e)
  }
}

const loadAddresses = async () => {
  try {
    const res = await getAddressList()
    addressList.value = res.data
    if (addressList.value.length > 0) {
      const defaultAddr = addressList.value.find(a => a.isDefault === 1)
      selectedAddressId.value = defaultAddr ? defaultAddr.id : addressList.value[0].id
    }
  } catch (e) {
    console.error(e)
  }
}

const totalPrice = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + (item.product?.price || item.price) * item.quantity, 0)
})

const handleSubmit = async () => {
  if (!selectedAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }

  try {
    const orderData = {
      addressId: selectedAddressId.value,
      paymentType: 1,
      remark: remark.value
    }

    if (isBuyNow.value) {
      orderData.isDirectBuy = true
      orderData.items = cartItems.value.map(item => ({
        productId: item.productId,
        quantity: item.quantity
      }))
    }

    const result = await createOrder(orderData)
    currentOrder.value = result.data
    selectedPaymentMethod.value = ''
    payDialogVisible.value = true
  } catch (e) {
    console.error(e)
  }
}

const handleCancelPay = () => {
  payDialogVisible.value = false
  if (isBuyNow.value) {
    sessionStorage.removeItem('buyNowItem')
  }
  sessionStorage.setItem('fromCancelPay', 'true')
  ElMessage.info('订单已保存，您可以稍后在"我的订单"中进行支付')
  router.push('/orders')
}

const handleConfirmPay = async () => {
  if (!currentOrder.value) return

  if (!selectedPaymentMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }

  try {
    await payOrder(currentOrder.value.id, { payType: selectedPaymentMethod.value })
    ElMessage.success('支付成功')
    payDialogVisible.value = false
    
    // 检查是从哪里来的
    const buyFromProduct = sessionStorage.getItem('buyFromProduct')
    if (buyFromProduct) {
      // 从商品详情页立即购买来的
      sessionStorage.removeItem('buyFromProduct')
      sessionStorage.setItem('returnToProduct', buyFromProduct)
    } else {
      // 从购物车来的
      if (isBuyNow.value) {
        sessionStorage.removeItem('buyNowItem')
      }
      sessionStorage.setItem('fromPayment', 'true')
    }
    
    router.push(`/orders?orderId=${currentOrder.value.id}&paid=true`)
  } catch (e) {
    console.error(e)
    ElMessage.error('支付失败，请稍后重试')
  }
}
</script>

<style scoped>
.order-page {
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

.main {
  padding-top: 120px;
  padding-bottom: 80px;
}

.page-header {
  margin-bottom: 32px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.order-content {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 24px;
  align-items: flex-start;
}

.content-left {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.content-right {
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: sticky;
  top: 100px;
}

.glass-card {
  border-radius: var(--radius-xl);
  border: 1px solid var(--color-border);
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  box-shadow: var(--shadow-glass);
  transition: all var(--transition-base);
  overflow: hidden;
}

.glass-card:hover {
  box-shadow: var(--shadow-glass-lg);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid var(--color-border);
  background: rgba(255, 255, 255, 0.03);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-left .el-icon {
  font-size: 20px;
  color: var(--color-text-primary);
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.manage-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--color-text-tertiary);
  transition: all var(--transition-fast);
}

.manage-btn:hover {
  color: var(--color-text-primary);
}

.card-body {
  padding: 20px 24px;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.address-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px 20px;
  border-radius: var(--radius-lg);
  border: 2px solid transparent;
  background: rgba(255, 255, 255, 0.03);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.address-item:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: var(--color-border);
}

.address-item.selected {
  background: rgba(0, 0, 0, 0.03);
  border-color: var(--color-text-primary);
}

.address-radio {
  padding-top: 4px;
}

.radio-dot {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  border: 2px solid var(--color-border);
  position: relative;
  transition: all var(--transition-fast);
}

.radio-dot.active {
  border-color: var(--color-text-primary);
}

.radio-dot.active::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--color-text-primary);
}

.address-content {
  flex: 1;
}

.address-main {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.receiver-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.receiver-phone {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.default-tag {
  background: rgba(0, 0, 0, 0.05);
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
  font-size: 11px;
}

.address-detail {
  font-size: 13px;
  color: var(--color-text-tertiary);
  line-height: 1.5;
}

.empty-address {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: var(--color-text-tertiary);
  gap: 16px;
}

.empty-address p {
  margin: 0;
  font-size: 14px;
}

.goods-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.goods-item {
  display: grid;
  grid-template-columns: 80px 1fr auto auto auto;
  gap: 16px;
  align-items: center;
  padding: 16px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.03);
  transition: all var(--transition-fast);
}

.goods-item:hover {
  background: rgba(255, 255, 255, 0.08);
}

.goods-image {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-bg-tertiary);
}

.goods-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.goods-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.goods-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  line-height: 1.4;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.goods-brand {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.goods-price {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  text-align: center;
}

.goods-quantity {
  font-size: 14px;
  color: var(--color-text-tertiary);
  text-align: center;
  min-width: 40px;
}

.goods-subtotal {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  text-align: right;
  min-width: 80px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  font-size: 14px;
}

.summary-row .label {
  color: var(--color-text-secondary);
}

.summary-row .value {
  font-weight: 500;
  color: var(--color-text-primary);
}

.summary-row .value.free {
  color: #4ade80;
}

.summary-row .value.discount {
  color: #f87171;
}

.summary-divider {
  height: 1px;
  background: var(--color-border);
  margin: 20px 0;
}

.summary-row.total {
  margin-bottom: 24px;
}

.summary-row.total .label {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.total-amount {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.remark-section {
  margin-bottom: 24px;
}

.remark-section label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-secondary);
  margin-bottom: 10px;
}

.remark-section :deep(.el-textarea__inner) {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  resize: none;
}

.remark-section :deep(.el-textarea__inner:focus) {
  border-color: var(--color-border-hover);
}

.remark-section :deep(.el-input__count) {
  background: transparent;
  color: var(--color-text-muted);
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.submit-btn {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 600;
  background: var(--color-text-primary);
  border: none;
  color: #fff;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all var(--transition-fast);
}

.submit-btn:hover:not(:disabled) {
  background: var(--color-accent-hover);
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
}

.submit-btn:disabled {
  background: var(--color-border);
  cursor: not-allowed;
}

.tips-card {
  padding: 20px;
}

.tips-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 16px;
}

.tips-header .el-icon {
  color: var(--color-text-tertiary);
}

.tips-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.tips-list li {
  font-size: 13px;
  color: var(--color-text-tertiary);
  line-height: 1.5;
  padding-left: 16px;
  position: relative;
}

.tips-list li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--color-text-muted);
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

.pay-qrcode {
  margin-bottom: 16px;
}

.qrcode-placeholder {
  width: 180px;
  height: 180px;
  margin: 0 auto;
  border: 2px dashed var(--color-border);
  border-radius: var(--radius-lg);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--color-text-tertiary);
}

.qrcode-placeholder p {
  font-size: 14px;
  margin: 0;
}

.pay-tip {
  font-size: 13px;
  color: var(--color-text-tertiary);
  margin: 0;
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
  border: 2px solid var(--color-border);
  border-radius: var(--radius-lg);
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
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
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
  padding: 0;
  background: transparent;
  border: none;
  border-radius: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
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

@media (max-width: 1200px) {
  .order-content {
    grid-template-columns: 1fr 340px;
  }
}

@media (max-width: 992px) {
  .order-content {
    grid-template-columns: 1fr;
  }

  .content-right {
    position: static;
  }
}

@media (max-width: 768px) {
  .header {
    left: 16px;
    right: 16px;
  }

  .header-content {
    height: 56px;
  }

  .logo-subtitle {
    display: none;
  }

  .main {
    padding-top: 100px;
  }

  .goods-item {
    grid-template-columns: 60px 1fr;
    grid-template-rows: auto auto;
    gap: 12px;
  }

  .goods-image {
    width: 60px;
    height: 60px;
    grid-row: span 2;
  }

  .goods-quantity,
  .goods-subtotal {
    text-align: left;
  }

  .card-body {
    padding: 16px;
  }

  .card-header {
    padding: 16px;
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

  .footer-content {
    flex-direction: column;
    gap: 32px;
  }

  .footer-links {
    flex-wrap: wrap;
  }
}
</style>