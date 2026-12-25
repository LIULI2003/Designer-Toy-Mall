<template>
  <div v-show="visible" class="ai-pet-root" :class="{ dragging: isDragging }">
    <!-- 展开态：对话气泡面板 -->
    <transition name="pet-pop">
      <div v-if="expanded" class="pet-chat glass" :style="chatStyle">
        <!-- 顶部 -->
        <div class="pet-chat-header">
          <div class="pet-chat-title">
            <span class="pet-avatar-mini">
              <img :src="petAvatar" alt="水豚噜噜" draggable="false" />
            </span>
            <div class="pet-chat-title-text">
              <span class="pet-chat-name">水豚噜噜</span>
              <span class="pet-chat-sub">
                {{ kbStatus && kbStatus.deepseekConfigured ? 'DeepSeek · 知识库 ' + kbStatus.size + ' 条' : '本地知识库 · ' + (kbStatus ? kbStatus.size : 0) + ' 条' }}
              </span>
            </div>
          </div>
          <div class="pet-chat-actions">
            <button class="pet-icon-btn" title="回到右下角" @click="resetPosition">
              <el-icon><Back /></el-icon>
            </button>
            <button class="pet-icon-btn" title="收起" @click="close">
              <el-icon><Close /></el-icon>
            </button>
          </div>
        </div>

        <!-- 消息区 -->
        <div class="pet-messages" ref="msgRef">
          <div v-if="messages.length === 0" class="pet-welcome">
            <div class="pet-welcome-avatar">
              <img :src="petAvatar" alt="水豚噜噜" draggable="false" />
            </div>
            <p class="pet-welcome-title">我是水豚噜噜，帮你挑潮玩～</p>
            <p class="pet-welcome-desc">基于商城商品知识库回答预算、风格、品牌、送礼等问题</p>
            <div class="pet-quick-asks">
              <button v-for="qa in quickAsks" :key="qa" class="pet-quick-chip" @click="ask(qa)">{{ qa }}</button>
            </div>
          </div>

          <template v-for="(msg, idx) in messages" :key="idx">
            <div v-if="msg.role === 'user'" class="pet-row user">
              <div class="pet-bubble user">{{ msg.content }}</div>
            </div>
            <div v-else class="pet-row assistant">
              <div class="pet-bubble assistant" v-html="formatAnswer(msg.content)"></div>
              <div class="pet-meta" v-if="msg.mode">
                <span class="pet-meta-tag" :class="msg.mode === 'deepseek' ? 'tag-llm' : 'tag-local'">
                  {{ msg.mode === 'deepseek' ? (msg.model || 'DeepSeek') + ' 生成' : '本地知识库' }}
                </span>
                <span class="pet-meta-tag" v-if="msg.sources && msg.sources.length">引用 {{ msg.sources.length }} 条知识</span>
              </div>
              <div class="pet-products" v-if="msg.products && msg.products.length">
                <div v-for="p in msg.products.slice(0, 4)" :key="p.id" class="pet-product" @click="goDetail(p.id)">
                  <div class="pet-product-thumb">
                    <img :src="resolveImage(p.image)" :alt="p.name" @error="onImgError" />
                  </div>
                  <div class="pet-product-info">
                    <div class="pet-product-name">{{ p.name }}</div>
                    <div class="pet-product-meta">
                      <span class="pet-product-price">¥{{ p.price }}</span>
                      <span class="pet-product-match" v-if="p.match">匹配 {{ p.match }}%</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </template>

          <div v-if="loading" class="pet-row assistant">
            <div class="pet-bubble assistant thinking">
              <span class="pet-dots"><span></span><span></span><span></span></span>
              {{ kbStatus && kbStatus.deepseekConfigured ? 'DeepSeek 正在思考…' : '正在检索商品知识库…' }}
            </div>
          </div>
        </div>

        <!-- 输入区：iOS 风格圆角输入条 -->
        <div class="pet-input-row">
          <input
            ref="inputRef"
            v-model="question"
            class="pet-input"
            type="text"
            placeholder="问问商品、预算、风格…"
            maxlength="200"
            @keyup.enter="ask()"
          />
          <button class="pet-send-btn" :disabled="loading || !question.trim()" title="发送" @click="ask()">
            <el-icon><Position /></el-icon>
          </button>
        </div>
      </div>
    </transition>

    <!-- 收起态：悬浮桌宠 -->
    <div
      v-if="!expanded"
      class="pet-pet"
      :style="petStyle"
      @mouseenter="hovered = true"
      @mouseleave="hovered = false"
      @mousedown="startDrag"
      @click="onPetClick"
      title="点噜噜聊天 · 拖我移动"
    >
      <transition name="pet-bubble">
        <div v-if="showTip" class="pet-tip">{{ tipText }}</div>
      </transition>
      <PetLulu3D
        class="pet-body"
        :size="PET_SIZE"
        :active="visible && !expanded"
        :hovering="hovered"
        :dragging="isDragging"
      />
      <span class="pet-name-tag">噜噜</span>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Close, Position, Back } from '@element-plus/icons-vue'
