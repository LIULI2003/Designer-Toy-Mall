<template>
  <el-dialog
    v-model="dialogVisible"
    :title="`与 ${sellerName} 客服聊天`"
    width="500px"
    :close-on-click-modal="false"
    class="chat-dialog"
    destroy-on-close
  >
    <div class="chat-container">
      <div class="chat-header">
        <el-avatar :size="40" :src="sellerAvatar" class="chat-avatar">
          <el-icon v-if="!sellerAvatar"><Shop /></el-icon>
        </el-avatar>
        <div class="chat-seller-info">
          <span class="seller-name">{{ sellerName }}</span>
          <span class="online-status">在线</span>
        </div>
      </div>

      <div class="chat-messages" ref="messagesContainer">
        <div v-if="messages.length === 0" class="chat-empty">
          <el-icon :size="40"><ChatLineRound /></el-icon>
          <p>暂无消息记录，开始对话吧！</p>
        </div>

        <div
          v-for="(msg, index) in messages"
          :key="index"
          :class="['message-item', msg.isMine ? 'mine' : 'theirs']"
        >
          <div class="message-avatar" v-if="!msg.isMine">
            <el-avatar :size="32" :src="sellerAvatar">
              <el-icon v-if="!sellerAvatar"><Shop /></el-icon>
            </el-avatar>
          </div>
          <div class="message-avatar" v-if="msg.isMine">
            <el-avatar :size="32" :src="userStore.userInfo.avatar" fit="cover">
              {{ (userStore.userInfo.nickname || userStore.userInfo.username || 'U').charAt(0).toUpperCase() }}
            </el-avatar>
          </div>
          <div class="message-content">
            <div class="message-bubble">{{ msg.content }}</div>
            <div class="message-time">{{ formatTime(msg.createdAt) }}</div>
          </div>
        </div>
      </div>

      <div class="chat-input">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="2"
          placeholder="请输入您想咨询的问题..."
          resize="none"
          @keydown.enter.ctrl="handleSend"
        />
        <el-button type="primary" @click="handleSend" :loading="sending" class="send-btn">
          <el-icon><Promotion /></el-icon>
          发送
        </el-button>
      </div>
      <div class="input-hint">按 Ctrl + Enter 发送</div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, watch, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Shop, ChatLineRound, Promotion } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  productId: {
    type: [Number, String],
    required: true
  },
  sellerId: {
    type: [Number, String],
    required: true
  },
  sellerName: {
    type: String,
    default: '商家'
  },
  sellerAvatar: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const userStore = useUserStore()
const router = useRouter()

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const messages = ref([])
const inputMessage = ref('')
const sending = ref(false)
const messagesContainer = ref(null)

const loadHistory = async () => {
  if (!props.sellerId) return
  if (!userStore.isLoggedIn()) {
    router.push('/login')
    dialogVisible.value = false
    return
  }
  try {
    console.log('加载历史消息, sellerId:', props.sellerId)
    const res = await request({
      url: `/messages/history/${props.sellerId}`,
      method: 'get'
    })
    console.log('历史消息响应:', res)
    if (res.data && res.data.messages) {
      messages.value = res.data.messages.map(msg => ({
        ...msg,
        isMine: msg.senderType === 'USER'
      }))
      console.log('加载的消息:', messages.value)
    }
    nextTick(() => scrollToBottom())
  } catch (e) {
    console.error('加载消息历史失败:', e)
  }
}

const handleSend = async () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }

  if (!userStore.isLoggedIn()) {
    router.push('/login')
    dialogVisible.value = false
    return
  }

  sending.value = true
  try {
    const data = { content: inputMessage.value }
    if (!props.productId || props.productId === 0) {
      data.sellerId = props.sellerId
    }
    await request({
      url: `/messages/to-seller/${props.productId || 0}`,
      method: 'post',
      data: data
    })

    messages.value.push({
      content: inputMessage.value,
      senderType: 'USER',
      isMine: true,
      createdAt: new Date().toISOString()
    })

    inputMessage.value = ''
    nextTick(() => scrollToBottom())
  } catch (e) {
    console.error('发送消息失败:', e)
    ElMessage.error('发送失败，请重试')
  } finally {
    sending.value = false
  }
}

const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const isToday = date.toDateString() === now.toDateString()

  if (isToday) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

watch(() => props.modelValue, (val) => {
  if (val) {
    loadHistory()
  }
})
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 450px;
}

.chat-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 16px;
  border-bottom: 1px solid #eee;
  margin-bottom: 16px;
}

.chat-avatar {
  background: #333;
  border: 2px solid #333;
}

.chat-seller-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.seller-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.online-status {
  font-size: 12px;
  color: #4caf50;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chat-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  gap: 12px;
}

.chat-empty .el-icon {
  opacity: 0.5;
}

.chat-empty p {
  margin: 0;
  font-size: 14px;
}

.message-item {
  display: flex;
  gap: 10px;
  max-width: 80%;
}

.message-item.mine {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-item.theirs {
  align-self: flex-start;
}

.message-avatar {
  flex-shrink: 0;
}

.message-avatar .el-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: #f0f0f0;
  color: #333;
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px solid #e0e0e0;
}

.message-item.mine .message-avatar .el-avatar {
  background: #333;
  color: #fff;
  border: 2px solid #333;
}

.message-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.message-item.mine .message-content {
  align-items: flex-end;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}

.message-item.mine .message-bubble {
  background: #333;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.message-item.theirs .message-bubble {
  background: #fff;
  color: #333;
  border-bottom-left-radius: 4px;
  border: 1px solid #e0e0e0;
}

.message-time {
  font-size: 11px;
  color: #bbb;
}

.chat-input {
  display: flex;
  gap: 12px;
  align-items: flex-end;
  padding-top: 16px;
  border-top: 1px solid #eee;
  margin-top: 16px;
}

.chat-input :deep(.el-textarea__inner) {
  border-radius: 12px;
}

.send-btn {
  background: #333;
  border: none;
  padding: 10px 20px;
}

.send-btn:hover {
  background: #555;
}

.input-hint {
  font-size: 11px;
  color: #ccc;
  text-align: right;
  margin-top: 6px;
}

.chat-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.chat-dialog :deep(.el-dialog__header) {
  background: #333;
  color: #fff;
  padding: 16px 20px;
  margin: 0;
}

.chat-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.chat-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #fff;
}
</style>
