<template>
  <div class="messages-page">
    <!-- Header -->
    <header class="header glass">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">Designer Toy Mall</span>
        </div>

        <button class="back-btn" @click="router.go(-1)">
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
            我的消息
          </h1>
        </div>

        <!-- Messages Container -->
        <div class="messages-wrapper">
          <!-- Left Panel - Conversation List -->
          <div class="left-panel glass-card">
            <div class="panel-header">
              <h2 class="panel-title">
                最近联系人
                <el-badge :value="totalUnread" :hidden="totalUnread === 0" class="unread-badge" />
              </h2>
            </div>
            
            <!-- Search Box -->
            <div class="search-box">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索最近联系人"
                :prefix-icon="Search"
                clearable
              />
            </div>

            <!-- Conversation List -->
            <div class="conversation-list" v-loading="loading">
              <div
                v-for="(conv, index) in filteredConversations"
                :key="conv.sellerId"
                class="conversation-item"
                :class="{ 
                  'active': currentConversation?.sellerId === conv.sellerId, 
                  'unread': conv.unread > 0 
                }"
                :style="{ animationDelay: `${index * 0.05}s` }"
                @click="selectConversation(conv)"
              >
                <div class="conversation-avatar">
                  <el-avatar :size="48" :src="conv.sellerAvatar">
                    {{ (conv.sellerName || '商').charAt(0) }}
                  </el-avatar>
                  <div v-if="conv.unread > 0" class="unread-dot"></div>
                </div>
                <div class="conversation-info">
                  <div class="conversation-top">
                    <span class="seller-name">{{ conv.sellerName || '商家客服' }}</span>
                    <span class="message-time">{{ formatTime(conv.lastTime) }}</span>
                  </div>
                  <p class="message-preview">{{ conv.lastMessage || '暂无消息' }}</p>
                </div>
              </div>

              <div v-if="!loading && filteredConversations.length === 0" class="empty-list">
                <el-icon class="empty-icon"><ChatLineSquare /></el-icon>
                <p>暂无消息记录</p>
              </div>
            </div>
          </div>

          <!-- Middle Panel - Chat Area -->
          <div class="middle-panel glass-card">
            <div v-if="!currentConversation" class="empty-chat">
              <el-icon class="empty-chat-icon"><ChatDotRound /></el-icon>
              <p class="empty-chat-text">选择一个会话开始聊天</p>
            </div>

            <template v-else>
              <!-- Chat Header -->
              <div class="chat-header">
                <div class="chat-seller">
                  <el-avatar :size="40" :src="currentConversation.sellerAvatar">
                    {{ (currentConversation.sellerName || '商').charAt(0) }}
                  </el-avatar>
                  <div class="chat-seller-info">
                    <h3 class="chat-seller-name">{{ currentConversation.sellerName || '商家客服' }}</h3>
                    <span class="chat-status">
                      <el-icon><CircleCheck /></el-icon>
                      在线
                    </span>
                  </div>
                </div>
              </div>

              <!-- Quick Actions -->
              <div class="quick-actions">
                <div class="quick-item" @click="handleQuickAction('goods')">
                  <el-icon :size="24"><Goods /></el-icon>
                  <span>商品咨询</span>
                </div>
                <div class="quick-item" @click="handleQuickAction('price')">
                  <el-icon :size="24"><Coin /></el-icon>
                  <span>价保申请</span>
                </div>
                <div class="quick-item" @click="handleQuickAction('return')">
                  <el-icon :size="24"><Service /></el-icon>
                  <span>退货/售后</span>
                </div>
                <div class="quick-item" @click="handleQuickAction('invoice')">
                  <el-icon :size="24"><Document /></el-icon>
                  <span>发票服务</span>
                </div>
                <div class="quick-item" @click="handleQuickAction('account')">
                  <el-icon :size="24"><Lock /></el-icon>
                  <span>账户安全</span>
                </div>
                <div class="quick-item" @click="handleQuickAction('other')">
                  <el-icon :size="24"><Tools /></el-icon>
                  <span>其他问题</span>
                </div>
              </div>

              <!-- Chat Messages -->
              <div class="chat-messages" ref="chatMessagesRef">
                <div v-if="messages.length === 0" class="chat-empty">
                  <el-icon :size="40"><ChatLineRound /></el-icon>
                  <p>暂无消息记录，开始对话吧！</p>
                </div>

                <template v-else>
                  <div
                    v-for="(msg, index) in messages"
                    :key="index"
                    :class="['chat-message', msg.isMine ? 'user' : 'seller']"
                  >
                    <div v-if="!msg.isMine" class="msg-avatar">
                      <el-avatar :size="36" :src="currentConversation.sellerAvatar">
                        <el-icon v-if="!currentConversation.sellerAvatar"><Shop /></el-icon>
                      </el-avatar>
                    </div>
                    <div v-if="msg.isMine" class="msg-avatar">
                      <el-avatar :size="36" :src="userStore.userInfo.avatar">
                        {{ (userStore.userInfo.nickname || userStore.userInfo.username || 'U').charAt(0).toUpperCase() }}
                      </el-avatar>
                    </div>
                    <div class="msg-content">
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
                      <div v-else class="msg-bubble">{{ msg.content }}</div>
                      <div class="msg-time">{{ formatMessageTime(msg.createdAt) }}</div>
                    </div>
                  </div>
                </template>
              </div>

              <!-- Quick Replies -->
              <div class="quick-replies">
                <div class="quick-reply" v-for="reply in quickReplies" :key="reply" @click="sendQuickReply(reply)">
                  {{ reply }}
                </div>
              </div>

              <!-- Chat Input -->
              <div class="chat-input-area">
                <div class="input-actions">
                  <button class="input-btn" title="表情">
                    <el-icon><ChatLineRound /></el-icon>
                  </button>
                  <button class="input-btn" title="图片">
                    <el-icon><Picture /></el-icon>
                  </button>
                  <button class="input-btn" title="订单">
                    <el-icon><Document /></el-icon>
                  </button>
                </div>
                <div class="input-wrapper">
                  <textarea
                    v-model="messageInput"
                    class="message-textarea"
                    placeholder="请输入您想咨询的问题..."
                    rows="2"
                    @keydown.enter.ctrl.prevent="sendMessage"
                  ></textarea>
                </div>
                <button class="send-btn" @click="sendMessage" :disabled="sending">
                  <el-icon v-if="sending" class="spin"><Loading /></el-icon>
                  <span v-else>发送</span>
                </button>
              </div>
              <div class="input-hint">按 Ctrl + Enter 发送</div>
            </template>
          </div>

          <!-- Right Panel - Order List -->
          <div class="right-panel glass-card">
            <div class="right-tabs">
              <button
                v-for="tab in rightTabs"
                :key="tab.key"
                class="right-tab"
                :class="{ 'active': activeRightTab === tab.key }"
                @click="activeRightTab = tab.key"
              >
                {{ tab.label }}
              </button>
            </div>
            <div class="right-content">
              <!-- Orders Tab -->
              <div v-if="activeRightTab === 'orders'" class="order-list">
                <div v-if="orders.length === 0" class="empty-panel">
                  <el-icon><Document /></el-icon>
                  <p>暂无订单</p>
                </div>
                <div v-for="order in orders" :key="order.id" class="order-item">
                  <div class="order-header">
                    <div class="order-header-left">
                      <span class="order-no">{{ order.orderNo }}</span>
                      <span class="order-time">{{ formatOrderTime(order.createdAt) }}</span>
                    </div>
                    <span class="order-status" :class="getOrderStatusClass(order.orderStatus)">{{ getOrderStatusText(order.orderStatus) }}</span>
                  </div>
                  <div class="order-products">
                    <div v-for="(item, idx) in order.orderItems?.slice(0, 3)" :key="idx" class="order-product">
                      <img :src="item.productImage" :alt="item.productName" class="order-img" />
                    </div>
                    <div v-if="(order.orderItems?.length || 0) > 3" class="order-more">
                      +{{ order.orderItems.length - 3 }}
                    </div>
                  </div>
                  <div class="order-footer">
                    <div class="order-info">
                      <span class="order-name">{{ order.orderItems?.[0]?.productName || '商品' }}{{ (order.orderItems?.length || 0) > 1 ? ` 等${order.orderItems.length}件` : '' }}</span>
                      <span class="order-amount">¥{{ order.payAmount }}</span>
                    </div>
                    <button class="order-btn" @click="consultOrder(order)">咨询</button>
                  </div>
                </div>
              </div>

              <!-- Browse Tab -->
              <div v-else-if="activeRightTab === 'browse'" class="browse-list">
                <div v-if="browseHistory.length === 0" class="empty-panel">
                  <el-icon><Document /></el-icon>
                  <p>暂无浏览记录</p>
                </div>
                <div v-for="item in browseHistory" :key="item.id" class="browse-item">
                  <img :src="item.mainImage || item.image" :alt="item.name" class="browse-img" />
                  <div class="browse-info">
                    <p class="browse-name">{{ item.name }}</p>
                    <p class="browse-price">¥{{ item.price }}</p>
                  </div>
                  <button class="browse-btn" @click="consultProduct(item)">咨询</button>
                </div>
              </div>

              <!-- Favorite Tab -->
              <div v-else-if="activeRightTab === 'favorite'" class="favorite-list">
                <div v-if="favorites.length === 0" class="empty-panel">
                  <el-icon><Document /></el-icon>
                  <p>暂无收藏</p>
                </div>
                <div v-for="item in favorites" :key="item.id" class="favorite-item">
                  <img :src="item.mainImage || item.image" :alt="item.name" class="favorite-img" />
                  <div class="favorite-info">
                    <p class="favorite-name">{{ item.name }}</p>
                    <p class="favorite-price">¥{{ item.price }}</p>
                  </div>
                  <button class="favorite-btn" @click="consultProduct(item)">咨询</button>
                </div>
              </div>

              <!-- Cart Tab -->
              <div v-else-if="activeRightTab === 'cart'" class="cart-list">
                <div v-if="cartItems.length === 0" class="empty-panel">
                  <el-icon><Document /></el-icon>
                  <p>购物车是空的</p>
                </div>
                <div v-for="item in cartItems" :key="item.id" class="cart-item">
                  <img :src="item.product?.mainImage || item.product?.image" :alt="item.product?.name" class="cart-img" />
                  <div class="cart-info">
                    <p class="cart-name">{{ item.product?.name || '商品' }}</p>
                    <p class="cart-price">¥{{ item.product?.price }} x {{ item.quantity }}</p>
                  </div>
                  <button class="cart-btn" @click="consultProduct(item.product)">咨询</button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- Footer -->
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft,
  ChatDotRound,
  ChatLineSquare,
  ChatLineRound,
  Picture,
  Document,
  CircleCheck,
  Goods,
  Service,
  Coin,
  Lock,
  Tools,
  Shop,
  Loading,
  Search
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
import { getOrderList } from '@/api/order'
import { getCartList } from '@/api/cart'
import { getFavoriteList } from '@/api/favorite'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const searchKeyword = ref('')
const conversations = ref([])
const currentConversation = ref(null)
const messageInput = ref('')
const chatMessagesRef = ref(null)
const messages = ref([])
const sending = ref(false)
const activeRightTab = ref('orders')

