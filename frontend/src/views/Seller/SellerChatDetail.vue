<template>
  <div class="chat-detail-page">
    <!-- Header -->
    <header class="header glass">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">Designer Toy Mall</span>
        </div>
        <button class="back-btn" @click="goBack">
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
            <el-icon><ChatDotRound /></el-icon>
            会话详情
          </h1>
        </div>

        <!-- Chat Wrapper -->
        <div class="chat-wrapper">
          <!-- Chat Panel -->
          <div class="chat-panel glass-card">
            <!-- Chat Header -->
            <div class="chat-header">
              <div class="chat-user">
                <el-avatar :size="40" :src="currentConsultation?.avatar">
                  {{ (currentConsultation?.nickname || currentConsultation?.username || 'U').charAt(0).toUpperCase() }}
                </el-avatar>
                <div class="chat-user-info">
                  <h3 class="chat-user-name">{{ currentConsultation?.nickname || currentConsultation?.username || '用户' }}</h3>
                  <span class="chat-time">
                    最后联系：{{ formatDate(currentConsultation?.createdAt) }}
                  </span>
                </div>
              </div>
              <div class="chat-actions">
                <button class="action-btn" @click="handleRefresh" title="刷新">
                  <el-icon><RefreshRight /></el-icon>
                </button>
                <button class="action-btn" @click="handleClearChat" title="清空">
                  <el-icon><Delete /></el-icon>
                </button>
              </div>
            </div>

            <!-- Chat Messages -->
            <div class="chat-messages" ref="chatMessagesRef" v-loading="loading">
              <!-- Empty State -->
              <div v-if="!loading && fullChatHistory.length === 0" class="chat-empty">
                <el-icon class="empty-icon"><ChatDotRound /></el-icon>
                <p>暂无聊天记录</p>
                <p class="empty-hint">开始与用户对话吧</p>
              </div>

              <!-- Messages List -->
              <div
                v-else
                v-for="(msg, index) in fullChatHistory"
                :key="msg.id || index"
                :class="['chat-message', msg.senderType === 'USER' ? 'user' : 'seller']"
              >
                <!-- User Avatar -->
                <div v-if="msg.senderType === 'USER'" class="msg-avatar">
                  <el-avatar :size="36" :src="currentConsultation?.avatar">
                    {{ (currentConsultation?.nickname || currentConsultation?.username || 'U').charAt(0).toUpperCase() }}
                  </el-avatar>
                </div>

                <!-- Seller Avatar -->
                <div v-else class="msg-avatar">
                  <el-avatar :size="36">
                    <el-icon><Shop /></el-icon>
                  </el-avatar>
                </div>

                <!-- Message Content -->
                <div class="msg-content">
                  <!-- Order Card -->
                  <div v-if="isOrderMessage(msg)" class="msg-order-card" @click="goToProduct(msg)">
                    <div class="order-card-images">
                      <img
                        v-for="(item, idx) in getOrderItems(msg).slice(0, 3)"
                        :key="idx"
                        :src="item.productImage"
                        :alt="item.productName"
                        class="order-card-img"
                      />
                      <div v-if="getOrderItems(msg).length > 3" class="order-card-more">
                        +{{ getOrderItems(msg).length - 3 }}
                      </div>
                    </div>
                    <div class="order-card-info">
                      <div class="order-card-title">{{ getOrderTitle(msg) }}</div>
                      <div class="order-card-desc">{{ getOrderDesc(msg) }}</div>
                      <div class="order-card-price">¥{{ getOrderAmount(msg) }}</div>
                    </div>
                    <div class="order-card-status" :class="getOrderStatusClass(msg)">
                      {{ getOrderStatusText(msg) }}
                    </div>
                  </div>

                  <!-- Text Message -->
                  <div v-else class="msg-bubble">{{ msg.content }}</div>
                  <div class="msg-time">{{ formatMessageTime(msg.createdAt) }}</div>
                </div>
              </div>
            </div>

            <!-- Quick Replies -->
            <div class="quick-replies">
              <div class="quick-reply" v-for="(reply, idx) in quickReplies" :key="idx" @click="applyQuickReplyToReply(reply)">
                {{ reply }}
              </div>
            </div>

            <!-- Chat Input -->
            <div class="chat-input-area">
              <div class="input-wrapper">
                <el-input
                  v-model="replyContent"
                  type="textarea"
                  :rows="1"
                  :autosize="{ minRows: 1, maxRows: 3 }"
                  placeholder="请输入回复内容..."
                  resize="none"
                  @keydown.enter.prevent="handleEnterSubmit"
                  class="input-area"
                />
              </div>
              <button class="send-btn" @click="submitReply" :disabled="!replyContent.trim() || submitting">
                <el-icon v-if="submitting" class="spin"><Loading /></el-icon>
                <span v-else>发送</span>
              </button>
            </div>
            <div class="input-hint">按 Enter 发送，Shift + Enter 换行</div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading, ArrowLeft, Promotion, Delete, RefreshRight, ChatDotRound, Shop } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const currentConsultation = ref(null)
