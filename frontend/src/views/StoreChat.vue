<template>
  <div class="chat-page">
    <div class="chat-header">
      <div class="header-left">
        <el-button text @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <div class="seller-info" v-if="seller.id">
          <div class="seller-avatar">
            <img v-if="seller.logo" :src="seller.logo" :alt="seller.sellerName" />
            <span v-else class="avatar-placeholder">🏪</span>
          </div>
          <div class="seller-detail">
            <div class="seller-name">{{ seller.sellerName }}</div>
            <div class="seller-status">{{ seller.brandName }}</div>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-button text @click="goToStore">进入店铺</el-button>
      </div>
    </div>

    <div class="chat-main">
      <div class="chat-messages" ref="messageListRef">
        <div v-if="loading" class="loading-state">
          <el-icon class="loading-icon"><Loading /></el-icon>
        </div>
        <div v-else-if="messages.length === 0" class="empty-state">
          <div class="empty-icon">💬</div>
          <p>还没有消息，开始和顾客聊聊吧</p>
        </div>
        <template v-else>
          <div
            v-for="(msg, index) in messages"
            :key="index"
            :class="['message-item', msg.senderType === 'USER' ? 'user' : 'seller']"
          >
            <div v-if="msg.senderType === 'USER'" class="avatar">
              <img v-if="msg.userAvatar" :src="msg.userAvatar" alt="user" />
              <span v-else class="avatar-placeholder">👤</span>
            </div>
            <div class="message-content">
              <!-- 订单卡片消息 -->
              <div v-if="msg.type === 'order'" class="msg-order-card" @click="goToProduct(msg.orderItems?.[0]?.productId)">
                <div class="order-card-images">
                  <img
                    v-for="(item, idx) in (msg.orderItems || []).slice(0, 3)"
                    :key="idx"
                    :src="item.productImage"
                    :alt="item.productName"
                    class="order-card-img"
                  />
                  <div v-if="(msg.orderItems?.length || 0) > 3" class="order-card-more">
                    +{{ msg.orderItems.length - 3 }}
                  </div>
                </div>
                <div class="order-card-info">
                  <div class="order-card-title">订单号：{{ msg.orderNo }}</div>
                  <div class="order-card-desc">{{ msg.orderItems?.[0]?.productName || '商品' }}{{ (msg.orderItems?.length || 0) > 1 ? ` 等${msg.orderItems.length}件` : '' }}</div>
                  <div class="order-card-price">¥{{ msg.payAmount }}</div>
                </div>
                <div class="order-card-status" :class="getOrderStatusClass(msg.orderStatus)">
                  {{ getOrderStatusText(msg.orderStatus) }}
                </div>
              </div>
              <!-- 普通文字消息 -->
              <div v-else class="message-bubble">{{ msg.content }}</div>
              <div class="message-time">{{ formatTime(msg.createdAt) }}</div>
            </div>
            <div v-if="msg.senderType === 'SELLER'" class="avatar seller-avatar">
              <img v-if="seller.logo" :src="seller.logo" :alt="seller.sellerName" />
              <span v-else class="avatar-placeholder">🏪</span>
            </div>
          </div>
        </template>
      </div>

      <!-- Quick Replies -->
      <div class="quick-replies" v-if="quickReplies.length > 0">
        <div class="quick-reply" v-for="reply in quickReplies" :key="reply" @click="handleQuickReply(reply)">
          {{ reply }}
        </div>
      </div>

      <!-- Chat Input -->
      <div class="chat-input">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="输入消息..."
          resize="none"
          @keydown.enter.ctrl="handleSend"
        />
        <el-button type="primary" @click="handleSend" :disabled="!inputMessage.trim() || sending">
          <el-icon><Promotion /></el-icon>
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Loading, Promotion } from '@element-plus/icons-vue'
import { getSellerById, getSellerMessages, sendSellerMessage, getUnreadMessageCount } from '@/api/seller'

const router = useRouter()
const route = useRoute()
const sellerId = route.params.id

