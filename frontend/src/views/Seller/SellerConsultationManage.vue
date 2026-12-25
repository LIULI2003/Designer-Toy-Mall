<template>
  <div class="consultation-management">
    <!-- Messages Wrapper - Three Columns -->
    <div class="messages-wrapper" :class="{ 'has-right-panel': currentConsultation }">
      <!-- Left Panel - Conversation List -->
      <div class="left-panel glass-card">
        <div class="panel-header">
          <h2 class="panel-title">
            <el-icon><UserFilled /></el-icon>
            最近联系人
          </h2>
          <button class="refresh-btn" @click="loadConsultations" title="刷新">
            <el-icon :class="{ spinning: loading }"><Refresh /></el-icon>
          </button>
        </div>
        
        <!-- Search Box -->
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索用户名或消息..."
            :prefix-icon="Search"
            clearable
          />
        </div>

        <!-- Filter Tabs -->
        <div class="filter-tabs">
          <button 
            v-for="tab in filterTabs" 
            :key="tab.key"
            class="filter-tab"
            :class="{ active: activeFilter === tab.key }"
            @click="activeFilter = tab.key"
          >
            {{ tab.label }}
            <span v-if="tab.key === 'unread' && unreadCount > 0" class="tab-count">{{ unreadCount }}</span>
          </button>
        </div>

        <!-- Conversation List -->
        <div class="conversation-list" v-loading="loading">
          <div
            v-for="(conv, index) in filteredConsultations"
            :key="conv.id"
            class="conversation-item"
            :class="{ 
              'active': currentConsultation?.id === conv.id, 
              'unread': conv.isRead === 0 
            }"
            :style="{ animationDelay: `${index * 0.05}s` }"
            @click="selectConversation(conv)"
          >
            <div class="conversation-avatar">
              <el-avatar :size="48" :src="conv.avatar">
                {{ (conv.nickname || conv.username || 'U').charAt(0).toUpperCase() }}
              </el-avatar>
              <div v-if="conv.isRead === 0" class="unread-dot"></div>
            </div>
            <div class="conversation-info">
              <div class="conversation-top">
                <span class="user-name">{{ conv.nickname || conv.username || `用户 #${conv.userId}` }}</span>
                <span class="message-time">{{ formatTime(conv.createdAt) }}</span>
              </div>
              <p class="message-preview">
                <el-icon v-if="conv.senderType === 'SELLER'"><ChatLineRound /></el-icon>
                {{ conv.content }}
              </p>
            </div>
          </div>

          <div v-if="!loading && filteredConsultations.length === 0" class="empty-list">
            <el-icon class="empty-icon"><ChatDotRound /></el-icon>
            <p>暂无消息数据</p>
            <span>开始与顾客沟通吧</span>
          </div>
        </div>
      </div>

      <!-- Middle Panel - Chat Area -->
      <div class="middle-panel glass-card">
        <div v-if="!currentConsultation" class="empty-chat">
          <el-icon class="empty-chat-icon"><ChatDotRound /></el-icon>
          <p class="empty-chat-text">选择左侧一个会话开始聊天</p>
          <p class="empty-chat-hint">查看订单、发送消息、快捷回复</p>
        </div>

        <template v-else>
          <!-- Chat Header -->
          <div class="chat-header">
            <div class="chat-user">
              <el-avatar :size="42" :src="currentConsultation.avatar">
                {{ (currentConsultation.nickname || currentConsultation.username || 'U').charAt(0).toUpperCase() }}
              </el-avatar>
              <div class="chat-user-info">
                <h3 class="chat-user-name">
                  {{ currentConsultation.nickname || currentConsultation.username || '用户' }}
                  <span class="user-status">在线</span>
                </h3>
                <span class="chat-time">
                  最后联系：{{ formatDate(currentConsultation.createdAt) }}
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
          <div class="chat-messages" ref="chatMessagesRef">
            <div v-if="fullChatHistory.length === 0" class="chat-empty">
              <el-icon class="empty-icon"><ChatLineRound /></el-icon>
              <p>暂无聊天记录</p>
              <p class="empty-hint">发送第一条消息开始对话</p>
            </div>

            <template v-else>
              <div
                v-for="(msg, index) in fullChatHistory"
                :key="msg.id || index"
                :class="['chat-message', msg.senderType === 'USER' ? 'user' : 'seller']"
                :style="{ animationDelay: `${index * 0.05}s` }"
              >
                <div v-if="msg.senderType === 'USER'" class="msg-avatar">
                  <el-avatar :size="36" :src="currentConsultation.avatar">
                    {{ (currentConsultation.nickname || currentConsultation.username || 'U').charAt(0).toUpperCase() }}
                  </el-avatar>
                </div>
                <div v-else class="msg-avatar">
                  <el-avatar :size="36">
                    <el-icon><Shop /></el-icon>
                  </el-avatar>
                </div>
                <div class="msg-content">
                  <!-- Order Card Message -->
                  <div v-if="isOrderMessage(msg)" class="msg-order-card" @click="goToProduct(msg)">
                    <div class="order-card-label">
                      <el-icon><Document /></el-icon>
                      订单咨询
                    </div>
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
                      <div class="order-card-footer">
                        <span class="order-card-price">¥{{ getOrderAmount(msg) }}</span>
                        <span class="order-card-status" :class="getOrderStatusClass(msg)">
                          {{ getOrderStatusText(msg) }}
                        </span>
                      </div>
                    </div>
                  </div>
                  <!-- Regular Text Message -->
                  <div v-else class="msg-bubble">{{ msg.content }}</div>
                  <div class="msg-time">{{ formatMessageTime(msg.createdAt) }}</div>
                </div>
              </div>
            </template>
          </div>

          <!-- Quick Replies -->
          <div class="quick-replies">
            <div class="quick-reply-title">
              <el-icon><Lightning /></el-icon>
              快捷回复
            </div>
            <div class="quick-reply-list">
              <div 
                v-for="(reply, idx) in quickReplies" 
                :key="idx" 
                class="quick-reply"
                @click="applyQuickReply(reply)"
              >
                {{ reply }}
              </div>
            </div>
          </div>

          <!-- Chat Input -->
          <div class="chat-input-area">
            <div class="input-wrapper">
              <el-input
                v-model="replyContent"
                type="textarea"
                :rows="1"
                :autosize="{ minRows: 1, maxRows: 4 }"
                placeholder="输入消息... (Enter发送, Shift+Enter换行)"
                resize="none"
                @keyup.enter.prevent="handleEnterSubmit"
                class="input-area"
              />
            </div>
            <button class="send-btn" @click="submitReply" :disabled="!replyContent.trim() || submitting">
              <el-icon v-if="submitting" class="spin"><Loading /></el-icon>
              <template v-else>
                <el-icon><Promotion /></el-icon>
                <span>发送</span>
              </template>
            </button>
          </div>
        </template>
      </div>

      <!-- Right Panel - Order List -->
      <div class="right-panel glass-card" v-if="currentConsultation">
        <div class="right-panel-header">
          <div class="right-avatar">
            <el-avatar :size="56" :src="currentConsultation.avatar">
              {{ (currentConsultation.nickname || currentConsultation.username || 'U').charAt(0).toUpperCase() }}
            </el-avatar>
            <div class="right-user-info">
              <h3 class="right-user-name">{{ currentConsultation.nickname || currentConsultation.username || '用户' }}</h3>
              <span class="right-user-id">ID: {{ currentConsultation.userId }}</span>
            </div>
          </div>
        </div>

        <div class="right-tabs">
          <button 
            v-for="tab in rightTabs" 
            :key="tab.key"
            class="right-tab"
            :class="{ active: activeRightTab === tab.key }"
            @click="activeRightTab = tab.key"
          >
            <el-icon><component :is="tab.icon" /></el-icon>
            {{ tab.label }}
          </button>
        </div>

        <div class="right-content">
          <!-- Orders Tab -->
          <div v-if="activeRightTab === 'orders'" class="order-list">
            <div v-if="orders.length === 0" class="empty-panel">
              <el-icon><Document /></el-icon>
              <p>暂无订单</p>
              <span>该用户还没有下单</span>
            </div>
            <div v-for="order in orders" :key="order.id" class="order-item">
              <div class="order-header">
                <div class="order-header-left">
                  <span class="order-no">{{ order.orderNo }}</span>
                  <span class="order-time">{{ formatOrderTime(order.createdAt) }}</span>
                </div>
                <span class="order-status" :class="getOrderStatusClass(order)">{{ getOrderStatusText(order) }}</span>
              </div>
              <div class="order-products">
                <div v-for="(item, idx) in order.orderItems?.slice(0, 4)" :key="idx" class="order-product">
                  <img :src="item.productImage" :alt="item.productName" class="order-img" />
                </div>
                <div v-if="(order.orderItems?.length || 0) > 4" class="order-more">
                  +{{ order.orderItems.length - 4 }}
                </div>
              </div>
              <div class="order-footer">
                <div class="order-info">
                  <span class="order-name">{{ order.orderItems?.[0]?.productName || '商品' }}{{ (order.orderItems?.length || 0) > 1 ? ` 等${order.orderItems.length}件` : '' }}</span>
                </div>
                <div class="order-right">
                  <span class="order-amount">¥{{ order.payAmount }}</span>
                  <button class="order-detail-btn" @click="viewOrderDetail(order)">
                    查看
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- Info Tab -->
          <div v-else-if="activeRightTab === 'info'" class="user-info-panel">
            <div class="info-section">
              <h4 class="info-title">
                <el-icon><User /></el-icon>
                基本信息
              </h4>
              <div class="info-item">
                <span class="info-label">用户ID</span>
                <span class="info-value">{{ currentConsultation.userId }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">用户名</span>
                <span class="info-value">{{ currentConsultation.username || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">昵称</span>
                <span class="info-value">{{ currentConsultation.nickname || '-' }}</span>
              </div>
            </div>

            <div class="info-section">
              <h4 class="info-title">
                <el-icon><DataLine /></el-icon>
                统计信息
              </h4>
              <div class="info-stats">
                <div class="info-stat-item">
                  <span class="info-stat-num">{{ orders.length }}</span>
                  <span class="info-stat-label">订单数</span>
                </div>
                <div class="info-stat-item">
                  <span class="info-stat-num">{{ fullChatHistory.length }}</span>
                  <span class="info-stat-label">消息数</span>
                </div>
              </div>
            </div>
          </div>

          <!-- Other Tabs (Empty for now) -->
          <div v-else class="empty-panel">
            <el-icon><Document /></el-icon>
            <p>功能开发中</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ChatDotRound,
  Search,
  ChatLineSquare,
  RefreshRight,
  Delete,
  ChatLineRound,
  Shop,
  Loading,
  Document,
  UserFilled,
  Refresh,
  Bell,
  Lightning,
  Promotion,
  User,
  DataLine,
  List
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const searchKeyword = ref('')
const consultations = ref([])
const currentConsultation = ref(null)
const chatHistory = ref([])
const replyContent = ref('')
const submitting = ref(false)
const chatMessagesRef = ref(null)
const unreadCount = ref(0)
const activeRightTab = ref('orders')
const activeFilter = ref('all')
const orders = ref([])

const filterTabs = ref([
  { key: 'all', label: '全部' },
  { key: 'unread', label: '未读' }
])

const rightTabs = [
  { key: 'orders', label: '订单', icon: 'Document' },
  { key: 'info', label: '信息', icon: 'User' }
]

const quickReplies = [
  '您好，感谢您的咨询！',
  '商品正在备货中，请稍候~',
  '您的订单已发货，请注意查收~',
  '如有其他问题，欢迎随时咨询~',
  '祝您购物愉快！',
  '我们会尽快处理您的问题~'
]

const filteredConsultations = computed(() => {
  let result = consultations.value
  
  if (activeFilter.value === 'unread') {
    result = result.filter(c => c.isRead === 0)
  }
  
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(c => 
      (c.nickname?.toLowerCase() || '').includes(keyword) ||
      (c.username?.toLowerCase() || '').includes(keyword) ||
      (c.content?.toLowerCase() || '').includes(keyword)
    )
  }
  
  return result
})

const loadConsultations = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/seller/consultations',
      method: 'get',
      params: { page: 1, size: 1000 }
    })
    // Group by user, keep the latest one per user
    const grouped = {}
    ;(res.data.records || []).forEach(item => {
      if (!grouped[item.userId] || new Date(item.createdAt) > new Date(grouped[item.userId].createdAt)) {
        grouped[item.userId] = item
      }
    })
    consultations.value = Object.values(grouped)
  } catch (e) {
    console.error(e)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const loadUnreadCount = async () => {
  try {
    const res = await request({
      url: '/seller/consultations/unread-count',
      method: 'get'
    })
    unreadCount.value = res.data.count || 0
  } catch (e) {
    console.error(e)
  }
}

const selectConversation = async (conv) => {
  currentConsultation.value = conv
  
  // Mark as read
  if (conv.isRead === 0) {
    try {
      await request({
        url: `/seller/consultations/${conv.id}/mark-read`,
        method: 'put'
      })
      conv.isRead = 1
      loadUnreadCount()
    } catch (e) {
      console.error(e)
    }
  }
  
  // Load chat history
  await loadChatHistory(conv)
  
  // Load user's orders
  await loadUserOrders(conv.userId)
  
  // Scroll to bottom
  nextTick(() => scrollToBottom(false))
}

const loadChatHistory = async (conv) => {
  try {
    const res = await request({
      url: `/seller/consultations/${conv.id}`,
      method: 'get'
    })
    
    if (res.data && res.data.history) {
      chatHistory.value = res.data.history
    } else {
      chatHistory.value = []
    }
  } catch (e) {
    console.error(e)
    chatHistory.value = []
  }
}

const fullChatHistory = computed(() => {
  if (!currentConsultation.value) return []
  
  const history = chatHistory.value.map(msg => ({
    ...msg,
    senderType: msg.senderType || (msg.userId === currentConsultation.value?.userId ? 'USER' : 'SELLER')
  }))
  
  // Add the initial consultation message if not in history
  if (currentConsultation.value && !history.some(h => h.id === currentConsultation.value.id)) {
    history.unshift({
      id: currentConsultation.value.id,
      content: currentConsultation.value.content,
      senderType: 'USER',
      createdAt: currentConsultation.value.createdAt,
      orderData: currentConsultation.value.orderData
    })
  }
  
  return history.sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt))
})