const chatHistory = ref([])
const replyContent = ref('')
const submitting = ref(false)
const chatMessagesRef = ref(null)

const quickReplies = [
  '您好，感谢您的咨询！',
  '商品正在备货中，请稍候~',
  '您的订单已发货，请注意查收~',
  '如有其他问题，欢迎随时咨询~',
  '祝您购物愉快！'
]

const scrollToBottom = (smooth = true) => {
  if (chatMessagesRef.value) {
    nextTick(() => {
      chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
    })
  }
}

const fullChatHistory = computed(() => {
  if (chatHistory.value.length > 0) {
    return chatHistory.value.map(msg => ({
      ...msg,
      senderType: msg.senderType || (msg.userId === currentConsultation.value?.userId ? 'USER' : 'SELLER')
    }))
  }

  if (!currentConsultation.value) return []

  const history = []

  history.push({
    id: currentConsultation.value.id,
    content: currentConsultation.value.content,
    senderType: 'USER',
    createdAt: currentConsultation.value.createdAt,
    orderData: currentConsultation.value.orderData
  })

  history.push(...chatHistory.value.filter(msg => msg.senderType === 'SELLER'))

  return history.sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt))
})

watch(fullChatHistory, () => {
  scrollToBottom()
}, { deep: true })

const isOrderMessage = (msg) => {
  return msg.content && msg.content.startsWith('【订单咨询】')
}

const getOrderData = (msg) => {
  if (msg.orderData) return msg.orderData
  return null
}

const getOrderItems = (msg) => {
  const data = getOrderData(msg)
  return data?.orderItems || []
}

const getOrderTitle = (msg) => {
  const data = getOrderData(msg)
  return data ? `订单号：${data.orderNo}` : '订单'
}

const getOrderDesc = (msg) => {
  const items = getOrderItems(msg)
  if (items.length === 0) return '商品'
  const firstName = items[0]?.productName || '商品'
  return items.length > 1 ? `${firstName} 等${items.length}件` : firstName
}

const getOrderAmount = (msg) => {
  const data = getOrderData(msg)
  return data?.payAmount || '0.00'
}

const getOrderStatusText = (msg) => {
  const data = getOrderData(msg)
  if (!data) return '未知'
  const statusMap = {
    'PENDING': '待付款',
    'CONFIRMED': '待发货',
    'DELIVERED': '待收货',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[data.orderStatus] || '未知'
}

const getOrderStatusClass = (msg) => {
  const data = getOrderData(msg)
  if (!data) return 'status-pending'
  const classMap = {
    'PENDING': 'status-pending',
    'CONFIRMED': 'status-confirmed',
    'DELIVERED': 'status-delivered',
    'COMPLETED': 'status-completed',
    'CANCELLED': 'status-cancelled'
  }
  return classMap[data.orderStatus] || 'status-pending'
}

const goToProduct = (msg) => {
  const items = getOrderItems(msg)
  if (items.length > 0 && items[0]?.productId) {
    router.push(`/product/${items[0].productId}`)
  }
}

const loadConsultationDetail = async (id) => {
  loading.value = true
  try {
    const res = await request({
      url: `/seller/consultations/${id}`,
      method: 'get'
    })

    if (res.data && res.data.history) {
      chatHistory.value = res.data.history
    }

    if (res.data?.consultation) {
      currentConsultation.value = res.data.consultation
    }

    scrollToBottom(false)
  } catch (e) {
    console.error(e)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const applyQuickReplyToReply = (tpl) => {
  replyContent.value = tpl
}

const handleEnterSubmit = (event) => {
  if (event.shiftKey) {
    return
  }
  submitReply()
}

const submitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  submitting.value = true
  try {
    await request({
      url: `/seller/consultations/${route.params.id}/reply`,
      method: 'post',
      data: { content: replyContent.value }
    })
    ElMessage.success('回复成功')

    const newReply = {
      id: Date.now(),
      content: replyContent.value,
      senderType: 'SELLER',
      createdAt: new Date().toISOString()
    }

    replyContent.value = ''

    chatHistory.value.push(newReply)
  } catch (e) {
    console.error(e)
    ElMessage.error('回复失败')
  } finally {
    submitting.value = false
  }
}

const handleRefresh = () => {
  if (route.params.id) {
    loadConsultationDetail(route.params.id)
    ElMessage.success('刷新成功')
  }
}

const handleClearChat = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要清空当前聊天记录吗？',
      '清空确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    chatHistory.value = []
    ElMessage.success('已清空聊天记录')
  } catch {
  }
}