const loading = ref(false)
const sending = ref(false)
const seller = ref({})
const messages = ref([])
const inputMessage = ref('')
const messageListRef = ref(null)
const userAvatar = ref('')
const unreadTimer = ref(null)

const quickReplies = [
  '您好，请问有什么可以帮助您的？',
  '商品已发货，请注意查收',
  '您的订单已确认，感谢购买',
  '如有其他问题请随时咨询'
]

const getOrderStatusText = (status) => {
  const statusMap = {
    'PENDING': '待付款',
    'CONFIRMED': '待发货',
    'DELIVERED': '待收货',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || '未知'
}

const getOrderStatusClass = (status) => {
  const classMap = {
    'PENDING': 'status-pending',
    'CONFIRMED': 'status-confirmed',
    'DELIVERED': 'status-delivered',
    'COMPLETED': 'status-completed',
    'CANCELLED': 'status-cancelled'
  }
  return classMap[status] || 'status-pending'
}

const loadSeller = async () => {
  try {
    const res = await getSellerById(sellerId)
    if (res.code === 200) {
      seller.value = res.data
    }
  } catch (e) {
    console.error(e)
  }
}

const loadMessages = async () => {
  loading.value = true
  try {
    const res = await getSellerMessages({ sellerId, page: 1, size: 100 })
    if (res.data?.records) {
      messages.value = res.data.records.map(msg => {
        // 优先使用后端返回的订单数据
        if (msg.orderData) {
          const orderData = msg.orderData
          return {
            ...msg,
            type: 'order',
            orderNo: orderData.orderNo,
            orderStatus: orderData.orderStatus,
            payAmount: orderData.payAmount,
            orderItems: orderData.orderItems || []
          }
        }
        // 后备方案：使用 localStorage 缓存
        if (msg.content && msg.content.startsWith('【订单咨询】订单号：')) {
          const orderNoMatch = msg.content.match(/订单号：([A-Z0-9]+)/)
          const orderNo = orderNoMatch ? orderNoMatch[1] : null
          if (orderNo) {
            const cacheKey = `order_card_${orderNo}`
            const cachedData = localStorage.getItem(cacheKey)
            if (cachedData) {
              try {
                const orderCardData = JSON.parse(cachedData)
                return {
                  ...msg,
                  type: 'order',
                  orderNo: orderCardData.orderNo,
                  orderStatus: orderCardData.orderStatus,
                  payAmount: orderCardData.payAmount,
                  orderItems: orderCardData.orderItems
                }
              } catch (e) {
                console.error('解析订单缓存失败:', e)
              }
            }
          }
        }
        return msg
      })
    } else {
      messages.value = []
    }
    await nextTick()
    scrollToBottom()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSend = async () => {
  const content = inputMessage.value.trim()
  if (!content) return

  sending.value = true
  try {
    await sendSellerMessage({
      sellerId: Number(sellerId),
      content
    })
    inputMessage.value = ''
    await loadMessages()
  } catch (e) {
    console.error(e)
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

const handleQuickReply = async (reply) => {
  inputMessage.value = reply
  await handleSend()
}

const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const goBack = () => {
  router.back()
}

const goToStore = () => {
  router.push(`/store/${sellerId}`)
}

const goToProduct = (productId) => {
  if (productId) {
    router.push(`/product/${productId}`)
  }
}

const checkUnread = async () => {
  try {
    const res = await getUnreadMessageCount()
    if (res.data > 0) {
      await loadMessages()
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  const userInfo = localStorage.getItem('userInfo')
  if (userInfo) {
    try {
      const parsed = JSON.parse(userInfo)
      userAvatar.value = parsed.avatar || ''
    } catch (e) {}
  }

  loadSeller()
  loadMessages()

  unreadTimer.value = setInterval(checkUnread, 5000)
})

onBeforeUnmount(() => {
  if (unreadTimer.value) {
    clearInterval(unreadTimer.value)
  }
})
</script>

<style scoped>
.chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--color-bg-primary);
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: var(--color-bg-glass);
  border-bottom: 1px solid var(--color-border);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.seller-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  background: var(--color-bg-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
}

.seller-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-size: 20px;
}

.seller-detail {
  display: flex;
  flex-direction: column;
}

.seller-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.seller-status {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: var(--color-bg-secondary);
}

.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px;
}

.loading-icon {
  font-size: 32px;
  color: var(--color-text-tertiary);
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: var(--color-text-tertiary);
  gap: 12px;
}

.empty-icon {
  font-size: 48px;
  opacity: 0.5;
}

.empty-state p {
  margin: 0;
  font-size: 14px;
}

.message-item {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  max-width: 75%;
}

.message-item.user {
  flex-direction: row-reverse;
  align-self: flex-end;
}

.message-item.seller {
  flex-direction: row;
  align-self: flex-start;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  background: var(--color-bg-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-size: 18px;
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
  background: var(--color-bg-primary);
  color: var(--color-text-primary);
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.message-item.user .message-bubble {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  border-bottom-left-radius: 14px;
  border-bottom-right-radius: 4px;
}

.message-item.seller .message-bubble {
  background: var(--color-bg-primary);
  color: var(--color-text-primary);
  border-bottom-left-radius: 4px;
  border-bottom-right-radius: 14px;
}

.message-time {
  font-size: 11px;
  color: var(--color-text-tertiary);
  text-align: right;
}

.message-item.seller .message-time {
  text-align: left;
}

/* Quick Replies */
.quick-replies {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  background: var(--color-bg-glass);
  border-top: 1px solid var(--color-border);
  overflow-x: auto;
  flex-shrink: 0;
}

.quick-replies::-webkit-scrollbar {
  height: 0;
}

.quick-reply {
  padding: 6px 14px;
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
  border-radius: 16px;
  font-size: 12px;
  color: var(--color-text-secondary);
  white-space: nowrap;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.quick-reply:hover {
  background: var(--color-bg-glass);
  border-color: var(--color-text-primary);
  color: var(--color-text-primary);
}

/* Order Card Message */
.msg-order-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px;
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  cursor: pointer;
  transition: all var(--transition-fast);
  max-width: 260px;
}

.msg-order-card:hover {
  border-color: var(--color-text-primary);
  transform: translateY(-2px);
  box-shadow: var(--shadow-glass);
}

.order-card-images {
  display: flex;
  gap: 6px;
}

.order-card-img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
  background: var(--color-bg-secondary);
}

.order-card-more {
  width: 60px;
  height: 60px;
  border-radius: 6px;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.order-card-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-card-title {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.order-card-desc {
  font-size: 13px;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-card-price {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.order-card-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
  align-self: flex-start;
}

.order-card-status.status-pending {
  color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
}

.order-card-status.status-confirmed {
  color: #fa8c16;
  background: rgba(250, 140, 22, 0.1);
}

.order-card-status.status-delivered {
  color: #1890ff;
  background: rgba(24, 144, 255, 0.1);
}

.order-card-status.status-completed {
  color: #52c41a;
  background: rgba(82, 196, 26, 0.1);
}

.order-card-status.status-cancelled {
  color: #999999;
  background: rgba(153, 153, 153, 0.1);
}

.message-item.user .msg-order-card {
  background: var(--color-bg-secondary);
}

/* Chat Input */
.chat-input {
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  background: var(--color-bg-glass);
  border-top: 1px solid var(--color-border);
  flex-shrink: 0;
}

.chat-input :deep(.el-textarea__inner) {
  border-radius: 16px;
  padding: 10px 14px;
  background: var(--color-bg-primary);
  border-color: var(--color-border);
}

.chat-input :deep(.el-textarea__inner:focus) {
  border-color: var(--color-text-primary);
}

.chat-input .el-button {
  background: var(--color-text-primary);
  border: none;
  color: var(--color-bg-primary);
  border-radius: 16px;
  padding: 10px 20px;
}

.chat-input .el-button:disabled {
  opacity: 0.5;
}

.chat-input .el-button:hover:not(:disabled) {
  background: var(--color-accent-hover);
}
</style>
