<template>
  <div class="consultation-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-icon">
          <el-icon><ChatDotRound /></el-icon>
        </div>
        <div class="header-text">
          <h2>顾客消息</h2>
          <p>共 {{ total }} 条消息</p>
        </div>
      </div>
      <div class="header-stats">
        <div class="stat-item unread">
          <span class="stat-num">{{ unreadCount }}</span>
          <span class="stat-label">未读</span>
        </div>
        <div class="stat-item">
          <span class="stat-num">{{ todayCount }}</span>
          <span class="stat-label">今日</span>
        </div>
        <div class="stat-item">
          <span class="stat-num">{{ repliedCount }}</span>
          <span class="stat-label">已回复</span>
        </div>
      </div>
    </div>

    <div class="main-card glass-card">
      <div class="filter-card">
        <div class="filter-row">
          <div class="filter-group">
            <label>状态筛选</label>
            <el-select v-model="isReadFilter" placeholder="选择状态" clearable @change="handleFilterChange" class="filter-select">
              <el-option label="未读" :value="0" />
              <el-option label="已读" :value="1" />
            </el-select>
          </div>
          <div class="filter-group">
            <label>快捷回复</label>
            <div class="quick-reply-btns">
              <el-tag
                v-for="(tpl, idx) in quickReplies"
                :key="idx"
                class="quick-reply-tag"
                @click="applyQuickReply(tpl)"
              >
                {{ tpl }}
              </el-tag>
            </div>
          </div>
          <div class="filter-actions">
            <el-button @click="toggleManageMode" :type="manageMode ? 'primary' : 'default'">
              {{ manageMode ? '取消管理' : '管理' }}
            </el-button>
            <el-button v-if="manageMode && selectedConsultations.length > 0" type="danger" @click="confirmBatchDelete">
              删除选中 ({{ selectedConsultations.length }})
            </el-button>
            <el-button @click="resetFilter" class="reset-btn">
              <el-icon><RefreshRight /></el-icon>
              重置
            </el-button>
          </div>
        </div>
      </div>

      <div v-if="loading" class="loading-state">
        <el-icon class="loading-icon"><Loading /></el-icon>
        <span>加载中...</span>
      </div>

      <div v-else class="consultation-list">
        <div
          v-for="consultation in consultations"
          :key="consultation.id"
          :class="['consultation-card', consultation.isRead === 0 ? 'unread' : '']"
        >
          <div class="consultation-body" @click="!manageMode && openDetail(consultation)">
            <div v-if="manageMode" class="consultation-checkbox">
              <el-checkbox v-model="consultation.checked" @change="handleCheckboxChange(consultation)"></el-checkbox>
            </div>
            <el-avatar :size="48" :src="consultation.avatar" class="consultation-avatar">
              {{ (consultation.nickname || consultation.username || 'U').charAt(0).toUpperCase() }}
            </el-avatar>
            <div class="consultation-content">
              <div class="consultation-header">
                <span class="user-name">{{ consultation.nickname || consultation.username || `用户 #${consultation.userId}` }}</span>
                <span :class="['status-tag', consultation.isRead === 0 ? 'unread' : 'read']">
                  {{ consultation.isRead === 0 ? '未读' : '已读' }}
                </span>
              </div>
              <p class="consultation-preview">{{ consultation.content }}</p>
              <span class="consultation-time">{{ formatDate(consultation.createdAt) }}</span>
            </div>
            <div class="consultation-arrow" v-if="!manageMode">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
          <div class="consultation-actions" v-if="!manageMode">
            <el-button type="danger" size="small" @click.stop="confirmDelete(consultation.id)" circle>
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>

        <div v-if="consultations.length === 0" class="empty-state">
          <div class="empty-icon">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <p>暂无消息数据</p>
        </div>
      </div>

      <div class="pagination-wrapper" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, prev, pager, next"
          @size-change="loadConsultations"
          @current-change="loadConsultations"
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" destroy-on-close class="consultation-dialog">
      <div v-if="currentConsultation" class="chat-container">
        <div class="chat-header">
          <el-avatar :size="52" :src="currentConsultation.avatar" class="chat-avatar">
            {{ (currentConsultation.nickname || currentConsultation.username || 'U').charAt(0).toUpperCase() }}
          </el-avatar>
          <div class="chat-user-info">
            <span class="chat-username">{{ currentConsultation.nickname || currentConsultation.username || `用户 #${currentConsultation.userId}` }}</span>
            <span class="chat-time">{{ formatDate(currentConsultation.createdAt) }}</span>
          </div>
        </div>

        <div class="chat-messages" ref="chatMessagesRef">
          <div
            v-for="(msg, index) in fullChatHistory"
            :key="msg.id || index"
            :class="['message-item', msg.senderType === 'USER' ? 'user-message' : 'seller-message']"
          >
            <div v-if="msg.senderType === 'USER'" class="message-avatar">
              <el-avatar :size="44" :src="currentConsultation.avatar || ''" fit="cover">
                {{ (currentConsultation.nickname || currentConsultation.username || 'U').charAt(0).toUpperCase() }}
              </el-avatar>
            </div>
            <div class="message-content">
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
              <div v-else class="message-bubble" :class="msg.senderType === 'SELLER' ? 'seller' : ''">
                {{ msg.content }}
              </div>
              <div class="message-time">{{ formatDate(msg.createdAt) }}</div>
            </div>
          </div>
        </div>

        <div class="quick-reply-section">
          <div class="quick-label">快捷回复：</div>
          <div class="quick-btns">
            <el-tag
              v-for="(tpl, idx) in quickReplies"
              :key="idx"
              class="quick-tpl-tag"
              @click="applyQuickReplyToReply(tpl)"
            >
              {{ tpl }}
            </el-tag>
          </div>
        </div>

        <div class="chat-input">
          <el-input
            v-model="replyContent"
            type="textarea"
            :rows="2"
            placeholder="请输入回复内容..."
            resize="none"
            @keydown.enter.ctrl="submitReply"
          />
          <el-button type="primary" @click="submitReply" :loading="submitting" class="send-btn">
            <el-icon><Promotion /></el-icon>
            发送
          </el-button>
        </div>
        <div class="input-hint">按 Ctrl + Enter 发送</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading, ArrowRight, Promotion, Delete, RefreshRight, ChatDotRound } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const loading = ref(false)