const rightTabs = [
  { key: 'orders', label: '订单' },
  { key: 'browse', label: '浏览' },
  { key: 'favorite', label: '关注' },
  { key: 'cart', label: '购物车' }
]

const quickReplies = [
  '发货时间',
  '如何退货退款',
  '修改收货地址',
  '物流信息',
  '商品质量问题'
]

const orders = ref([])
const cartItems = ref([])
const favorites = ref([])
const browseHistory = ref([])
const orderCardsCache = ref([])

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

const loadOrders = async () => {
  try {
    const res = await getOrderList({ page: 1, size: 10 })
    if (res.data?.records) {
      orders.value = res.data.records
    }
  } catch (e) {
    console.error('加载订单失败:', e)
  }
}

const loadCartItems = async () => {
  try {
    const res = await getCartList()
    if (res.data) {
      cartItems.value = res.data
    }
  } catch (e) {
    console.error('加载购物车失败:', e)
  }
}

const loadFavorites = async () => {
  try {
    const res = await getFavoriteList()
    if (res.data) {
      favorites.value = res.data
    }
  } catch (e) {
    console.error('加载收藏失败:', e)
  }
}

const loadBrowseHistory = () => {
  try {
    const history = localStorage.getItem('browseHistory')
    if (history) {
      browseHistory.value = JSON.parse(history)
    }
  } catch (e) {
    console.error('加载浏览历史失败:', e)
  }
}

