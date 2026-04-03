<template>
  <div class="favorite-page">
    <header class="header glass">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">Designer Toy Mall</span>
        </div>

        <button class="back-btn" @click="$router.go(-1)">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </button>
      </div>
    </header>

    <main class="main">
      <div class="container main-content">
        <div class="page-header">
          <h1 class="page-title">
            <el-icon><Star /></el-icon>
            我的收藏
            <span class="favorite-count" v-if="favoriteList.length > 0">{{ favoriteList.length }}</span>
          </h1>
          <p class="page-subtitle" v-if="favoriteList.length > 0">共 {{ favoriteList.length }} 件收藏商品</p>
        </div>

        <div class="favorites-list">
          <div v-if="loading" class="loading-favorites">
            <div class="skeleton-grid">
              <div v-for="i in 6" :key="i" class="skeleton-card">
                <div class="skeleton-image"></div>
                <div class="skeleton-info">
                  <div class="skeleton-line"></div>
                  <div class="skeleton-line short"></div>
                </div>
              </div>
            </div>
          </div>

          <div v-else-if="favoriteList.length === 0" class="empty-favorites glass-card">
            <div class="empty-illustration">
              <svg viewBox="0 0 120 120" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="60" cy="60" r="50" fill="var(--color-bg-glass)" stroke="var(--color-border)" stroke-width="2"/>
                <path d="M60 85L65.5 73.5C67 70.5 70 69 73 70.5L85 76L80 62C79 59 80 56 82 54L94 46L80 42C77 41.5 75 39 75.5 36L78 26L64 32C61 33 58 32 56 29L48 18L50 32C50.5 35 49 38 46 39L32 42L46 50C49 51.5 50 54 49 57L46 67L58 64.5C61 64 63.5 65 65.5 67.5L60 85Z" fill="var(--color-bg-tertiary)" stroke="var(--color-border)" stroke-width="1.5"/>
              </svg>
            </div>
            <h3 class="empty-title">还没有收藏商品</h3>
            <p class="empty-desc">快去发现喜欢的潮玩吧</p>
            <button class="btn btn-primary" @click="$router.push('/products')">
              <el-icon><ShoppingCart /></el-icon>
              去逛逛
            </button>
          </div>

          <!-- 浏览历史卡片 - 始终显示 -->
          <div class="history-section" v-if="browseHistory.length > 0 || true">
            <div
              class="history-card glass-card"
              @click="showBrowseHistory = true"
            >
              <div class="history-card-header">
                <div class="history-card-icon">
                  <el-icon><Clock /></el-icon>
                </div>
                <h3 class="history-card-title">浏览历史</h3>
                <span class="history-card-count" v-if="browseHistory.length > 0">{{ browseHistory.length }}</span>
              </div>
              
              <!-- 有浏览记录时显示预览 -->
              <div class="history-card-preview" v-if="browseHistory.length > 0">
                <div
                  v-for="(item, index) in browseHistory.slice(0, 4)"
                  :key="item.id"
                  class="history-preview-item"
                  :style="{ zIndex: 4 - index }"
                >
                  <img :src="item.mainImage || item.image" :alt="item.name" />
                </div>
                <div v-if="browseHistory.length > 4" class="history-more">
                  +{{ browseHistory.length - 4 }}
                </div>
              </div>
              
              <!-- 没有浏览记录时显示空状态 -->
              <div class="history-card-empty" v-else>
                <el-icon :size="32"><Clock /></el-icon>
                <p>暂无浏览记录</p>
              </div>
              
              <p class="history-card-desc">
                {{ browseHistory.length > 0 ? '点击查看全部浏览记录' : '点击去浏览商品' }}
              </p>
            </div>
          </div>

          <div class="favorites-grid" v-if="favoriteList.length > 0">
            <div
              v-for="product in favoriteList"
              :key="product.id"
              class="favorite-card glass-card"
              @mouseenter="hoveredProduct = product.id"
              @mouseleave="hoveredProduct = null"
            >
              <div class="card-image-wrapper" @click="goToDetail(product.id)">
                <ProductImage :src="product.mainImage" :alt="product.name" />
                <div class="image-overlay">
                  <span class="view-detail">
                    <el-icon><View /></el-icon>
                    查看详情
                  </span>
                </div>
                <div class="card-badges" v-if="product.originalPrice && product.originalPrice > product.price">
                  <span class="discount-badge">
                    {{ Math.round((1 - product.price / product.originalPrice) * 100) }}% OFF
                  </span>
                </div>
                <button
                  class="remove-button"
                  :class="{ 'hover': hoveredProduct === product.id }"
                  @click.stop="handleRemove(product.id)"
                >
                  <el-icon><Close /></el-icon>
                </button>
              </div>

              <div class="product-info">
                <div class="product-brand" v-if="product.brand">{{ product.brand }}</div>
                <h3 class="product-name" @click="goToDetail(product.id)">{{ product.name }}</h3>

                <div class="price-row">
                  <div class="price-wrapper">
                    <span class="current-price">¥{{ product.price }}</span>
                    <span v-if="product.originalPrice" class="original-price">¥{{ product.originalPrice }}</span>
                  </div>
                </div>

                <div class="stock-status" v-if="product.stock === 0">
                  <el-icon><Warning /></el-icon>
                  已售罄
                </div>
                <div class="stock-status low" v-else-if="product.stock < 10">
                  <el-icon><Clock /></el-icon>
                  仅剩 {{ product.stock }} 件
                </div>

                <div class="card-actions">
                  <button
                    class="action-btn add-to-cart"
                    :disabled="product.stock === 0"
                    @click.stop="handleAddToCart(product)"
                  >
                    <el-icon><ShoppingCart /></el-icon>
                    加入购物车
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- 浏览历史弹窗 -->
    <el-dialog
      v-model="showBrowseHistory"
      title="浏览历史"
      width="800px"
      class="history-dialog"
      destroy-on-close
    >
      <div class="history-dialog-content">
        <div v-if="browseHistory.length === 0" class="history-empty">
          <el-icon :size="48"><Clock /></el-icon>
          <p>暂无浏览记录</p>
        </div>
        <div v-else class="history-grid">
          <div
            v-for="product in browseHistory"
            :key="product.id"
            class="history-dialog-item"
            @click="goToDetail(product.id); showBrowseHistory = false"
          >
            <div class="history-item-image">
              <img :src="product.mainImage || product.image" :alt="product.name" />
            </div>
            <div class="history-item-info">
              <h4 class="history-item-name">{{ product.name }}</h4>
              <p class="history-item-price">¥{{ product.price }}</p>
              <p class="history-item-time">{{ formatBrowseTime(product.browseTime) }}</p>
            </div>
            <button class="history-item-remove" @click.stop="removeFromHistory(product.id)">
              <el-icon><Close /></el-icon>
            </button>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="history-dialog-footer">
          <span class="history-total">共 {{ browseHistory.length }} 条记录</span>
          <el-button @click="showBrowseHistory = false">关闭</el-button>
          <el-button type="danger" @click="clearBrowseHistory" v-if="browseHistory.length > 0">
            清空历史
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Star, StarFilled, ShoppingCart, View, Close, Warning, Clock, Delete } from '@element-plus/icons-vue'
import { getFavoriteList, deleteFavorite } from '@/api/favorite'
import { addToCart } from '@/api/cart'
import ProductImage from '@/components/ProductImage.vue'