const consultations = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)
const isReadFilter = ref(null)
const unreadCount = ref(0)
const todayCount = ref(0)
const repliedCount = ref(0)
const manageMode = ref(false)
const selectedConsultations = ref([])
const chatHistory = ref([])

const quickReplies = [
  '您好，感谢您的咨询！',
  '商品正在备货中，请稍候~',
  '您的订单已发货，请注意查收~',
  '如有其他问题，欢迎随时咨询~',
  '祝您购物愉快！'
]

const dialogVisible = ref(false)
const currentConsultation = ref(null)
const replyContent = ref('')
const submitting = ref(false)
const replies = ref([])
const hasReplied = ref(false)
const chatMessagesRef = ref(null)

const scrollToBottom = () => {
  if (chatMessagesRef.value) {
    nextTick(() => {
      chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
    })
  }
}

const dialogTitle = computed(() => {
  if (!currentConsultation.value) return '消息详情'
  return currentConsultation.value.username
    ? `与 ${currentConsultation.value.username} 的对话`
    : `与用户 #${currentConsultation.value.userId} 的对话`
})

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

  history.push(...replies.value)

  return history.sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt))
})

const isOrderMessage = (msg) => {
  return msg.content && msg.content.startsWith('【订单咨询】')
}

const getOrderData = (msg) => {
  if (msg.orderData) return msg.orderData
  const orderNoMatch = msg.content?.match(/订单号：([A-Z0-9]+)/)
  const orderNo = orderNoMatch ? orderNoMatch[1] : null
  if (orderNo) {
    const cacheKey = `order_card_${orderNo}`
    const cached = localStorage.getItem(cacheKey)
    if (cached) {
      try {
        return JSON.parse(cached)
      } catch (e) {}
    }
  }
  return null
}