import { aiChat, aiChatStatus } from '@/api/ai'
import PetLulu3D from './PetLulu3D.vue'
import { renderPetSnapshot } from '@/utils/petSnapshot'

const props = defineProps({
  defaultExpanded: { type: Boolean, default: false }
})

const router = useRouter()
const route = useRoute()

const expanded = ref(props.defaultExpanded)
const greeting = ref(false)
const greetingDismissed = ref(false)
const question = ref('')
const loading = ref(false)
const messages = ref([])
const kbStatus = ref(null)
const hovered = ref(false)
const inputRef = ref(null)
const msgRef = ref(null)
const petAvatar = ref('')

/** 用 3D 桌宠模型渲染一张头像快照，保证聊天面板里的噜噜和桌宠是同一个造型/配色 */
function loadPetAvatar() {
  if (petAvatar.value) return
  renderPetSnapshot(256).then((url) => { if (url) petAvatar.value = url }).catch(() => {})
}

/** 管理后台 / 登录注册等纯功能区不显示桌宠 */
const HIDDEN_PREFIXES = ['/admin', '/seller', '/login', '/register', '/order', '/messages', '/address', '/after-sales']
const visible = computed(() => {
  const path = route.path || '/'
  return !HIDDEN_PREFIXES.some(p => path === p || path.startsWith(p + '/'))
})

/** 桌宠上方的气泡提示：首次进入显示问候语，鼠标悬停显示提示 */
const showTip = computed(() => !expanded.value && (hovered.value || (greeting.value && !greetingDismissed.value)))
const tipText = computed(() => {
  if (hovered.value) return '点我聊聊～'
  return '嗨！我是水豚噜噜，问我找潮玩～'
})

/** 首次进入时显示一次问候气泡，8 秒后自动收起 */
function scheduleGreeting() {
  try {
    if (localStorage.getItem('ai_pet_greeted') === '1') return
    setTimeout(() => {
      greeting.value = true
      setTimeout(() => {
        greeting.value = false
        localStorage.setItem('ai_pet_greeted', '1')
      }, 8000)
    }, 900)
  } catch (e) { /* ignore */ }
}

// ================= 桌宠位置与拖拽 =================
const PET_SIZE = 112
const CHAT_W = 380
const CHAT_H = 520

const pos = reactive({ x: 0, y: 0 })
const isDragging = ref(false)
let dragStart = null
let moved = false

const clamp = (v, min, max) => Math.max(min, Math.min(max, v))

/** 收起态：固定在右下角（可拖动） */
const petStyle = computed(() => ({
  left: pos.x + 'px',
  top: pos.y + 'px'
}))

/** 展开态：对话面板出现在桌宠左上方，贴着屏幕边缘 */
const chatStyle = computed(() => {
  const vw = window.innerWidth
  const vh = window.innerHeight
  const left = clamp(pos.x + PET_SIZE - CHAT_W, 12, vw - CHAT_W - 12)
  const top = clamp(pos.y - CHAT_H + 12, 12, vh - CHAT_H - 12)
  return { left: left + 'px', top: top + 'px' }
})

