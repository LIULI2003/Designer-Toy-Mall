<template>
  <div ref="panelRef" class="ai-search-panel">
    <div class="ai-box" :class="{ 'is-open': open, 'is-active': showTools }">
      <!-- 常驻单行输入框（工具按钮绝对定位覆盖在右侧，不改变头部布局宽度） -->
      <div class="ai-input-row">
        <el-icon class="ai-input-icon"><Search /></el-icon>
        <input
          ref="inputRef"
          v-model="query"
          class="ai-input"
          type="text"
          :placeholder="placeholder"
          @keyup.enter="doSearch"
          @focus="focused = true"
          @blur="onBlur"
        />
        <transition name="ai-tools">
          <div v-if="showTools" class="ai-tools">
            <button class="ai-img-btn" title="AI 拍照识图（以图搜图）" @click="pickFile">
              <el-icon><Camera /></el-icon>
              <span>识图</span>
            </button>
            <button class="ai-go-btn" :disabled="loading" @click="doSearch">
              {{ loading ? '搜索中…' : '搜索' }}
            </button>
          </div>
        </transition>
        <input
          ref="fileRef"
          type="file"
          accept="image/*"
          class="ai-file-input"
          @change="onFileChange"
        />
      </div>


      <!-- 展开态：iOS 风格浮层（示例 / 加载 / 结果 / 联想 统一在一块面板里） -->
      <transition name="ai-sheet">
        <div v-if="open" class="ai-sheet">
          <!-- 示例问法 -->
          <div class="ai-examples" v-if="showExamples && !searched && !loading">
            <div class="ai-sheet-title">试试这样问</div>
            <button
              v-for="ex in examples"
              :key="ex"
              class="ai-example-chip"
              @click="applyExample(ex)"
            >
              {{ ex }}
            </button>
          </div>

          <!-- 加载中 -->
          <div class="ai-loading" v-if="loading">
            <div class="ai-loading-dots">
              <span></span><span></span><span></span>
            </div>
            <span>AI 正在理解你的需求…</span>
          </div>

          <!-- 结果 -->
          <template v-if="searched && !loading">
            <!-- 意图分析 -->
            <div class="ai-analysis" v-if="intent">
              <div class="ai-analysis-head">
                <el-icon><Aim /></el-icon>
                <span class="ai-analysis-title">AI 理解</span>
                <span class="ai-analysis-summary">{{ summary }}</span>
              </div>
              <div class="ai-analysis-tags" v-if="intentTags.length">
                <span
                  v-for="(tag, idx) in intentTags"
                  :key="idx"
                  class="ai-intent-tag"
                >{{ tag }}</span>
              </div>
            </div>

            <!-- 识图结果摘要 -->
            <div class="ai-vision" v-if="vision">
              <div class="ai-vision-head">
                <el-icon><Picture /></el-icon>
                <span class="ai-analysis-title">图片识别结果</span>
                <span class="ai-analysis-summary">已识别出以下特征，为你匹配相似商品</span>
              </div>
              <div class="ai-analysis-tags" v-if="vision.detected && vision.detected.length">
                <span v-for="(d, i) in vision.detected" :key="i" class="ai-intent-tag ai-tag-strong">{{ d }}</span>
              </div>
              <div class="ai-vision-preview" v-if="visionPreview">
                <img :src="visionPreview" alt="识图预览" />
              </div>
            </div>

            <!-- 商品结果 -->
            <template v-if="results.length">
              <div class="ai-result-title">
                找到 {{ total }} 件商品
                <span class="ai-result-sub">按 AI 匹配度排序</span>
              </div>
              <div class="ai-items">
                <div
                  v-for="item in results"
                  :key="item.id"
                  class="ai-item"
                  @click="goDetail(item.id)"
                >
                  <div class="ai-item-thumb">
                    <img :src="resolveImage(item.image)" :alt="item.name" @error="onImgError" />
                  </div>
                  <div class="ai-item-main">
                    <div class="ai-item-name" v-html="item.highlight || item.name"></div>
                    <div class="ai-item-meta">
                      <span class="ai-item-price">¥{{ item.price }}</span>
                      <span class="ai-item-brand" v-if="item.brand">{{ item.brand }}</span>
                      <span class="ai-item-sales" v-if="item.salesCount > 0">已售 {{ item.salesCount }}</span>
                    </div>
                    <div class="ai-item-reasons" v-if="item.reasons && item.reasons.length">
                      <span v-for="(r, ri) in item.reasons.slice(0, 3)" :key="ri" class="ai-reason">{{ r }}</span>
                    </div>
                  </div>
                  <div class="ai-item-match">
                    <el-progress
                      :percentage="item.match || 0"
                      :stroke-width="6"
                      :color="matchColor(item.match)"
                      :show-text="false"
                    />
                    <span class="ai-item-match-text">匹配 {{ item.match || 0 }}%</span>
                  </div>
                </div>
              </div>
            </template>

            <!-- 无结果 -->
            <div class="ai-empty" v-else>
              <el-icon><Search /></el-icon>
              <p>{{ emptyText }}</p>
              <p class="ai-empty-sub">试试换个说法，或点击下方推荐词</p>
            </div>

            <!-- 搜索联想 -->
            <div class="ai-suggestions" v-if="suggestions.length">
              <span class="ai-suggestions-label">猜你想搜</span>
              <button
                v-for="s in suggestions"
                :key="s.text"
                class="ai-example-chip"
                @click="applyExample(s.text)"
              >{{ s.text }}</button>
            </div>
          </template>
        </div>
      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { MagicStick, Search, Camera, Close, Aim, Picture } from '@element-plus/icons-vue'