const router = useRouter()

const favoriteList = ref([])
const loading = ref(true)
const hoveredProduct = ref(null)
const browseHistory = ref([])
const showBrowseHistory = ref(false)

onMounted(async () => {
  await loadFavorites()
  loadBrowseHistory()
})

const loadFavorites = async () => {
  try {
    loading.value = true
    const res = await getFavoriteList()
    favoriteList.value = res.data || []
  } catch (e) {
    console.error(e)
    ElMessage.error('加载收藏失败')
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  // 记录浏览历史
  const product = favoriteList.value.find(p => p.id === id)
  if (product) {
    addToBrowseHistory(product)
  }
  router.push(`/product/${id}`)
}

// 浏览历史相关方法
const loadBrowseHistory = () => {
  const history = localStorage.getItem('browseHistory')
  if (history) {
    browseHistory.value = JSON.parse(history)
  }
}

const saveBrowseHistory = () => {
  localStorage.setItem('browseHistory', JSON.stringify(browseHistory.value))
}

const addToBrowseHistory = (product) => {
  // 移除已存在的相同商品
  const index = browseHistory.value.findIndex(p => p.id === product.id)
  if (index > -1) {
    browseHistory.value.splice(index, 1)
  }
  
  // 添加到开头
  browseHistory.value.unshift({
    id: product.id,
    name: product.name,
    price: product.price,
    mainImage: product.mainImage,
    browseTime: new Date().toISOString()
  })
  
  // 最多保留20条
  if (browseHistory.value.length > 20) {
    browseHistory.value = browseHistory.value.slice(0, 20)
  }
  
  saveBrowseHistory()
}

const removeFromHistory = (id) => {
  const index = browseHistory.value.findIndex(p => p.id === id)
  if (index > -1) {
    browseHistory.value.splice(index, 1)
    saveBrowseHistory()
    ElMessage.success('已移除浏览记录')
  }
}

const clearBrowseHistory = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有浏览历史吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    browseHistory.value = []
    localStorage.removeItem('browseHistory')
    ElMessage.success('浏览历史已清空')
  } catch {
    // 用户取消
  }
}