function placeDefault() {
  pos.x = window.innerWidth - PET_SIZE - 24
  pos.y = window.innerHeight - PET_SIZE - 78
}

function resetPosition() {
  placeDefault()
}

function startDrag(e) {
  if (e.button !== undefined && e.button !== 0) return
  dragStart = {
    x: e.clientX,
    y: e.clientY,
    posX: pos.x,
    posY: pos.y
  }
  moved = false
  window.addEventListener('mousemove', onDragMove)
  window.addEventListener('mouseup', onDragEnd)
}

function onDragMove(e) {
  if (!dragStart) return
  const dx = e.clientX - dragStart.x
  const dy = e.clientY - dragStart.y
  if (Math.abs(dx) > 3 || Math.abs(dy) > 3) {
    moved = true
    isDragging.value = true
  }
  pos.x = clamp(dragStart.posX + dx, 8, window.innerWidth - PET_SIZE - 8)
  pos.y = clamp(dragStart.posY + dy, 8, window.innerHeight - PET_SIZE - 8)
}

function onDragEnd() {
  window.removeEventListener('mousemove', onDragMove)
  window.removeEventListener('mouseup', onDragEnd)
  dragStart = null
  isDragging.value = false
}

// 拖拽结束不触发点击
function onPetClick() {
  if (moved) {
    moved = false
    return
  }
  open()
}

// 窗口尺寸变化时保持在可视区域内
function onResize() {
  pos.x = clamp(pos.x, 8, window.innerWidth - PET_SIZE - 8)
  pos.y = clamp(pos.y, 8, window.innerHeight - PET_SIZE - 8)
}

// ================= 对话逻辑 =================
const quickAsks = [
  '100元以内的国风手办有哪些？',
  '适合送女朋友的礼物，预算200',
  '最便宜的盲盒推荐',
  '300元左右的SKULLPANDA',
  '热销的高达模型推荐'
]