import { aiSearch, aiImageSearch } from '@/api/ai'

const props = defineProps({
  placeholder: {
    type: String,
    default: '试试：100元以内的国风手办、300元左右的盲盒'
  },
})

const emit = defineEmits(['search', 'image-search'])

const router = useRouter()

const query = ref('')
const focused = ref(false)
const loading = ref(false)
const searched = ref(false)
const results = ref([])
const suggestions = ref([])
const summary = ref('')
const intent = ref(null)
const total = ref(0)
const vision = ref(null)
const visionPreview = ref('')
const inputRef = ref(null)
const fileRef = ref(null)
const panelRef = ref(null)

/** 展开态：聚焦 / 加载 / 有结果 / 有联想 时显示 iOS 浮层 */
const open = computed(() => focused.value || loading.value || searched.value || showExamples.value)

const examples = [
  '100元以内的国风手办',
  '适合送女朋友的粉色毛绒',
  '300元左右的盲盒',
  '最便宜的乐高积木',
  '热销的高达模型'
]

const intentTags = computed(() => {
  const it = intent.value
  if (!it) return []
  const tags = []
  if (it.categoryNames && it.categoryNames.length) tags.push('分类：' + it.categoryNames.join(' / '))
  if (it.brands && it.brands.length) tags.push('品牌：' + it.brands.join(' / '))
  if (it.keywords && it.keywords.length) tags.push('关键词：' + it.keywords.join(' / '))
  if (it.minPrice != null && it.maxPrice != null) tags.push(`预算：¥${it.minPrice} ~ ¥${it.maxPrice}`)
  else if (it.maxPrice != null) tags.push(`预算：¥${it.maxPrice} 以内`)
  else if (it.minPrice != null) tags.push(`预算：¥${it.minPrice} 以上`)
  if (it.hot) tags.push('热销优先')
  if (it.new) tags.push('新品优先')
  if (it.cheap) tags.push('性价比优先')
  return tags
})

const emptyText = computed(() => {
  if (vision.value) return '没有找到与图片相似的商品'
  return query.value ? `没有找到与「${query.value}」匹配的商品` : '请输入想找的商品描述'
})

/** 聚焦或输入内容时显示"识图/搜索"工具按钮，未聚焦收起成普通搜索框 */
const showTools = computed(() => focused.value || query.value.trim().length > 0)

/** 示例问法：聚焦或已输入内容时展示 */
const showExamples = computed(() => focused.value || query.value.trim().length > 0)

/** 点击面板外部时收起 */
function onDocClick(e) {
  if (!panelRef.value || panelRef.value.contains(e.target)) return
  focused.value = false
  searched.value = false
  results.value = []
  suggestions.value = []
  vision.value = null
  visionPreview.value = ''
}

function onKeydown(e) {
  if (e.key === 'Escape') {
    focused.value = false
    inputRef.value && inputRef.value.blur()
  }
}

onMounted(() => {
  document.addEventListener('click', onDocClick)
  document.addEventListener('keydown', onKeydown)
})

onUnmounted(() => {
  document.removeEventListener('click', onDocClick)
  document.removeEventListener('keydown', onKeydown)
})

function onBlur() {
  // 延迟处理，保证点击"识图/搜索"按钮时不会先收起
  setTimeout(() => {
    focused.value = false
  }, 150)
}