const loadAllData = async () => {
  if (!userStore.isLoggedIn()) return
  await Promise.all([
    loadOrders(),
    loadCartItems(),
    loadFavorites(),
    loadBrowseHistory()
  ])
}

const totalUnread = computed(() => {
  return conversations.value.reduce((sum, c) => sum + (c.unread || 0), 0)
})

const filteredConversations = computed(() => {
  if (!searchKeyword.value) return conversations.value
  return conversations.value.filter(c =>
    (c.sellerName || '').toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

const loadConversations = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/messages/conversations',
      method: 'get'
    })
    if (res.data) {
      conversations.value = res.data
      if (res.data.length > 0 && !currentConversation.value) {
        currentConversation.value = res.data[0]
      }
    }
  } catch (e) {
    console.error('加载会话列表失败:', e)
    conversations.value = []
    currentConversation.value = null
  } finally {
    loading.value = false
  }
}

const loadHistory = async () => {
  if (!currentConversation.value?.sellerId) return
  console.log('加载历史消息, sellerId:', currentConversation.value.sellerId)
  if (!userStore.isLoggedIn()) {
    router.push('/login')
    return
  }
  try {
    const res = await request({
      url: `/messages/history/${currentConversation.value.sellerId}`,
      method: 'get'
    })
    if (res.data && res.data.messages) {
      messages.value = res.data.messages.map(msg => {
        // 优先使用后端返回的订单数据
        if (msg.orderData) {
          const orderData = msg.orderData
          return {
            ...msg,
            isMine: msg.senderType === 'USER',
            type: 'order',
            orderNo: orderData.orderNo,
            orderStatus: orderData.orderStatus,
            payAmount: orderData.payAmount,
            orderItems: orderData.orderItems || []
          }
        }
        // 后备方案：使用 localStorage 缓存
        const isOrderMsg = msg.content && msg.content.startsWith('【订单咨询】订单号：')
        if (isOrderMsg) {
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
                  isMine: msg.senderType === 'USER',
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
        return {
          ...msg,
          isMine: msg.senderType === 'USER'
        }
      })
    } else {
      messages.value = []
    }
    nextTick(() => scrollToBottom())
  } catch (e) {
    console.error('加载消息历史失败:', e)
    messages.value = []
  }
}

const selectConversation = (conv) => {
  console.log('选择会话:', conv.sellerId, conv.sellerName)
  currentConversation.value = conv
  conv.unread = 0
  loadHistory()
}

watch(() => currentConversation.value?.sellerId, (newVal, oldVal) => {
  if (newVal && newVal !== oldVal) {
    loadHistory()
  }
})

const actionLabels = {
  goods: '商品咨询',
  price: '价保申请',
  return: '退货/售后',
  invoice: '发票服务',
  account: '账户安全',
  other: '其他问题'
}

const handleQuickAction = (key) => {
  messageInput.value = `【${actionLabels[key]}】`
}

const sendQuickReply = (reply) => {
  messageInput.value = reply
  sendMessage()
}

const sendMessage = async () => {
  if (!messageInput.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }

  if (!userStore.isLoggedIn()) {
    router.push('/login')
    return
  }

  if (!currentConversation.value?.sellerId) {
    ElMessage.warning('请先选择一个会话')
    return
  }

  sending.value = true
  try {
    console.log('发送消息到商家:', currentConversation.value?.sellerId, '内容:', messageInput.value)
    const data = { content: messageInput.value, sellerId: currentConversation.value.sellerId }
    await request({
      url: `/messages/to-seller/0`,
      method: 'post',
      data: data
    })

    messages.value.push({
      content: messageInput.value,
      senderType: 'USER',
      isMine: true,
      createdAt: new Date().toISOString()
    })

    messageInput.value = ''
    nextTick(() => scrollToBottom())
  } catch (e) {
    console.error('发送消息失败:', e)
    ElMessage.error('发送失败，请重试')
  } finally {
    sending.value = false
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (chatMessagesRef.value) {
    chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
  }
}

const consultOrder = async (order) => {
  if (!userStore.isLoggedIn()) {
    router.push('/login')
    return
  }

  if (!currentConversation.value?.sellerId) {
    ElMessage.warning('请先选择一个会话')
    return
  }

  sending.value = true
  try {
    const orderCardData = {
      orderNo: order.orderNo,
      orderStatus: order.orderStatus,
      payAmount: order.payAmount,
      orderItems: order.orderItems
    }

    await request({
      url: `/messages/to-seller/0`,
      method: 'post',
      data: { 
        content: `【订单咨询】订单号：${order.orderNo}`,
        sellerId: currentConversation.value.sellerId
      }
    })

    messages.value.push({
      type: 'order',
      ...orderCardData,
      senderType: 'USER',
      isMine: true,
      createdAt: new Date().toISOString()
    })

    const cacheKey = `order_card_${order.orderNo}`
    localStorage.setItem(cacheKey, JSON.stringify(orderCardData))
    orderCardsCache.value.push({ orderNo: order.orderNo, data: orderCardData })

    nextTick(() => scrollToBottom())
    ElMessage.success('订单咨询已发送')
  } catch (e) {
    console.error('发送订单咨询失败:', e)
    ElMessage.error('发送失败，请重试')
  } finally {
    sending.value = false
  }
}

const consultProduct = (product) => {
  const name = product.name || product.productName || '商品'
  const productId = product.id || product.productId
  messageInput.value = `【商品咨询】我想咨询这个商品：${name}`
  if (productId) {
    sessionStorage.setItem('consultProductId', productId)
  }
}

const goToProduct = (productId) => {
  if (productId) {
    router.push(`/product/${productId}`)
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

const formatMessageTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const isToday = date.toDateString() === now.toDateString()

  if (isToday) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

const formatOrderTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

onMounted(() => {
  loadConversations()
  loadAllData()
})
</script>

<style scoped>
.messages-page {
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

.main-content {
  max-width: 1400px;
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

/* Messages Wrapper - Three Columns */
.messages-wrapper {
  display: grid;
  grid-template-columns: 300px 1fr 280px;
  gap: 20px;
  min-height: 600px;
}

/* Left Panel */
.left-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.panel-header {
  padding: 20px;
  border-bottom: 1px solid var(--color-border);
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.unread-badge :deep(.el-badge__content) {
  background: var(--color-text-primary);
  border: none;
}

.search-box {
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border);
}

.search-box :deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px var(--color-border) inset;
  border-radius: 20px;
  background: var(--color-bg-secondary);
}

.search-box :deep(.el-input__wrapper:hover),
.search-box :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--color-text-primary) inset;
}

.conversation-list {
  flex: 1;
  overflow-y: auto;
  max-height: 500px;
}

.conversation-item {
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  cursor: pointer;
  transition: all var(--transition-fast);
  border-bottom: 1px solid var(--color-border);
  position: relative;
  animation: fadeInUp 0.4s ease-out both;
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

.conversation-item:hover {
  background: var(--color-bg-glass);
}

.conversation-item.active {
  background: var(--color-bg-glass-hover);
}

.conversation-item.unread::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 40px;
  background: var(--color-text-primary);
  border-radius: 0 2px 2px 0;
}

.conversation-avatar {
  position: relative;
  flex-shrink: 0;
}

.conversation-avatar :deep(.el-avatar) {
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #666 100%);
  color: var(--color-bg-primary);
  font-size: 16px;
  font-weight: 600;
}

.unread-dot {
  position: absolute;
  top: -2px;
  right: -2px;
  width: 14px;
  height: 14px;
  background: var(--color-text-primary);
  border: 2px solid var(--color-bg-primary);
  border-radius: 50%;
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

.seller-name {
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
}

.empty-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: var(--color-text-tertiary);
}

.empty-list .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
  opacity: 0.5;
}

/* Middle Panel */
.middle-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.empty-chat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--color-text-tertiary);
  padding: 60px;
}