const formatBrowseTime = (time) => {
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

const handleRemove = async (id) => {
  try {
    await deleteFavorite({ productId: id })
    ElMessage.success('已取消收藏')
    await loadFavorites()
  } catch (e) {
    console.error(e)
    ElMessage.error('取消收藏失败')
  }
}

const handleAddToCart = async (product) => {
  if (product.stock === 0) {
    ElMessage.warning('商品已售罄')
    return
  }
  try {
    await addToCart({ productId: product.id, quantity: 1 })
    ElMessage.success('已加入购物车')
  } catch (e) {
    console.error(e)
    ElMessage.error('添加失败，请先登录')
  }
}
</script>

<style scoped>
.favorite-page {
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
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 32px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.page-title .el-icon {
  font-size: 32px;
  color: var(--color-text-secondary);
}

.favorite-count {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-tertiary);
  background: var(--color-bg-glass);
  padding: 4px 12px;
  border-radius: var(--radius-md);
}

.page-subtitle {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0;
}

/* 浏览历史区域 */
.history-section {
  margin-bottom: 32px;
}

.history-section .history-card {
  max-width: 320px;
  background: linear-gradient(135deg, var(--color-bg-glass) 0%, var(--color-bg-glass-hover) 100%);
  border: 2px dashed var(--color-border);
  border-radius: var(--radius-xl);
  padding: 24px;
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.history-section .history-card:hover {
  border-color: var(--color-text-primary);
  background: linear-gradient(135deg, var(--color-bg-glass-hover) 0%, var(--color-bg-glass) 100%);
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.favorite-card {
  overflow: hidden;
  transition: all var(--transition-base);
}

.favorite-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-glass-lg);
}

/* 浏览历史卡片 */
.history-card {
  background: linear-gradient(135deg, var(--color-bg-glass) 0%, var(--color-bg-glass-hover) 100%);
  border: 2px dashed var(--color-border);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.history-card:hover {
  border-color: var(--color-text-primary);
  background: linear-gradient(135deg, var(--color-bg-glass-hover) 0%, var(--color-bg-glass) 100%);
}

.history-card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.history-card-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--color-text-primary);
  display: flex;
  align-items: center;
  justify-content: center;
}

.history-card-icon .el-icon {
  color: var(--color-bg-primary);
  font-size: 20px;
}

.history-card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.history-card-count {
  font-size: 12px;
  font-weight: 500;
  color: var(--color-text-tertiary);
  background: var(--color-bg-glass);
  padding: 2px 8px;
  border-radius: var(--radius-sm);
}

.history-card-preview {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  position: relative;
  height: 60px;
}

.history-preview-item {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid var(--color-bg-primary);
  margin-left: -15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.history-preview-item:first-child {
  margin-left: 0;
}

.history-preview-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.history-more {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  margin-left: -15px;
  border: 2px solid var(--color-bg-primary);
}

.history-card-desc {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin: 0;
}

.history-card-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 20px 0;
  color: var(--color-text-tertiary);
}

.history-card-empty .el-icon {
  opacity: 0.5;
}

.history-card-empty p {
  font-size: 13px;
  margin: 0;
}

/* 浏览历史弹窗 */
.history-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid var(--color-border);
  padding: 20px 24px;
  margin: 0;
}

.history-dialog :deep(.el-dialog__title) {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.history-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.history-dialog-content {
  max-height: 500px;
  overflow-y: auto;
}

.history-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: var(--color-text-tertiary);
}

.history-empty .el-icon {
  margin-bottom: 16px;
  opacity: 0.5;
}

.history-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
  padding: 20px;
}

.history-dialog-item {
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}

.history-dialog-item:hover {
  transform: translateY(-4px);
  border-color: var(--color-text-primary);
  box-shadow: var(--shadow-glass);
}

.history-item-image {
  width: 100%;
  aspect-ratio: 1;
  overflow: hidden;
}