function applyExample(text) {
  query.value = text
  doSearch()
}

async function doSearch() {
  const q = query.value.trim()
  if (!q) {
    ElMessage.warning('请输入想找的商品描述')
    return
  }
  loading.value = true
  searched.value = true
  vision.value = null
  visionPreview.value = ''
  try {
    const res = await aiSearch(q)
    const data = res.data || {}
    results.value = data.items || []
    suggestions.value = data.suggestions || []
    summary.value = data.summary || ''
    intent.value = data.intent || null
    total.value = data.total || 0
    emit('search', data)
  } catch (e) {
    results.value = []
    total.value = 0
    ElMessage.error('AI 搜索失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

function pickFile() {
  fileRef.value && fileRef.value.click()
}

function readFileAsDataUrl(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result)
    reader.onerror = () => reject(new Error('读取图片失败'))
    reader.readAsDataURL(file)
  })
}

const MAX_IMAGE_SIZE = 4 * 1024 * 1024

async function onFileChange(e) {
  const file = e.target.files && e.target.files[0]
  e.target.value = ''
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  if (file.size > MAX_IMAGE_SIZE) {
    ElMessage.warning('图片不能超过 4MB，请压缩后再试')
    return
  }
  loading.value = true
  searched.value = true
  results.value = []
  total.value = 0
  suggestions.value = []
  intent.value = null
  vision.value = null
  try {
    const dataUrl = await readFileAsDataUrl(file)
    visionPreview.value = dataUrl
    const res = await aiImageSearch({
      imageBase64: dataUrl,
      filename: file.name,
      hint: query.value.trim() || undefined
    })
    const data = res.data || {}
    vision.value = data
    results.value = data.matches || []
    total.value = data.count || (data.matches ? data.matches.length : 0)
    summary.value = 'AI 识图'
    emit('image-search', data)
  } catch (err) {
    ElMessage.error(err?.message || '图片识别失败，请稍后重试')
    results.value = []
  } finally {
    loading.value = false
  }
}

function goDetail(id) {
  emit('search', { picked: id })
  focused.value = false
  searched.value = false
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

function matchColor(match) {
  if (match >= 80) return '#16a34a'
  if (match >= 50) return '#d97706'
  return '#9ca3af'
}
</script>

<style scoped>
/* ================= AI 搜索面板（iOS 风格） ================= */
.ai-search-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  flex: 0 0 auto;
  width: 300px;
  max-width: 520px;
}

/* 搜索框本体：收起态为浅灰圆角胶囊（iOS 搜索栏） */
.ai-box {
  position: relative;
  width: 100%;
  padding: 0;
  border-radius: 999px;
  background: rgba(142, 142, 147, 0.14);
  backdrop-filter: blur(20px) saturate(180%);
  -webkit-backdrop-filter: blur(20px) saturate(180%);
  border: 1px solid rgba(0, 0, 0, 0.04);
  transition: background 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.ai-box:focus-within,
.ai-box.is-open {
  background: rgba(255, 255, 255, 0.96);
  border-color: rgba(0, 0, 0, 0.06);
  box-shadow:
    0 10px 34px rgba(0, 0, 0, 0.14),
    0 2px 8px rgba(0, 0, 0, 0.06);
}

.ai-input-row {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 15px 6px 15px;
  min-height: 42px;
  box-sizing: border-box;
}

/* 工具按钮浮在输入框右侧：仅覆盖，不参与布局，避免撑宽头部挤压导航 */
.ai-tools {
  position: absolute;
  right: 6px;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  gap: 6px;
  pointer-events: auto;
}

.ai-tools-enter-active,
.ai-tools-leave-active {
  transition: opacity 0.16s ease, transform 0.18s ease;
}

.ai-tools-enter-from,
.ai-tools-leave-to {
  opacity: 0;
  transform: translateY(-50%) translateX(6px);
}

.ai-input-icon {
  color: rgba(60, 60, 67, 0.55);
  font-size: 16px;
  flex-shrink: 0;
}

.ai-input {
  flex: 1;
  min-width: 0;
  border: none;
  outline: none;
  background: transparent;
  font-size: 15px;
  letter-spacing: -0.01em;
  color: #1c1c1e;
  height: 32px;
  transition: padding-right 0.18s ease;
}

/* 按钮出现时给文字留出右侧空间 */
.ai-box.is-active .ai-input {
  padding-right: 96px;
}

.ai-box.is-active .ai-input::placeholder {
  color: transparent;
}

.ai-box.is-active .ai-input::placeholder {
  color: transparent;
}

.ai-input::placeholder {
  color: rgba(60, 60, 67, 0.5);
}

/* 识图按钮：iOS 浅灰圆角 */
.ai-img-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 6px 9px;
  border: none;
  border-radius: 999px;
  background: rgba(118, 118, 128, 0.12);
  color: #3a3a3c;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.18s ease, transform 0.18s ease;
  flex-shrink: 0;
}