const getOrderItems = (msg) => {
  const data = getOrderData(msg)
  return data?.orderItems || []
}

const getOrderTitle = (msg) => {
  const data = getOrderData(msg)
  return data ? `订单号：${data.orderNo}` : msg.content || '订单'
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

const loadConsultations = async () => {
  loading.value = true
  try {
    const params = {
      page: pageNum.value,
      size: pageSize.value
    }
    if (isReadFilter.value !== null) {
      params.isRead = isReadFilter.value
    }
    const res = await request({
      url: '/seller/consultations',
      method: 'get',
      params
    })
    consultations.value = (res.data.records || []).map(item => ({
      ...item,
      checked: false
    }))
    total.value = res.data.total || 0

    const today = new Date().toISOString().slice(0, 10)
    todayCount.value = consultations.value.filter(c => c.createdAt && c.createdAt.startsWith(today)).length

    selectedConsultations.value = []
  } catch (e) {
    console.error(e)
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

const loadRepliedCount = async () => {
  try {
    const res = await request({
      url: '/seller/consultations',
      method: 'get',
      params: { page: 1, size: 1000 }
    })
    const all = res.data.records || []
    repliedCount.value = all.filter(c => {
      return all.some(other => other.userId === c.userId && other.senderType === 'SELLER' && other.id > c.id)
    }).length
  } catch (e) {
    console.error(e)
  }
}

const handleFilterChange = () => {
  pageNum.value = 1
  loadConsultations()
}

const resetFilter = () => {
  isReadFilter.value = null
  pageNum.value = 1
  loadConsultations()
}

const applyQuickReply = (tpl) => {
  replyContent.value = tpl
}

const applyQuickReplyToReply = (tpl) => {
  replyContent.value = tpl
}

const openDetail = async (consultation) => {
  currentConsultation.value = consultation
  hasReplied.value = false
  replies.value = []
  chatHistory.value = []
  replyContent.value = ''

  try {
    const res = await request({
      url: `/seller/consultations/${consultation.id}`,
      method: 'get'
    })

    if (res.data && res.data.history) {
      chatHistory.value = res.data.history.map(msg => {
        if (msg.content && msg.content.startsWith('【订单咨询】订单号：')) {
          const orderNoMatch = msg.content.match(/订单号：([A-Z0-9]+)/)
          const orderNo = orderNoMatch ? orderNoMatch[1] : null
          if (orderNo) {
            const cacheKey = `order_card_${orderNo}`
            const cachedData = localStorage.getItem(cacheKey)
            if (cachedData) {
              try {
                const orderData = JSON.parse(cachedData)
                return { ...msg, orderData }
              } catch (e) {}
            }
          }
        }
        return msg
      })
      replies.value = chatHistory.value.filter(msg => msg.senderType === 'SELLER')
      hasReplied.value = replies.value.length > 0
    }

    if (consultation.isRead === 0) {
      loadUnreadCount()
      loadConsultations()
    }

    scrollToBottom()
  } catch (e) {
    console.error(e)
  }

  dialogVisible.value = true
  nextTick(() => {
    scrollToBottom()
  })
}

const submitReply = async () => {
  if (!replyContent.value.trim()) {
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

    replies.value.push(newReply)
    chatHistory.value.push(newReply)

    loadConsultations()
    loadRepliedCount()
    scrollToBottom()
  } catch (e) {
    console.error(e)
    ElMessage.error('回复失败')
  } finally {
    submitting.value = false
  }
}

const confirmDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条消息吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await request({
      url: `/seller/consultations/${id}`,
      method: 'delete'
    })

    ElMessage.success('删除成功')
    loadConsultations()
    loadUnreadCount()
    loadRepliedCount()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
      ElMessage.error('删除失败')
    }
  }
}