.history-item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-fast);
}

.history-dialog-item:hover .history-item-image img {
  transform: scale(1.05);
}

.history-item-info {
  padding: 12px;
}

.history-item-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin: 0 0 6px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.history-item-price {
  font-size: 14px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 4px 0;
}

.history-item-time {
  font-size: 11px;
  color: var(--color-text-tertiary);
  margin: 0;
}

.history-item-remove {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.5);
  border: none;
  border-radius: 50%;
  color: white;
  cursor: pointer;
  opacity: 0;
  transition: all var(--transition-fast);
}

.history-dialog-item:hover .history-item-remove {
  opacity: 1;
}

.history-item-remove:hover {
  background: rgba(255, 69, 0, 0.9);
}

.history-dialog-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.history-total {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.card-image-wrapper {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  overflow: hidden;
  cursor: pointer;
  background: var(--color-bg-glass);
}

.card-image-wrapper:hover .product-image {
  transform: scale(1.08);
}

.card-image-wrapper:hover .image-overlay {
  opacity: 1;
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.view-detail {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.95);
  color: var(--color-text-primary);
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 600;
}

.card-badges {
  position: absolute;
  top: 12px;
  left: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  z-index: 10;
}

.discount-badge {
  padding: 4px 10px;
  background: rgba(255, 69, 0, 0.9);
  color: white;
  font-size: 11px;
  font-weight: 600;
  border-radius: var(--radius-sm);
  backdrop-filter: blur(12px);
}

.remove-button {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(12px);
  border: 1px solid var(--color-border);
  border-radius: 50%;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
  opacity: 0;
  transform: scale(0.8);
  z-index: 10;
}

.remove-button.hover,
.card-image-wrapper:hover .remove-button {
  opacity: 1;
  transform: scale(1);
}

.remove-button:hover {
  background: rgba(255, 69, 0, 0.9);
  border-color: rgba(255, 69, 0, 0.9);
  color: white;
}

.product-info {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.product-brand {
  font-size: 10px;
  color: var(--color-text-tertiary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin: 0;
}

.product-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin: 0;
  cursor: pointer;
  transition: color var(--transition-fast);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
  min-height: 36px;
}

.product-name:hover {
  color: var(--color-accent-hover);
}

.price-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 4px;
}

.price-wrapper {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.current-price {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.original-price {
  font-size: 12px;
  color: var(--color-text-tertiary);
  text-decoration: line-through;
}

.stock-status {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  font-weight: 500;
  color: var(--color-text-tertiary);
}

.stock-status.low {
  color: #ff6b35;
}

.stock-status .el-icon {
  font-size: 12px;
}

.card-actions {
  margin-top: 8px;
}

.action-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px 16px;
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  border: none;
  border-radius: var(--radius-md);
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.action-btn:hover:not(:disabled) {
  background: var(--color-accent-hover);
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.action-btn .el-icon {
  font-size: 14px;
}

.loading-favorites {
  padding: 20px 0;
}

.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.skeleton-card {
  background: var(--color-bg-glass);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.skeleton-image {
  width: 100%;
  aspect-ratio: 1;
  background: linear-gradient(90deg, var(--color-bg-glass) 25%, var(--color-bg-glass-hover) 50%, var(--color-bg-glass) 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-info {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.skeleton-line {
  height: 12px;
  background: linear-gradient(90deg, var(--color-bg-glass) 25%, var(--color-bg-glass-hover) 50%, var(--color-bg-glass) 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: var(--radius-sm);
}

.skeleton-line.short {
  width: 60%;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.empty-favorites {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 40px;
  text-align: center;
}

.empty-illustration {
  width: 120px;
  height: 120px;
  margin-bottom: 24px;
  opacity: 0.8;
}

.empty-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.empty-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0 0 32px 0;
}

.btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 28px;
  font-size: 14px;
  font-weight: 600;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
  outline: none;
}

.btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.btn-primary:hover {
  background: var(--color-accent-hover);
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

@media (max-width: 992px) {
  .header {
    left: 16px;
    right: 16px;
  }

  .favorites-grid {
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
    gap: 16px;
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

  .main {
    padding-top: 100px;
  }

  .page-title {
    font-size: 22px;
  }

  .favorites-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .product-info {
    padding: 12px;
  }

  .current-price {
    font-size: 16px;
  }

  .action-btn {
    padding: 8px 12px;
    font-size: 11px;
  }

  .empty-favorites {
    padding: 60px 20px;
  }
}
</style>