.ai-img-btn:hover {
  background: rgba(118, 118, 128, 0.2);
}

.ai-img-btn:active {
  transform: scale(0.96);
}

/* 搜索按钮：iOS 实心黑胶囊 */
.ai-go-btn {
  padding: 7px 13px;
  border: none;
  border-radius: 999px;
  background: #1c1c1e;
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: -0.01em;
  cursor: pointer;
  transition: background 0.18s ease, transform 0.18s ease, opacity 0.18s ease;
  flex-shrink: 0;
  white-space: nowrap;
}

.ai-go-btn:hover:not(:disabled) {
  background: #3a3a3c;
}

.ai-go-btn:active:not(:disabled) {
  transform: scale(0.97);
}

.ai-go-btn:disabled {
  opacity: 0.5;
  cursor: default;
}

.ai-file-input {
  display: none;
}

/* ================= 展开浮层 ================= */
.ai-sheet {
  position: absolute;
  left: 0;
  right: 0;
  top: calc(100% + 8px);
  z-index: 30;
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
  max-height: min(68vh, 640px);
  overflow-y: auto;
  overflow-x: hidden;
  padding: 8px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(30px) saturate(180%);
  -webkit-backdrop-filter: blur(30px) saturate(180%);
  border: 1px solid rgba(0, 0, 0, 0.05);
  box-shadow:
    0 20px 50px rgba(0, 0, 0, 0.16),
    0 4px 12px rgba(0, 0, 0, 0.06);
  overscroll-behavior: contain;
}

.ai-sheet-enter-active,
.ai-sheet-leave-active {
  transition: opacity 0.18s ease, transform 0.2s cubic-bezier(0.22, 0.61, 0.36, 1);
  transform-origin: top center;
}

.ai-sheet-enter-from,
.ai-sheet-leave-to {
  opacity: 0;
  transform: translateY(-6px) scale(0.98);
}

/* iOS 列表分组标题 */
.ai-sheet-title,
.ai-suggestions-label {
  padding: 8px 12px 6px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.02em;
  color: rgba(60, 60, 67, 0.6);
}

/* 示例问法：类似 iOS 设置列表的行 */
.ai-examples {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  min-width: 0;
}

.ai-example-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  width: auto;
  min-width: 0;
  max-width: 100%;
  padding: 11px 12px;
  margin: 0;
  border: none;
  border-radius: 12px;
  background: transparent;
  color: #1c1c1e;
  font-size: 14px;
  letter-spacing: -0.01em;
  text-align: left;
  cursor: pointer;
  transition: background 0.14s ease;
}

.ai-example-chip::before {
  content: '';
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: rgba(60, 60, 67, 0.35);
  flex-shrink: 0;
}

.ai-example-chip:hover {
  background: rgba(118, 118, 128, 0.12);
}

.ai-example-chip:active {
  background: rgba(118, 118, 128, 0.2);
}

/* 加载中 */
.ai-loading {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 12px;
  font-size: 13px;
  color: rgba(60, 60, 67, 0.7);
}

.ai-loading-dots {
  display: inline-flex;
  gap: 4px;
}

.ai-loading-dots span {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #1c1c1e;
  opacity: 0.7;
  animation: aiDot 1.2s infinite ease-in-out;
}

.ai-loading-dots span:nth-child(2) { animation-delay: 0.15s; }
.ai-loading-dots span:nth-child(3) { animation-delay: 0.3s; }

@keyframes aiDot {
  0%, 80%, 100% { opacity: 0.2; transform: scale(0.8); }
  40% { opacity: 1; transform: scale(1.15); }
}

/* 意图分析：iOS 分组卡片 */
.ai-analysis,
.ai-vision {
  padding: 10px 12px;
  border-radius: 14px;
  background: rgba(118, 118, 128, 0.08);
  margin: 4px;
}

.ai-analysis-head,
.ai-vision-head {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.ai-analysis-head .el-icon,
.ai-vision-head .el-icon {
  color: #1c1c1e;
  font-size: 14px;
}

.ai-analysis-title {
  font-size: 13px;
  font-weight: 600;
  color: #1c1c1e;
}

.ai-analysis-summary {
  font-size: 12px;
  color: rgba(60, 60, 67, 0.7);
  line-height: 1.45;
}

.ai-analysis-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 8px;
}