watch(fullChatHistory, () => {
  scrollToBottom()
}, { deep: true })

const loadUserOrders = async (userId) => {
  try {
    const res = await request({
      url: `/seller/orders/user/${userId}`,
      method: 'get'
    })
    orders.value = res.data?.records || res.data || []
  } catch (e) {
    console.error(e)
    orders.value = []
  }
}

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
  const data = getOrderData(msg) || msg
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
  const data = getOrderData(msg) || msg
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
    // router.push(`/product/${items[0].productId}`)
  }
}

const viewOrderDetail = (order) => {
  ElMessage.info('订单详情功能开发中')
}

const applyQuickReply = (tpl) => {
  replyContent.value = tpl
}

const handleEnterSubmit = (event) => {
  if (event.shiftKey) {
    return
  }
  submitReply()
}

const submitReply = async () => {
  if (!replyContent.value.trim() || !currentConsultation.value) {
    ElMessage.warning('请输入回复内容')
    return
  }

  submitting.value = true
  try {
    await request({
      url: `/seller/consultations/${currentConsultation.value.id}/reply`,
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
  if (currentConsultation.value) {
    loadChatHistory(currentConsultation.value)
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

const scrollToBottom = (smooth = true) => {
  nextTick(() => {
    if (chatMessagesRef.value) {
      chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
    }
  })
}

const formatTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  const now = new Date()
  const diff = now - d
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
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

const formatOrderTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

onMounted(() => {
  loadConsultations()
  loadUnreadCount()
})
</script>

<style scoped>
.consultation-management {
  display: flex;
  flex-direction: column;
  padding: 6px;
  padding-top: 0;
  height: calc(100vh - 160px);
  box-sizing: border-box;
  width: 100%;
}

/* Messages Wrapper */
.messages-wrapper {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 6px;
  flex: 1;
  min-height: 0;
}

.messages-wrapper.has-right-panel {
  grid-template-columns: 360px 1fr 340px;
}

/* Left Panel */
.left-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 0;
}

.panel-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.panel-title .el-icon {
  font-size: 18px;
  color: var(--color-text-secondary);
}

.refresh-btn {
  width: 32px;
  height: 32px;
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

.refresh-btn:hover {
  background: var(--color-bg-glass);
  color: var(--color-text-primary);
}

.refresh-btn .spinning {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.search-box {
  padding: 12px 20px;
  border-bottom: 1px solid var(--color-border);
}

.search-box :deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px var(--color-border) inset;
  border-radius: 12px;
  background: var(--color-bg-secondary);
  transition: all var(--transition-fast);
}

.search-box :deep(.el-input__wrapper:hover),
.search-box :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--color-text-primary) inset;
}

.filter-tabs {
  display: flex;
  gap: 8px;
  padding: 12px 20px;
  border-bottom: 1px solid var(--color-border);
}

.filter-tab {
  flex: 1;
  padding: 10px 16px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: 12px;
  color: var(--color-text-tertiary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.filter-tab:hover {
  background: var(--color-bg-glass);
  color: var(--color-text-secondary);
  border-color: var(--color-text-tertiary);
}

.filter-tab.active {
  background: var(--color-bg-glass-hover);
  color: var(--color-text-primary);
  border-color: var(--color-text-primary);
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

.conversation-list {
  flex: 1;
  overflow-y: auto;
  min-height: 0;
}

.conversation-item {
  display: flex;
  gap: 12px;
  padding: 14px 20px;
  cursor: pointer;
  transition: all var(--transition-fast);
  border-bottom: 1px solid var(--color-border);
  position: relative;
  animation: fadeInUp 0.4s ease-out both;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.conversation-item:hover {
  background: var(--color-bg-glass);
}

.conversation-item.active {
  background: linear-gradient(90deg, var(--color-bg-glass-hover), transparent);
  border-left: 3px solid var(--color-text-primary);
}

.conversation-item.unread {
  background: linear-gradient(90deg, rgba(245, 158, 11, 0.08), transparent);
}

.conversation-avatar {
  position: relative;
  flex-shrink: 0;
}

.conversation-avatar :deep(.el-avatar) {
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #666 100%);
  color: var(--color-bg-primary);
  font-size: 18px;
  font-weight: 600;
}

.unread-dot {
  position: absolute;
  top: 0;
  right: 0;
  width: 12px;
  height: 12px;
  background: #f59e0b;
  border: 2px solid var(--color-bg-primary);
  border-radius: 50%;
  box-shadow: 0 0 0 2px rgba(245, 158, 11, 0.3);
}

.conversation-info {
  flex: 1;
  min-width: 0;
}

.conversation-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.message-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
  flex-shrink: 0;
}

.message-preview {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: flex;
  align-items: center;
  gap: 4px;
}

.message-preview .el-icon {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.empty-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: var(--color-text-tertiary);
  gap: 8px;
}

.empty-list .empty-icon {
  font-size: 48px;
  margin-bottom: 4px;
  opacity: 0.4;
}

.empty-list span {
  font-size: 12px;
}

/* Middle Panel */
.middle-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 0;
}

.empty-chat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--color-text-tertiary);
  padding: 60px;
  gap: 8px;
}

.empty-chat-icon {
  font-size: 72px;
  opacity: 0.3;
  margin-bottom: 8px;
}

.empty-chat-text {
  font-size: 15px;
  margin: 0;
  color: var(--color-text-secondary);
}

.empty-chat-hint {
  font-size: 13px;
  margin: 0;
  color: var(--color-text-tertiary);
}

.chat-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border);
  display: flex;
  justify-content: space-between;
  align-items: center;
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
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-status {
  font-size: 11px;
  color: #22c55e;
  background: rgba(34, 197, 94, 0.1);
  padding: 2px 8px;
  border-radius: 10px;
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
  border-radius: 10px;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.action-btn:hover {
  background: var(--color-bg-glass);
  color: var(--color-text-primary);
  border-color: var(--color-text-primary);
  transform: translateY(-1px);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: var(--color-bg-secondary);
  min-height: 0;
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
  font-size: 48px;
  opacity: 0.4;
}

.chat-empty p {
  margin: 0;
  font-size: 14px;
}

.chat-empty .empty-hint {
  font-size: 12px;
}

.chat-message {
  display: flex;
  gap: 10px;
  max-width: 82%;
  animation: messageIn 0.3s ease-out both;
}

@keyframes messageIn {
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
  margin-left: auto;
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

.chat-message.user .msg-avatar :deep(.el-avatar) {
  background: var(--color-bg-secondary);
  color: var(--color-text-primary);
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
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
  background: var(--color-bg-primary);
  color: var(--color-text-primary);
  border-bottom-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all var(--transition-fast);
}

.msg-bubble:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.chat-message.seller .msg-bubble {
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #333 100%);
  color: var(--color-bg-primary);
  border-bottom-left-radius: 16px;
  border-bottom-right-radius: 4px;
}

.msg-order-card {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 14px;
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
  border-radius: 16px;
  cursor: pointer;
  transition: all var(--transition-fast);
  max-width: 280px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.msg-order-card:hover {
  border-color: var(--color-text-primary);
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.order-card-label {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: var(--color-text-tertiary);
  margin-bottom: -4px;
}

.order-card-images {
  display: flex;
  gap: 6px;
}

.order-card-img {
  width: 64px;
  height: 64px;
  object-fit: cover;
  border-radius: 10px;
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
}

.order-card-more {
  width: 64px;
  height: 64px;
  border-radius: 10px;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: var(--color-text-tertiary);
  font-weight: 600;
}

.order-card-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.order-card-title {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.order-card-desc {
  font-size: 13px;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-weight: 500;
}

.order-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-card-price {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.order-card-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
}

.msg-time {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

/* Quick Replies */
.quick-replies {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 14px 20px;
  background: var(--color-bg-primary);
  border-top: 1px solid var(--color-border);
}

.quick-reply-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: var(--color-text-tertiary);
  font-weight: 500;
}

.quick-reply-title .el-icon {
  color: #1890ff;
}

.quick-reply-list {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.quick-reply {
  flex-shrink: 0;
  padding: 8px 16px;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  border-radius: 20px;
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
  transform: translateY(-1px);
}

/* Chat Input */
.chat-input-area {
  display: flex;
  gap: 12px;
  padding: 14px 20px;
  background: var(--color-bg-primary);
  border-top: 1px solid var(--color-border);
  align-items: flex-end;
}

.input-wrapper {
  flex: 1;
}

.input-area :deep(.el-textarea__inner) {
  border-radius: 12px;
  padding: 12px 16px;
  font-size: 14px;
  line-height: 1.6;
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  color: var(--color-text-primary);
  transition: all var(--transition-fast);
}

.input-area :deep(.el-textarea__inner:focus) {
  border-color: var(--color-text-primary);
  box-shadow: 0 0 0 3px rgba(0, 0, 0, 0.05);
}

.send-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #333 100%);
  border: none;
  color: var(--color-bg-primary);
  font-size: 14px;
  font-weight: 600;
  border-radius: 12px;
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  min-width: 90px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.send-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.25);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.spin {
  animation: spin 1s linear infinite;
}

/* Right Panel */
.right-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 0;
}

.right-panel-header {
  padding: 20px;
  border-bottom: 1px solid var(--color-border);
}

.right-avatar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.right-avatar :deep(.el-avatar) {
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #666 100%);
}

.right-user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.right-user-name {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.right-user-id {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.right-tabs {
  display: flex;
  border-bottom: 1px solid var(--color-border);
}

.right-tab {
  flex: 1;
  padding: 14px 12px;
  background: transparent;
  border: none;
  color: var(--color-text-secondary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.right-tab:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
}

.right-tab.active {
  color: var(--color-text-primary);
  font-weight: 600;
}

.right-tab.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 36px;
  height: 2px;
  background: var(--color-text-primary);
  border-radius: 2px 2px 0 0;
}

.right-content {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  min-height: 0;
}

.empty-panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: var(--color-text-tertiary);
  text-align: center;
  gap: 8px;
}

.empty-panel .el-icon {
  font-size: 48px;
  margin-bottom: 4px;
  opacity: 0.3;
}

.empty-panel span {
  font-size: 12px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-item {
  padding: 14px;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  transition: all var(--transition-fast);
}

.order-item:hover {
  border-color: var(--color-text-primary);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.order-header-left {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.order-no {
  font-size: 12px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.order-time {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.order-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
  flex-shrink: 0;
}

.order-products {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.order-products .order-product {
  position: relative;
  width: 48px;
  height: 48px;
  border-radius: 8px;
  overflow: hidden;
  background: var(--color-bg-secondary);
  padding: 0;
}

.order-products .order-product img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.order-more {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: var(--color-text-tertiary);
  font-weight: 600;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-info {
  flex: 1;
  min-width: 0;
}

.order-name {
  font-size: 12px;
  color: var(--color-text-secondary);
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 8px;
}

.order-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.order-amount {
  font-size: 15px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.order-detail-btn {
  padding: 4px 10px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: 6px;
  color: var(--color-text-secondary);
  font-size: 11px;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.order-detail-btn:hover {
  background: var(--color-bg-glass);
  color: var(--color-text-primary);
  border-color: var(--color-text-primary);
}

/* User Info Panel */
.user-info-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-secondary);
  margin: 0;
  display: flex;
  align-items: center;
  gap: 6px;
}

.info-title .el-icon {
  color: var(--color-text-tertiary);
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: var(--color-bg-glass);
  border-radius: 10px;
  border: 1px solid var(--color-border);
}

.info-label {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.info-value {
  font-size: 13px;
  color: var(--color-text-primary);
  font-weight: 500;
}

.info-stats {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.info-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 12px;
  background: var(--color-bg-glass);
  border-radius: 12px;
  border: 1px solid var(--color-border);
  gap: 6px;
}

.info-stat-num {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.info-stat-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

/* Status Colors */
.order-card-status.status-pending,
.order-status.status-pending {
  color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
}

.order-card-status.status-confirmed,
.order-status.status-confirmed {
  color: #f59e0b;
  background: rgba(245, 158, 11, 0.1);
}

.order-card-status.status-delivered,
.order-status.status-delivered {
  color: #1890ff;
  background: rgba(24, 144, 255, 0.1);
}

.order-card-status.status-completed,
.order-status.status-completed {
  color: #22c55e;
  background: rgba(34, 197, 94, 0.1);
}

.order-card-status.status-cancelled,
.order-status.status-cancelled {
  color: #999999;
  background: rgba(153, 153, 153, 0.1);
}

/* Responsive */
@media (max-width: 1400px) {
  .messages-wrapper {
    grid-template-columns: 300px 1fr;
  }

  .messages-wrapper.has-right-panel {
    grid-template-columns: 300px 1fr 300px;
  }
}

@media (max-width: 1200px) {
  .messages-wrapper {
    grid-template-columns: 280px 1fr;
  }

  .messages-wrapper.has-right-panel {
    grid-template-columns: 280px 1fr;
  }

  .right-panel {
    display: none;
  }
}

@media (max-width: 768px) {
  .consultation-management {
    padding: 12px;
  }

  .messages-wrapper {
    grid-template-columns: 1fr;
  }

  .left-panel {
    display: none;
  }

  .left-panel.mobile-visible {
    display: flex;
    position: fixed;
    top: 80px;
    left: 12px;
    right: 12px;
    bottom: 12px;
    z-index: 100;
  }

  .page-title {
    font-size: 22px;
  }
}
</style>