.empty-chat-icon {
  font-size: 72px;
  opacity: 0.5;
  margin-bottom: 16px;
}

.empty-chat-text {
  font-size: 14px;
  margin: 0;
}

.chat-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-bg-primary);
}

.chat-seller {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-seller :deep(.el-avatar) {
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #666 100%);
}

.chat-seller-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.chat-seller-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.chat-status {
  font-size: 12px;
  color: #52c41a;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* Quick Actions */
.quick-actions {
  display: flex;
  gap: 8px;
  padding: 12px 16px;
  border-bottom: 1px solid var(--color-border);
  overflow-x: auto;
  background: var(--color-bg-secondary);
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 10px 12px;
  background: var(--color-bg-glass);
  border-radius: 8px;
  cursor: pointer;
  transition: all var(--transition-fast);
  flex-shrink: 0;
  min-width: 60px;
}

.quick-item:hover {
  background: var(--color-bg-glass-hover);
  transform: translateY(-2px);
}

.quick-item .el-icon {
  color: var(--color-text-secondary);
  transition: color var(--transition-fast);
}

.quick-item:hover .el-icon {
  color: var(--color-text-primary);
}

.quick-item span {
  font-size: 11px;
  color: var(--color-text-secondary);
  transition: color var(--transition-fast);
}

.quick-item:hover span {
  color: var(--color-text-primary);
}

/* Chat Messages */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  background: var(--color-bg-secondary);
  max-height: 350px;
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

.chat-empty .el-icon {
  opacity: 0.5;
}

.chat-empty p {
  margin: 0;
  font-size: 14px;
}

.chat-message {
  display: flex;
  gap: 10px;
  max-width: 80%;
  animation: fadeInUp 0.3s ease-out;
}

.chat-message.seller {
  align-self: flex-start;
}

.chat-message.user {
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

.chat-message.user .msg-avatar :deep(.el-avatar) {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.msg-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.chat-message.user .msg-content {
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

.chat-message.user .msg-bubble {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  border-bottom-left-radius: 14px;
  border-bottom-right-radius: 4px;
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

.chat-message.user .msg-order-card {
  background: var(--color-bg-secondary);
}

.msg-time {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

/* Quick Replies */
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

/* Chat Input */
.chat-input-area {
  display: flex;
  gap: 10px;
  padding: 12px 16px;
  background: var(--color-bg-primary);
  border-top: 1px solid var(--color-border);
  align-items: flex-end;
}

.input-actions {
  display: flex;
  gap: 4px;
}

.input-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: transparent;
  color: var(--color-text-secondary);
  cursor: pointer;
  border-radius: 6px;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
}

.input-btn:hover {
  background: var(--color-bg-glass);
  color: var(--color-text-primary);
}

.input-wrapper {
  flex: 1;
}

.message-textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  font-size: 14px;
  color: var(--color-text-primary);
  background: var(--color-bg-secondary);
  resize: none;
  font-family: inherit;
  outline: none;
  transition: all var(--transition-fast);
  min-height: 50px;
  max-height: 100px;
}

.message-textarea:focus {
  border-color: var(--color-text-primary);
  background: var(--color-bg-primary);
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
  opacity: 0.7;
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

/* Right Panel */
.right-panel {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.right-tabs {
  display: flex;
  border-bottom: 1px solid var(--color-border);
}

.right-tab {
  flex: 1;
  padding: 14px 8px;
  background: transparent;
  border: none;
  color: var(--color-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}

.right-tab:hover {
  color: var(--color-text-primary);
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
  width: 30px;
  height: 2px;
  background: var(--color-text-primary);
}

.right-content {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  max-height: 520px;
}

/* Empty Panel */
.empty-panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: var(--color-text-tertiary);
  text-align: center;
}

.empty-panel .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
  opacity: 0.5;
}

.empty-panel p {
  font-size: 14px;
}

/* Order List */
.order-list,
.browse-list,
.favorite-list,
.cart-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-item,
.browse-item,
.favorite-item,
.cart-item {
  padding: 12px;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  border-radius: 10px;
  transition: all var(--transition-fast);
}

.order-item:hover,
.browse-item:hover,
.favorite-item:hover,
.cart-item:hover {
  border-color: var(--color-text-primary);
  transform: translateY(-2px);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.order-header-left {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.order-no {
  font-size: 12px;
  font-weight: 600;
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
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.order-products .order-product {
  position: relative;
  width: 50px;
  height: 50px;
  border-radius: 6px;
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
  width: 50px;
  height: 50px;
  border-radius: 6px;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-footer .order-info {
  flex: 1;
  min-width: 0;
}

.order-footer .order-name {
  font-size: 12px;
  color: var(--color-text-secondary);
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 8px;
}

.order-footer .order-amount {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.order-footer .order-btn {
  flex-shrink: 0;
  margin-left: 8px;
}

.order-status.status-pending {
  color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
}

.order-status.status-confirmed {
  color: #fa8c16;
  background: rgba(250, 140, 22, 0.1);
}

.order-status.status-delivered {
  color: #1890ff;
  background: rgba(24, 144, 255, 0.1);
}

.order-status.status-completed {
  color: #52c41a;
  background: rgba(82, 196, 26, 0.1);
}

.order-status.status-cancelled {
  color: #999999;
  background: rgba(153, 153, 153, 0.1);
}

.order-product,
.browse-item,
.favorite-item,
.cart-item {
  display: flex;
  gap: 10px;
  align-items: center;
}

.order-img,
.browse-img,
.favorite-img,
.cart-img {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 6px;
  background: var(--color-bg-secondary);
  flex-shrink: 0;
}

.order-info,
.browse-info,
.favorite-info,
.cart-info {
  flex: 1;
  min-width: 0;
}

.order-name,
.browse-name,
.favorite-name,
.cart-name {
  font-size: 12px;
  color: var(--color-text-primary);
  margin: 0 0 4px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.order-price,
.browse-price,
.favorite-price,
.cart-price {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.order-actions,
.browse-item,
.favorite-item,
.cart-item {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
}

.order-btn,
.browse-btn,
.favorite-btn,
.cart-btn {
  padding: 4px 12px;
  background: transparent;
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
  font-size: 11px;
  border-radius: 12px;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.order-btn:hover,
.browse-btn:hover,
.favorite-btn:hover,
.cart-btn:hover {
  border-color: var(--color-text-primary);
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
}

/* Footer */
.footer {
  padding: 60px 0 40px;
  background: var(--color-bg-secondary);
  border-top: 1px solid var(--color-border);
}

.footer-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 40px;
}

.footer-logo {
  font-size: 28px;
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
  padding-top: 24px;
  border-top: 1px solid var(--color-border);
  text-align: center;
}

.footer-bottom p {
  font-size: 13px;
  color: var(--color-text-muted);
  margin: 0;
}

/* Responsive */
@media (max-width: 1200px) {
  .header {
    left: 16px;
    right: 16px;
  }

  .messages-wrapper {
    grid-template-columns: 260px 1fr;
  }

  .right-panel {
    display: none;
  }
}

@media (max-width: 768px) {
  .header {
    left: 12px;
    right: 12px;
  }

  .main {
    padding-top: 100px;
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
    top: 100px;
    left: 12px;
    right: 12px;
    bottom: 20px;
    z-index: 100;
  }

  .chat-messages {
    max-height: 300px;
  }

  .footer-content {
    flex-direction: column;
    gap: 24px;
  }

  .footer-links {
    flex-wrap: wrap;
    gap: 16px;
  }
}

@media (max-width: 576px) {
  .page-title {
    font-size: 24px;
  }

  .page-title .el-icon {
    font-size: 26px;
  }

  .quick-actions {
    padding: 8px;
  }

  .quick-item {
    padding: 8px;
    min-width: 50px;
  }

  .quick-item span {
    font-size: 10px;
  }

  .chat-header {
    padding: 12px 16px;
  }

  .chat-messages {
    padding: 16px;
  }

  .chat-input-area {
    padding: 10px 12px;
  }

  .send-btn {
    padding: 8px 16px;
  }
}
</style>