const toggleManageMode = () => {
  manageMode.value = !manageMode.value
  if (!manageMode.value) {
    consultations.value.forEach(item => {
      item.checked = false
    })
    selectedConsultations.value = []
  }
}

const handleCheckboxChange = (consultation) => {
  if (consultation.checked) {
    selectedConsultations.value.push(consultation.id)
  } else {
    selectedConsultations.value = selectedConsultations.value.filter(id => id !== consultation.id)
  }
}

const confirmBatchDelete = async () => {
  if (selectedConsultations.value.length === 0) {
    ElMessage.warning('请选择要删除的消息')
    return
  }

  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedConsultations.value.length} 条消息吗？`, '批量删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await request({
      url: `/seller/consultations/batch-delete`,
      method: 'delete',
      data: { ids: selectedConsultations.value }
    })

    ElMessage.success('批量删除成功')
    loadConsultations()
    loadUnreadCount()
    loadRepliedCount()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
      ElMessage.error('删除失败')
    }
  }
}

const formatDate = (date) => {
  if (!date) return '-'
  return date.replace('T', ' ').substring(0, 16)
}

onMounted(() => {
  loadConsultations()
  loadUnreadCount()
  loadRepliedCount()
})
</script>

<style scoped>
.consultation-management {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 20px 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 28px;
  background: linear-gradient(135deg, var(--color-bg-glass) 0%, var(--color-bg-secondary) 100%);
  border-radius: 20px;
  border: 1px solid var(--color-border);
  backdrop-filter: blur(20px);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-icon {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #666 100%);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.header-icon .el-icon {
  font-size: 28px;
  color: var(--color-bg-primary);
}

.header-text h2 {
  margin: 0;
  font-size: 26px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.header-text p {
  margin: 4px 0 0;
  font-size: 14px;
  color: var(--color-text-tertiary);
}

.header-stats {
  display: flex;
  gap: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: var(--color-bg-glass);
  padding: 12px 20px;
  border-radius: 12px;
  min-width: 80px;
  border: 1px solid var(--color-border);
  transition: all var(--transition-fast);
}

.stat-item:hover {
  background: var(--color-bg-glass-hover);
  transform: translateY(-2px);
}

.stat-item.unread {
  background: rgba(239, 68, 68, 0.1);
  border-color: rgba(239, 68, 68, 0.3);
}

.stat-num {
  font-size: 24px;
  font-weight: 800;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-top: 2px;
}

.main-card {
  padding: 24px;
}

.filter-card {
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--color-border);
}

.filter-row {
  display: flex;
  gap: 20px;
  align-items: flex-end;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-group label {
  font-size: 13px;
  color: var(--color-text-secondary);
  font-weight: 600;
}

.filter-select {
  width: 140px;
}

.filter-select :deep(.el-input__wrapper) {
  background: var(--color-bg-secondary);
  border-radius: 12px;
  border: 1px solid var(--color-border);
  box-shadow: none;
}

.filter-select :deep(.el-input__wrapper:hover),
.filter-select :deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-text-primary);
}

.quick-reply-btns {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.quick-reply-tag, .quick-tpl-tag {
  cursor: pointer;
  padding: 6px 14px;
  font-size: 12px;
  transition: all var(--transition-fast);
  border-radius: 10px;
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
}

.quick-reply-tag:hover, .quick-tpl-tag:hover {
  background: var(--color-bg-glass-hover);
  border-color: var(--color-text-tertiary);
  transform: translateY(-1px);
  color: var(--color-text-primary);
}

.filter-actions {
  display: flex;
  gap: 12px;
  align-items: flex-end;
  margin-left: auto;
}

.reset-btn {
  color: var(--color-text-secondary);
  display: flex;
  align-items: center;
  gap: 6px;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: var(--color-text-tertiary);
  gap: 16px;
}

.loading-icon {
  font-size: 48px;
  animation: spin 1s linear infinite;
  color: var(--color-text-secondary);
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.consultation-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.consultation-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: var(--color-bg-secondary);
  border-radius: 14px;
  transition: all var(--transition-fast);
  border: 1px solid var(--color-border);
}

.consultation-body {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
}

.consultation-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.consultation-checkbox {
  flex-shrink: 0;
  margin-right: 8px;
}

.consultation-card:hover {
  background: var(--color-bg-glass);
  transform: translateX(4px);
  border-color: var(--color-text-tertiary);
}

.consultation-card.unread {
  background: rgba(239, 68, 68, 0.05);
  border-left: 3px solid #ef4444;
}

.consultation-card.unread:hover {
  background: var(--color-bg-glass);
}

.consultation-avatar {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: var(--color-bg-primary);
  color: var(--color-text-primary);
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1px solid var(--color-border);
}

.consultation-content {
  flex: 1;
  min-width: 0;
}

.consultation-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.user-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.status-tag {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 8px;
  font-weight: 500;
}

.status-tag.unread {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

.status-tag.read {
  background: var(--color-bg-primary);
  color: var(--color-text-tertiary);
}

.consultation-preview {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0 0 6px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.consultation-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.consultation-arrow {
  color: var(--color-text-tertiary);
  font-size: 18px;
  transition: all var(--transition-fast);
}

.consultation-card:hover .consultation-arrow {
  color: var(--color-text-primary);
  transform: translateX(4px);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  color: var(--color-text-tertiary);
  gap: 20px;
}

.empty-icon {
  width: 100px;
  height: 100px;
  background: var(--color-bg-secondary);
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid var(--color-border);
}

.empty-icon .el-icon {
  font-size: 48px;
  color: var(--color-text-tertiary);
}

.empty-state p {
  margin: 0;
  font-size: 16px;
  color: var(--color-text-secondary);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 24px;
  margin-top: 24px;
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

.consultation-dialog :deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
  background: var(--color-bg-primary);
  max-width: 700px;
}

.consultation-dialog :deep(.el-dialog__header) {
  background: var(--color-bg-secondary);
  padding: 20px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.consultation-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 700;
  font-size: 18px;
}

.consultation-dialog :deep(.el-dialog__headerbtn) {
  top: 20px;
  right: 24px;
}

.consultation-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
}

.consultation-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--color-text-primary);
}

.consultation-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.chat-container {
  display: flex;
  flex-direction: column;
  max-height: 650px;
}

.chat-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-bg-secondary);
}

.chat-avatar {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: var(--color-text-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: var(--color-bg-primary);
  font-weight: 600;
  border: 2px solid var(--color-border);
}

.chat-user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.chat-username {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.chat-time {
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-height: 420px;
  background: var(--color-bg-primary);
}

.message-item {
  display: flex;
  gap: 12px;
  max-width: 75%;
}

.message-item.user-message {
  align-self: flex-start;
}

.message-item.seller-message {
  align-self: flex-end;
  margin-left: auto;
}

.message-avatar {
  flex-shrink: 0;
}

.message-avatar .el-avatar {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: var(--color-bg-secondary);
  color: var(--color-text-primary);
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  border: 1px solid var(--color-border);
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.message-item.seller-message .message-content {
  align-items: flex-end;
}

.message-bubble {
  padding: 14px 18px;
  border-radius: 18px;
  font-size: 15px;
  line-height: 1.6;
  word-break: break-word;
  color: var(--color-text-primary);
}

.message-item.user-message .message-bubble {
  background: var(--color-bg-secondary);
  border-bottom-left-radius: 6px;
  border: 1px solid var(--color-border);
}

.message-item.user-message .message-bubble.seller {
  background: var(--color-bg-secondary);
  border-bottom-left-radius: 6px;
}

.message-item.seller-message .message-bubble {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  border-bottom-right-radius: 6px;
}

.message-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
  padding: 0 6px;
}

.message-item.seller-message .message-time {
  text-align: right;
}

.msg-order-card {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding: 14px;
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  border-radius: 14px;
  cursor: pointer;
  transition: all var(--transition-fast);
  max-width: 280px;
}

.msg-order-card:hover {
  border-color: var(--color-text-tertiary);
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.message-item.seller-message .msg-order-card {
  background: var(--color-bg-secondary);
  border-color: var(--color-border);
}

.message-item.seller-message .msg-order-card:hover {
  border-color: var(--color-text-tertiary);
}

.order-card-images {
  display: flex;
  gap: 8px;
}

.order-card-img {
  width: 64px;
  height: 64px;
  object-fit: cover;
  border-radius: 10px;
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
}

.order-card-more {
  width: 64px;
  height: 64px;
  border-radius: 10px;
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: var(--color-text-tertiary);
  font-weight: 600;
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

.message-item.seller-message .order-card-title {
  color: var(--color-text-tertiary);
}

.order-card-desc {
  font-size: 14px;
  color: var(--color-text-primary);
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.message-item.seller-message .order-card-desc {
  color: var(--color-text-primary);
}

.order-card-price {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.message-item.seller-message .order-card-price {
  color: var(--color-text-primary);
}

.order-card-status {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 10px;
  align-self: flex-start;
  font-weight: 500;
}

.order-card-status.status-pending {
  color: var(--color-text-tertiary);
  background: var(--color-bg-primary);
}

.order-card-status.status-confirmed {
  color: #f59e0b;
  background: rgba(245, 158, 11, 0.1);
}

.order-card-status.status-delivered {
  color: #3b82f6;
  background: rgba(59, 130, 246, 0.1);
}

.order-card-status.status-completed {
  color: #22c55e;
  background: rgba(34, 197, 94, 0.1);
}

.order-card-status.status-cancelled {
  color: var(--color-text-tertiary);
  background: var(--color-bg-primary);
}

.quick-reply-section {
  padding: 14px 24px;
  background: var(--color-bg-secondary);
  border-top: 1px solid var(--color-border);
}

.quick-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-bottom: 10px;
  font-weight: 500;
}

.quick-btns {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.chat-input {
  display: flex;
  gap: 14px;
  align-items: flex-end;
  padding: 20px 24px;
  border-top: 1px solid var(--color-border);
  background: var(--color-bg-primary);
}

.chat-input :deep(.el-textarea__inner) {
  border-radius: 14px;
  padding: 14px 16px;
  font-size: 15px;
  line-height: 1.5;
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  color: var(--color-text-primary);
}

.chat-input :deep(.el-textarea__inner:focus) {
  border-color: var(--color-text-primary);
}

.send-btn {
  background: var(--color-text-primary);
  border: none;
  padding: 14px 26px;
  border-radius: 14px;
  font-size: 15px;
  font-weight: 600;
  color: var(--color-bg-primary);
  transition: all var(--transition-fast);
}

.send-btn:hover {
  background: var(--color-accent-hover);
  transform: translateY(-2px);
  box-shadow: var(--shadow-sm);
}

.input-hint {
  font-size: 12px;
  color: var(--color-text-tertiary);
  text-align: right;
  padding: 0 24px 14px;
  background: var(--color-bg-primary);
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .header-stats {
    width: 100%;
    justify-content: center;
  }

  .filter-row {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-group {
    width: 100%;
  }

  .filter-select {
    width: 100%;
  }

  .filter-actions {
    width: 100%;
    margin-left: 0;
  }

  .consultation-card {
    flex-wrap: wrap;
  }
}
</style>