onMounted(async () => {
  loadPetAvatar()
  placeDefault()
  window.addEventListener('resize', onResize)
  scheduleGreeting()
  try {
    const res = await aiChatStatus()
    kbStatus.value = res.data || null
  } catch (e) {
    /* 状态获取失败不影响问答 */
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  window.removeEventListener('mousemove', onDragMove)
  window.removeEventListener('mouseup', onDragEnd)
})

function open() {
  expanded.value = true
  greetingDismissed.value = true
  nextTick(() => inputRef.value && inputRef.value.focus())
  scrollToBottom()
}

function close() {
  expanded.value = false
}

function scrollToBottom() {
  nextTick(() => {
    const el = msgRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

async function ask(preset) {
  const q = (preset != null ? preset : question.value).trim()
  if (!q || loading.value) return
  question.value = ''
  // 历史在推入当前问题前取，避免把当前问题重复放进上下文
  const history = messages.value
    .filter(m => m.content)
    .slice(-8)
    .map(m => ({ role: m.role === 'user' ? 'user' : 'assistant', content: m.content }))
  // 最近一轮助手展示过的商品，用于「对比他们」这类追问的指代消解
  const lastAssistant = [...messages.value].reverse().find(m => m.role !== 'user' && m.products && m.products.length)
  const contextProductIds = lastAssistant
    ? lastAssistant.products.map(p => p.id).filter(id => id != null)
    : []
  messages.value.push({ role: 'user', content: q })
  loading.value = true
  scrollToBottom()
  try {
    const res = await aiChat({ question: q, history, contextProductIds })
    const data = res.data || {}
    messages.value.push({
      role: 'assistant',
      content: data.answer || '抱歉，我暂时无法回答这个问题。',
      mode: data.mode,
      model: data.model,
      sources: data.sources || [],
      products: data.products || [],
      costMs: data.costMs
    })
  } catch (e) {
    ElMessage.error(e?.message || 'AI 问答失败，请稍后重试')
    messages.value.push({
      role: 'assistant',
      content: '抱歉，AI 服务暂时不可用，请稍后再试。',
      mode: 'local'
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

function goDetail(id) {
  router.push(`/product/${id}`)
}

function resolveImage(img) {
  if (!img) return ''
  if (img.startsWith('http://') || img.startsWith('https://') || img.startsWith('data:')) return img
  if (img.startsWith('/')) return img
  return '/' + img
}

function onImgError(e) {
  e.target.style.display = 'none'
}

/** 把 LLM 回答里的简单 Markdown（**加粗**、换行、列表）渲染成 HTML，并转义原始 HTML */
function formatAnswer(text) {
  if (!text) return ''
  let safe = String(text)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
  safe = safe.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
  safe = safe.replace(/`([^`]+)`/g, '<code>$1</code>')
  safe = safe.replace(/\r?\n/g, '<br/>')
  return safe
}
</script>

<style scoped>
/* ================= 桌宠容器 ================= */
.ai-pet-root {
  position: fixed;
  inset: 0;
  z-index: 2000;
  pointer-events: none;
  font-family: inherit;
}

.ai-pet-root > * {
  pointer-events: auto;
}

/* ================= 收起态：3D 桌宠 ================= */
.pet-pet {
  position: fixed;
  width: 112px;
  height: 112px;
  cursor: grab;
  user-select: none;
  transition: transform 0.2s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.pet-pet:hover {
  transform: scale(1.04);
}

.ai-pet-root.dragging .pet-pet {
  cursor: grabbing;
  transform: scale(1.06);
}

.pet-body {
  width: 112px;
  height: 112px;
  transition: transform 0.15s ease;
}

.pet-name-tag {
  position: absolute;
  bottom: -12px;
  left: 50%;
  transform: translateX(-50%);
  padding: 1px 9px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(245, 158, 11, 0.45);
  font-size: 10px;
  font-weight: 700;
  color: #b45309;
  white-space: nowrap;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  pointer-events: none;
}

.pet-tip {
  position: absolute;
  bottom: calc(100% + 10px);
  left: 50%;
  transform: translateX(-50%);
  padding: 5px 12px;
  border-radius: 14px 14px 14px 4px;
  background: #fff;
  border: 1px solid rgba(245, 158, 11, 0.35);
  box-shadow: 0 6px 18px rgba(245, 158, 11, 0.22);
  font-size: 12px;
  color: #b45309;
  white-space: nowrap;
  animation: petTipIn 0.22s ease;
}

.pet-tip::after {
  content: '';
  position: absolute;
  bottom: -5px;
  left: 50%;
  transform: translateX(-50%) rotate(45deg);
  width: 9px;
  height: 9px;
  background: #fff;
  border-right: 1px solid rgba(245, 158, 11, 0.35);
  border-bottom: 1px solid rgba(245, 158, 11, 0.35);
}

/* ================= 展开态：iOS 风格对话面板 ================= */
.pet-chat {
  position: fixed;
  width: 380px;
  height: 520px;
  display: flex;
  flex-direction: column;
  padding: 0;
  border-radius: 26px;
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(30px) saturate(180%);
  -webkit-backdrop-filter: blur(30px) saturate(180%);
  border: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow:
    0 24px 70px rgba(0, 0, 0, 0.22),
    0 6px 18px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

/* 顶部标题栏：与面板同材质、无分割线 */
.pet-chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 14px 14px 12px 14px;
  background: transparent;
  border-bottom: none;
}

.pet-chat-title {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.pet-avatar-mini {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.pet-avatar-mini img,
.pet-welcome-avatar img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  display: block;
}

.pet-chat-title-text {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.pet-chat-name {
  font-size: 15px;
  font-weight: 700;
  letter-spacing: -0.01em;
  color: #1c1c1e;
  line-height: 1.25;
}

.pet-chat-sub {
  font-size: 11px;
  color: rgba(60, 60, 67, 0.6);
  line-height: 1.3;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pet-chat-actions {
  display: flex;
  gap: 6px;
  flex-shrink: 0;
}

.pet-icon-btn {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: none;
  background: rgba(118, 118, 128, 0.12);
  color: #3a3a3c;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  transition: background 0.18s ease, transform 0.18s ease;
}

.pet-icon-btn:hover {
  background: rgba(118, 118, 128, 0.22);
}

.pet-icon-btn:active {
  transform: scale(0.94);
}

/* 消息区 */
.pet-messages {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
  overflow-y: auto;
  padding: 16px 14px 10px;
  scrollbar-width: thin;
  overscroll-behavior: contain;
}

.pet-messages::-webkit-scrollbar {
  width: 4px;
}

.pet-messages::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.12);
  border-radius: 4px;
}

/* 欢迎区 */
.pet-welcome {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 12px 4px 4px;
}

.pet-welcome-avatar {
  width: 68px;
  height: 68px;
  border-radius: 50%;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  overflow: hidden;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.pet-welcome-title {
  font-size: 15px;
  font-weight: 700;
  letter-spacing: -0.01em;
  color: #1c1c1e;
  margin: 0 0 5px;
}

.pet-welcome-desc {
  font-size: 12px;
  color: rgba(60, 60, 67, 0.65);
  margin: 0 0 14px;
  line-height: 1.55;
}

.pet-quick-asks {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.pet-quick-chip {
  padding: 7px 13px;
  border: none;
  border-radius: 999px;
  background: rgba(118, 118, 128, 0.12);
  color: #1c1c1e;
  font-size: 12px;
  font-weight: 500;
  letter-spacing: -0.01em;
  cursor: pointer;
  transition: background 0.16s ease, transform 0.16s ease;
}

.pet-quick-chip:hover {
  background: rgba(118, 118, 128, 0.2);
}

.pet-quick-chip:active {
  transform: scale(0.97);
}

/* 消息行 */
.pet-row {
  display: flex;
  gap: 7px;
  align-items: flex-start;
}

.pet-row.user {
  justify-content: flex-end;
}

.pet-row.assistant {
  flex-direction: column;
  gap: 5px;
}

.pet-bubble {
  max-width: 92%;
  padding: 9px 13px;
  border-radius: 18px;
  font-size: 13px;
  line-height: 1.6;
  letter-spacing: -0.01em;
  word-break: break-word;
}

/* 用户消息：iOS 蓝色气泡 */
.pet-bubble.user {
  background: linear-gradient(180deg, #34c3ff 0%, #0a84ff 100%);
  color: #fff;
  border-bottom-right-radius: 6px;
  margin-left: auto;
  box-shadow: 0 2px 8px rgba(10, 132, 255, 0.28);
}

/* 助手消息：可用气泡里的浅灰卡片 */
.pet-bubble.assistant {
  background: #f2f2f7;
  color: #1c1c1e;
  border: none;
  border-bottom-left-radius: 6px;
}

.pet-bubble.assistant :deep(strong) {
  color: #1c1c1e;
}

.pet-bubble.assistant :deep(code) {
  background: rgba(118, 118, 128, 0.16);
  color: #1c1c1e;
  padding: 0 4px;
  border-radius: 4px;
  font-size: 12px;
}

.pet-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  padding-left: 2px;
}

.pet-meta-tag {
  font-size: 10px;
  padding: 1px 7px;
  border-radius: 999px;
  background: rgba(118, 118, 128, 0.12);
  color: rgba(60, 60, 67, 0.75);
}

.pet-meta-tag.tag-llm {
  background: rgba(52, 199, 89, 0.14);
  color: #1a7f37;
}

.pet-meta-tag.tag-local {
  background: rgba(255, 149, 0, 0.16);
  color: #b25e00;
}

/* 推荐商品：iOS 分组卡片 */
.pet-products {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 7px;
  width: 100%;
}

.pet-product {
  display: flex;
  align-items: center;
  gap: 7px;
  padding: 6px;
  border-radius: 14px;
  background: #fff;
  border: 0.5px solid rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: background 0.16s ease, transform 0.16s ease;
  min-width: 0;
}

.pet-product:hover {
  background: rgba(118, 118, 128, 0.06);
}

.pet-product:active {
  transform: scale(0.98);
}

.pet-product-thumb {
  width: 40px;
  height: 40px;
  border-radius: 9px;
  overflow: hidden;
  background: #f2f2f7;
  flex-shrink: 0;
}

.pet-product-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pet-product-info {
  min-width: 0;
  flex: 1;
}

.pet-product-name {
  font-size: 11.5px;
  font-weight: 600;
  color: #1c1c1e;
  line-height: 1.35;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pet-product-meta {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 2px;
}

.pet-product-price {
  font-size: 11.5px;
  font-weight: 700;
  color: #ff3b30;
}

.pet-product-match {
  font-size: 10px;
  color: #1a7f37;
  background: rgba(52, 199, 89, 0.14);
  padding: 0 5px;
  border-radius: 999px;
}

/* 思考中 */
.pet-bubble.thinking {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: rgba(60, 60, 67, 0.7);
  background: #f2f2f7;
}

.pet-dots {
  display: inline-flex;
  gap: 3px;
}

.pet-dots span {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: rgba(60, 60, 67, 0.55);
  animation: petDot 1.2s infinite ease-in-out;
}

.pet-dots span:nth-child(2) { animation-delay: 0.15s; }
.pet-dots span:nth-child(3) { animation-delay: 0.3s; }

/* 输入区：iOS 圆角输入条 */
.pet-input-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 14px 14px;
  padding: 5px 5px 5px 15px;
  border-radius: 999px;
  background: rgba(118, 118, 128, 0.1);
  border: 1px solid rgba(0, 0, 0, 0.04);
  transition: background 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.pet-input-row:focus-within {
  background: #fff;
  border-color: rgba(0, 0, 0, 0.08);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.pet-input {
  flex: 1;
  min-width: 0;
  height: 34px;
  border: none;
  outline: none;
  background: transparent;
  font-size: 14px;
  letter-spacing: -0.01em;
  color: #1c1c1e;
}

.pet-input::placeholder {
  color: rgba(60, 60, 67, 0.5);
  font-size: 13px;
}

.pet-send-btn {
  width: 34px;
  height: 34px;
  border: none;
  border-radius: 50%;
  background: #1c1c1e;
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  transition: background 0.18s ease, transform 0.18s ease, opacity 0.18s ease;
  flex-shrink: 0;
}

.pet-send-btn:hover:not(:disabled) {
  background: #3a3a3c;
}

.pet-send-btn:active:not(:disabled) {
  transform: scale(0.94);
}

.pet-send-btn:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

/* ================= 动画 ================= */
@keyframes petTipIn {
  from { opacity: 0; transform: translateX(-50%) translateY(4px) scale(0.9); }
  to { opacity: 1; transform: translateX(-50%) translateY(0) scale(1); }
}

@keyframes petDot {
  0%, 80%, 100% { opacity: 0.25; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1.15); }
}

/* 展开/收起过渡 */
.pet-pop-enter-active,
.pet-pop-leave-active {
  transition: all 0.24s cubic-bezier(0.22, 0.61, 0.36, 1);
}
.pet-pop-enter-from,
.pet-pop-leave-to {
  opacity: 0;
  transform: translateY(10px) scale(0.94);
  transform-origin: bottom right;
}

.pet-bubble-enter-active,
.pet-bubble-leave-active {
  transition: all 0.18s ease;
}
.pet-bubble-enter-from,
.pet-bubble-leave-to {
  opacity: 0;
  transform: translateX(-50%) translateY(4px) scale(0.9);
}

/* 响应式：小屏对话面板占满宽度 */
@media (max-width: 576px) {
  .pet-chat {
    width: calc(100vw - 24px);
    height: min(520px, calc(100vh - 24px));
  }
  .pet-products {
    grid-template-columns: 1fr;
  }
}
</style>