const goBack = () => {
  router.push('/seller/consultations')
}

const formatDate = (date) => {
  if (!date) return '-'
  return date.replace('T', ' ').substring(0, 16)
}

const formatMessageTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const isToday = date.toDateString() === now.toDateString()

  if (isToday) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

onMounted(() => {
  if (route.params.id) {
    loadConsultationDetail(route.params.id)
  }
})
</script>

<style scoped>
.chat-detail-page {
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
  padding-bottom: 60px;
}

.main-content {
  max-width: 900px;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.page-title .el-icon {
  font-size: 32px;
  color: var(--color-text-secondary);
}

.chat-wrapper {
  min-height: 650px;
}

.chat-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  height: 100%;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-bg-primary);
}

.chat-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-user :deep(.el-avatar) {
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #666 100%);
}

.chat-user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.chat-user-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.chat-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.chat-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: 8px;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.action-btn:hover {
  background: var(--color-bg-glass);
  color: var(--color-text-primary);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: var(--color-bg-secondary);
  max-height: 380px;
  min-height: 380px;
}

.chat-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--color-text-tertiary);
  gap: 12px;
}

.chat-empty .empty-icon {
  font-size: 72px;
  opacity: 0.5;
}

.chat-empty p {
  margin: 0;
  font-size: 14px;
}

.chat-empty .empty-hint {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.chat-message {
  display: flex;
  gap: 10px;
  max-width: 80%;
  animation: fadeInUp 0.3s ease-out;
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

.chat-message.user {
  align-self: flex-start;
}

.chat-message.seller {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.msg-avatar {
  flex-shrink: 0;
}

.msg-avatar :deep(.el-avatar) {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #666 100%);
  color: var(--color-bg-primary);
  font-size: 13px;
  font-weight: 600;
  border: 2px solid var(--color-border);
}

.msg-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.chat-message.seller .msg-content {
  align-items: flex-end;
}

.msg-bubble {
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

.chat-message.seller .msg-bubble {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  border-bottom-left-radius: 14px;
  border-bottom-right-radius: 4px;
}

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

.msg-time {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.quick-replies {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  background: var(--color-bg-primary);
  border-top: 1px solid var(--color-border);
  overflow-x: auto;
}

.quick-reply {
  padding: 6px 12px;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  border-radius: 14px;
  font-size: 12px;
  color: var(--color-text-secondary);
  cursor: pointer;
  white-space: nowrap;
  transition: all var(--transition-fast);
}

.quick-reply:hover {
  background: var(--color-bg-glass-hover);
  border-color: var(--color-text-primary);
  color: var(--color-text-primary);
}

.chat-input-area {
  display: flex;
  gap: 10px;
  padding: 12px 16px;
  background: var(--color-bg-primary);
  border-top: 1px solid var(--color-border);
  align-items: flex-end;
}

.input-wrapper {
  flex: 1;
}

.input-area :deep(.el-textarea__inner) {
  border-radius: 10px;
  padding: 10px 14px;
  font-size: 14px;
  line-height: 1.5;
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  color: var(--color-text-primary);
  transition: all var(--transition-fast);
}

.input-area :deep(.el-textarea__inner:focus) {
  border-color: var(--color-text-primary);
}

.send-btn {
  padding: 10px 24px;
  background: var(--color-text-primary);
  border: none;
  color: var(--color-bg-primary);
  font-size: 14px;
  font-weight: 600;
  border-radius: 16px;
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 70px;
}

.send-btn:hover:not(:disabled) {
  background: var(--color-accent-hover);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.input-hint {
  font-size: 11px;
  color: var(--color-text-tertiary);
  text-align: right;
  padding: 4px 16px 10px;
  background: var(--color-bg-primary);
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

@media (max-width: 768px) {
  .header {
    left: 12px;
    right: 12px;
  }

  .main {
    padding-top: 100px;
  }

  .chat-messages {
    padding: 16px;
    max-height: 320px;
    min-height: 320px;
  }

  .chat-input-area {
    padding: 10px 12px;
  }

  .send-btn {
    padding: 8px 16px;
  }

  .chat-header {
    padding: 12px 16px;
  }
}
</style>