.ai-intent-tag {
  padding: 2px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.85);
  color: #3a3a3c;
  font-size: 11px;
  font-weight: 500;
}

.ai-tag-strong {
  background: #1c1c1e;
  color: #fff;
  font-weight: 600;
}

.ai-vision-preview {
  margin-top: 10px;
  width: 72px;
  height: 72px;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.06);
  background: #fff;
}

.ai-vision-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 结果标题 */
.ai-result-title {
  padding: 10px 12px 6px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.02em;
  color: rgba(60, 60, 67, 0.6);
}

.ai-result-sub {
  font-weight: 400;
  font-size: 11px;
  color: rgba(60, 60, 67, 0.45);
  margin-left: 4px;
}

/* 商品结果：iOS 列表（白底 + 内嵌分隔线） */
.ai-items {
  display: flex;
  flex-direction: column;
  border-radius: 14px;
  background: #fff;
  overflow: hidden;
}

.ai-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  cursor: pointer;
  transition: background 0.14s ease;
}

.ai-item + .ai-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 70px;
  right: 12px;
  height: 0.5px;
  background: rgba(60, 60, 67, 0.16);
}

.ai-item:hover {
  background: rgba(118, 118, 128, 0.08);
}

.ai-item:active {
  background: rgba(118, 118, 128, 0.16);
}

.ai-item-thumb {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  overflow: hidden;
  background: #f2f2f7;
  flex-shrink: 0;
}

.ai-item-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.ai-item-main {
  flex: 1;
  min-width: 0;
}

.ai-item-name {
  font-size: 13px;
  font-weight: 600;
  color: #1c1c1e;
  line-height: 1.35;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.ai-item-name :deep(em) {
  font-style: normal;
  color: #fff;
  background: #1c1c1e;
  padding: 0 3px;
  border-radius: 3px;
}

.ai-item-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 3px;
  flex-wrap: wrap;
}

.ai-item-price {
  font-size: 13px;
  font-weight: 700;
  color: #ff3b30;
}

.ai-item-brand {
  font-size: 11px;
  color: rgba(60, 60, 67, 0.7);
  background: rgba(118, 118, 128, 0.12);
  padding: 1px 6px;
  border-radius: 6px;
}

.ai-item-sales {
  font-size: 11px;
  color: rgba(60, 60, 67, 0.5);
}

.ai-item-reasons {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin-top: 5px;
}

.ai-reason {
  font-size: 10px;
  color: rgba(60, 60, 67, 0.75);
  background: rgba(118, 118, 128, 0.12);
  padding: 1px 6px;
  border-radius: 999px;
  white-space: nowrap;
}

.ai-item-match {
  flex-shrink: 0;
  width: 60px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.ai-item-match-text {
  font-size: 10px;
  color: rgba(60, 60, 67, 0.55);
  white-space: nowrap;
}

.ai-item-match :deep(.el-progress-bar__outer) {
  background: rgba(118, 118, 128, 0.16);
  border-radius: 999px;
}

.ai-item-match :deep(.el-progress-bar__inner) {
  border-radius: 999px;
}

/* 空状态 */
.ai-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 26px 0 16px;
  color: rgba(60, 60, 67, 0.7);
}

.ai-empty .el-icon {
  font-size: 30px;
  color: rgba(60, 60, 67, 0.3);
  margin-bottom: 4px;
}

.ai-empty p {
  font-size: 13px;
  margin: 0;
}

.ai-empty-sub {
  font-size: 12px;
  color: rgba(60, 60, 67, 0.45);
}

/* 联想词：iOS 胶囊 */
.ai-suggestions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
  padding: 4px 4px 4px;
}

.ai-suggestions-label {
  width: 100%;
  padding: 8px 8px 2px;
}

.ai-suggestions .ai-example-chip {
  width: auto;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(118, 118, 128, 0.12);
  font-size: 12px;
  font-weight: 500;
}

.ai-suggestions .ai-example-chip::before {
  display: none;
}

/* 响应式 */
@media (max-width: 1200px) {
  .ai-search-panel {
    width: 240px;
  }
}

@media (max-width: 576px) {
  .ai-search-panel {
    max-width: none;
    width: 100%;
  }
  .ai-sheet {
    max-height: 60vh;
  }
  .ai-item-match {
    width: 52px;
  }
}
</style>
