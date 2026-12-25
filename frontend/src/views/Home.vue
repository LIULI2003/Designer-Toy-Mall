<template>
  <div class="home">
    <!-- Header -->
    <header class="header glass">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">Designer Toy Mall</span>
        </div>
        
        <nav class="nav-menu">
          <a class="nav-item" :class="{ active: $route.path === '/' }" @click="$router.push('/')">首页</a>
          <a class="nav-item" :class="{ active: $route.path === '/products' }" @click="$router.push('/products')">全部商品</a>
          <a class="nav-item" :class="{ active: $route.path === '/hot' }" @click="$router.push('/hot')">热门商品</a>
          <a class="nav-item" :class="{ active: $route.path === '/stores' }" @click="$router.push('/stores')">店铺</a>
        </nav>
        
        <div class="user-actions">
          <AiSearchPanel placeholder="试试：100元以内的国风手办、300元左右的盲盒" />
          
          <div class="cart-btn glass" @click="handleCartClick">
            <el-icon><ShoppingCart /></el-icon>
            <span v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</span>
          </div>
          
          <template v-if="userStore.isLoggedIn()">
            <el-dropdown 
              trigger="hover" 
              placement="bottom-end" 
              popper-class="liquid-dropdown-popper"
              :popper-options="{
                modifiers: [
                  { name: 'offset', options: { offset: [112, 12] } }
                ]
              }"
            >
              <div class="avatar-trigger glass">
                <el-badge :value="unreadMessageCount" :hidden="unreadMessageCount === 0" :max="99">
                  <el-avatar :size="38" :src="userStore.userInfo.avatar" />
                </el-badge>
              </div>
              <template #dropdown>
                <div class="liquid-dropdown">
                  <div class="dropdown-user-capsule">
                    <el-avatar :size="48" :src="userStore.userInfo.avatar" />
                    <div class="dropdown-user-info">
                      <span class="dropdown-user-name">{{ userStore.userInfo.nickname || userStore.userInfo.username || '用户' }}</span>
                      <span class="dropdown-user-email">{{ userStore.userInfo.email || '' }}</span>
                    </div>
                    <el-badge :value="unreadMessageCount" :hidden="unreadMessageCount === 0" :max="99" class="dropdown-badge" />
                  </div>
                  <div class="dropdown-divider"></div>
                  <div class="dropdown-menu-item" @click="goToMessages">
                    <el-icon><ChatDotRound /></el-icon>
                    <span>我的消息</span>
                  </div>
                  <div class="dropdown-menu-item" @click="$router.push('/orders')">
                    <el-icon><ShoppingBag /></el-icon>
                    <span>我的订单</span>
                  </div>
                  <div class="dropdown-menu-item" @click="$router.push('/after-sales')">
                    <el-icon><Service /></el-icon>
                    <span>售后服务</span>
                  </div>
                  <div class="dropdown-menu-item" @click="$router.push('/favorite')">
                    <el-icon><Star /></el-icon>
                    <span>我的收藏</span>
                  </div>
                  <div class="dropdown-menu-item" @click="$router.push('/address')">
                    <el-icon><Location /></el-icon>
                    <span>地址管理</span>
                  </div>
                  <div class="dropdown-menu-item" @click="$router.push('/profile')">
                    <el-icon><User /></el-icon>
                    <span>个人中心</span>
                  </div>
                  <div class="dropdown-divider"></div>
                  <div class="dropdown-menu-item dropdown-menu-item--danger" @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon>
                    <span>退出登录</span>
                  </div>
                </div>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <div class="auth-buttons">
              <button class="btn btn-outline glass" @click="$router.push('/login')">登录</button>
              <button class="btn btn-primary" @click="$router.push('/register')">注册</button>
            </div>
          </template>
        </div>
      </div>
    </header>

    <!-- Main Content -->
    <main class="main">
      <!-- Banner -->
      <section class="banner-section">
        <div class="banner-glow"></div>
        <div class="stacked-carousel" :style="{ height: '600px' }">
          <div 
            v-for="(banner, index) in banners" 
            :key="banner.id" 
            class="banner-item" 
            :class="getCarouselItemClass(index)"
            :style="getCarouselItemStyle(index)"
          >
            <img :src="banner.image" :alt="banner.title" class="banner-image" />
            <div class="banner-overlay"></div>
            <div class="banner-content">
              <div class="glass-card">
                <h2 class="banner-title">{{ banner.title }}</h2>
                <p class="banner-desc">{{ banner.description || '探索设计师玩具的奇妙世界' }}</p>
                <button class="btn btn-white" @click="handleBannerClick(banner)">立即探索</button>
              </div>
            </div>
          </div>
          
          <!-- Indicators -->
          <div class="carousel-indicators">
            <button 
              v-for="(banner, index) in banners" 
              :key="banner.id" 
              class="indicator" 
              :class="{ active: currentIndex === index }"
              @click="currentIndex = index"
            ></button>
          </div>
          
          <!-- Arrows -->
          <button class="carousel-arrow left" @click="prevSlide">
            <el-icon><ArrowLeft /></el-icon>
          </button>
          <button class="carousel-arrow right" @click="nextSlide">
            <el-icon><ArrowRight /></el-icon>
          </button>
        </div>
      </section>

      <!-- Hot Products -->
      <section class="section section-hot">
        <div class="container">
          <div class="section-header">
            <div class="section-title-wrapper">
              <span class="section-number">01</span>
              <h2 class="section-title">热门商品</h2>
            </div>
            <a class="section-more" @click="$router.push('/hot')">
              <span>查看全部</span>
              <el-icon class="more-icon"><ArrowRight /></el-icon>
            </a>
          </div>
          
          <div class="products-grid">
            <div 
              v-for="product in hotProducts" 
              :key="product.id" 
              class="product-card glass-card"
              @click="goToDetail(product.id)"
            >
              <div class="product-image-wrapper">
                <ProductImage :src="product.image" :alt="product.name" />
                <div class="product-badges">
                  <span v-if="product.isHot" class="badge badge-hot">热销</span>
                  <span v-if="product.isNew" class="badge badge-new">新品</span>
                </div>
              </div>
              <div class="product-info">
                <div class="product-brand">{{ product.brand }}</div>
                <div class="product-seller" v-if="product.sellerName">{{ product.sellerName }}</div>
                <h3 class="product-name">{{ product.name }}</h3>
                <div class="product-footer">
                  <span class="product-price">¥{{ product.price }}</span>
                  <span class="product-sales">{{ product.sales || Math.floor(Math.random() * 500 + 100) }}人付款</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- New Products -->
      <section class="section section-new">
        <div class="container">
          <div class="section-header">
            <div class="section-title-wrapper">
              <span class="section-number">02</span>
              <h2 class="section-title">新品上市</h2>
            </div>
            <a class="section-more" @click="goToProducts()">
              查看全部 <el-icon><ArrowRight /></el-icon>
            </a>
          </div>
          
          <div class="products-grid">
            <div v-for="product in newProducts" :key="product.id" class="product-card glass-card" @click="goToDetail(product.id)">
              <div class="product-image-wrapper">
                <ProductImage :src="product.image" :alt="product.name" />
                <div class="product-badges">
                  <span v-if="product.isHot" class="badge badge-hot">热销</span>
                  <span v-if="product.isNew" class="badge badge-new">新品</span>
                </div>
              </div>
              <div class="product-info">
                <div class="product-brand">{{ product.brand }}</div>
                <div class="product-seller" v-if="product.sellerName">{{ product.sellerName }}</div>
                <h3 class="product-name">{{ product.name }}</h3>
                <div class="product-footer">
                  <span class="product-price">¥{{ product.price }}</span>
                  <span class="product-sales">{{ product.sales || Math.floor(Math.random() * 200 + 50) }}人付款</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- AI 智能推荐 -->
      <section class="section ai-recommend-section" v-if="aiRecommendList.length">
        <div class="container">
          <div class="section-header">
            <div class="section-title-wrapper">
              <span class="section-number">03</span>
              <h2 class="section-title">
                <span class="ai-title-badge"><el-icon><MagicStick /></el-icon>AI 猜你喜欢</span>
              </h2>
              <span class="ai-recommend-reason">{{ aiRecommendReason }}</span>
            </div>
            <a class="section-more" @click="$router.push('/products')">
              查看全部 <el-icon><ArrowRight /></el-icon>
            </a>
          </div>

          <div class="products-grid">
            <div
              v-for="product in aiRecommendList"
              :key="product.id"
              class="product-card glass-card ai-product-card"
              @click="goToDetail(product.id)"
            >
              <div class="product-image-wrapper">
                <ProductImage :src="product.image" :alt="product.name" />
                <div class="ai-match-badge">
                  <el-progress
                    :percentage="product.match || 0"
                    :stroke-width="4"
                    :color="aiMatchColor(product.match)"
                    :show-text="false"
                  />
                  <span>AI 匹配 {{ product.match || 0 }}%</span>
                </div>
              </div>
              <div class="product-info">
                <div class="product-brand">{{ product.brand }}</div>
                <h3 class="product-name">{{ product.name }}</h3>
                <div class="ai-recommend-tags" v-if="product.reasons && product.reasons.length">
                  <span v-for="(r, ri) in product.reasons.slice(0, 2)" :key="ri" class="ai-reason-tag">{{ r }}</span>
                </div>
                <div class="product-footer">
                  <span class="product-price">¥{{ product.price }}</span>
                  <span class="product-sales">{{ product.salesCount || 0 }}人付款</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>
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
            <a @click="$router.push('/profile')">个人中心</a>
          </div>
        </div>
        <div class="footer-bottom">
          <p>&copy; 2024 Designer Toy Mall. All rights reserved.</p>
        </div>
      </div>
    </footer>

    <!-- Login Dialog -->
    <el-dialog
      v-model="showLoginDialog"
      width="400px"
      :show-close="false"
      class="login-dialog"
    >
      <div class="login-dialog-content">
        <div class="login-dialog-icon">
          <el-icon><Warning /></el-icon>
        </div>
        <h3 class="login-dialog-title">请先登录</h3>
        <p class="login-dialog-desc">查看购物车需要登录账号</p>
        <div class="login-dialog-actions">
          <button class="btn btn-primary" @click="goToLogin">去登录</button>
          <button class="btn btn-secondary" @click="goHome">返回首页</button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ShoppingCart, Search, ArrowDown, ShoppingBag, Star, Location, User, SwitchButton, ArrowRight, ArrowLeft, Warning, Service, ChatDotRound, MagicStick } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getTreeCategories } from '@/api/category'
import { getHotProducts, getNewProducts } from '@/api/product'
import { getCartList } from '@/api/cart'
import { getBannerList } from '@/api/banner'
import request from '@/utils/request'
import ProductImage from '@/components/ProductImage.vue'
import AiSearchPanel from '@/components/AiSearchPanel.vue'
import { aiRecommend } from '@/api/ai'
import { checkLoginAndPrompt } from '@/utils/auth'

const router = useRouter()
const userStore = useUserStore()

const banners = ref([])
const categories = ref([])
const hotProducts = ref([])
const newProducts = ref([])
const aiRecommendList = ref([])
const aiRecommendReason = ref('热销与编辑精选')
const cartCount = ref(0)
const currentIndex = ref(0)
const unreadMessageCount = ref(0)
let autoplayInterval = null
const showLoginDialog = ref(false)

const loadUnreadMessageCount = async () => {
  try {
    const res = await request({
      url: '/messages/unread-count',
      method: 'get'
    })
    unreadMessageCount.value = res.data?.count || 0
  } catch (e) {
    console.error(e)
  }
}

const goToMessages = async () => {
  if (!userStore.isLoggedIn()) {
    const shouldProceed = await checkLoginAndPrompt()
    if (!shouldProceed) return
  }
  router.push('/messages')
}

onMounted(async () => {
  await loadBanners()
  await loadCategories()
  await loadHotProducts()
  await loadNewProducts()
  await loadAiRecommend()
  if (userStore.token) {
    await loadCartCount()
    await loadUnreadMessageCount()
  }
  // 重置轮播图状态
  currentIndex.value = 0
  // 延迟启动自动播放，确保DOM已经渲染
  setTimeout(() => {
    startAutoplay()
  }, 500)
})

onUnmounted(() => {
  stopAutoplay()
})

const loadBanners = async () => {
  try {
    const res = await getBannerList()
    if (res.data && res.data.length > 0) {
      banners.value = res.data.filter(b => b.status === 1 || b.status === true)
    } else {
      banners.value = [
        {
          id: 1,
          title: '高达模型',
          image: '/images/【哲风壁纸】4K-机动战士.png',
          description: '高达模型系列，机甲战士的终极选择',
          status: 1
        },
        {
          id: 2,
          title: '乐高积木',
          image: '/images/jimeng-2026-03-18-9557-生成乐高星球大战千年隼75192、乐高哈利波特霍格沃茨城堡71043等多款乐高积....png',
          description: '乐高积木，创意无限的拼装世界',
          status: 1
        },
        {
          id: 3,
          title: '动漫手办',
          image: '/images/jimeng-2026-03-18-3689-多款动漫手办集合，造型精美，细节丰富.png',
          description: '动漫手办，收藏爱好者的不二之选',
          status: 1
        }
      ]
    }
  } catch (e) {
    console.error(e)
    banners.value = [
      {
        id: 1,
        title: '高达模型',
        image: '/images/【哲风壁纸】4K-机动战士.png',
        description: '高达模型系列，机甲战士的终极选择',
        status: 1
      },
      {
        id: 2,
        title: '乐高积木',
        image: '/images/jimeng-2026-03-18-9557-生成乐高星球大战千年隼75192、乐高哈利波特霍格沃茨城堡71043等多款乐高积....png',
        description: '乐高积木，创意无限的拼装世界',
        status: 1
      },
      {
        id: 3,
        title: '动漫手办',
        image: '/images/jimeng-2026-03-18-3689-多款动漫手办集合，造型精美，细节丰富.png',
        description: '动漫手办，收藏爱好者的不二之选',
        status: 1
      }
    ]
  }
}

const loadCategories = async () => {
  try {
    const res = await getTreeCategories()
    categories.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const loadHotProducts = async () => {
  try {
    const res = await getHotProducts({ limit: 8 })
    hotProducts.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const loadNewProducts = async () => {
  try {
    const res = await getNewProducts({ limit: 8 })
    newProducts.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const loadAiRecommend = async () => {
  try {
    const res = await aiRecommend({ limit: 8, mode: 'home' })
    const data = res.data || {}
    aiRecommendList.value = data.items || []
    aiRecommendReason.value = data.reason || '热销与编辑精选'
  } catch (e) {
    console.error('加载 AI 推荐失败:', e)
    aiRecommendList.value = []
  }
}

const aiMatchColor = (match) => {
  if (match >= 80) return '#16a34a'
  if (match >= 50) return '#d97706'
  return '#9ca3af'
}

const loadCartCount = async () => {
  try {
    const res = await getCartList()
    cartCount.value = res.data.length
  } catch (e) {
    console.error(e)
  }
}


const handleBannerClick = (banner) => {
  if (banner.link && banner.link.trim()) {
    router.push(banner.link.trim())
  } else {
    router.push('/products')
  }
}

const goToProducts = () => {
  router.push({ path: '/products' })
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

const handleLogout = () => {
  userStore.logout()
  router.push('/')
  location.reload()
}

const handleCartClick = () => {
  if (userStore.isLoggedIn()) {
    router.push('/cart')
  } else {
    showLoginDialog.value = true
  }
}

const goToLogin = () => {
  showLoginDialog.value = false
  router.push('/login')
}

const goHome = () => {
  showLoginDialog.value = false
}

// Carousel logic
const startAutoplay = () => {
  autoplayInterval = setInterval(() => {
    nextSlide()
  }, 5000)
}

const stopAutoplay = () => {
  if (autoplayInterval) {
    clearInterval(autoplayInterval)
  }
}

const nextSlide = () => {
  currentIndex.value = (currentIndex.value + 1) % banners.value.length
}

const prevSlide = () => {
  currentIndex.value = (currentIndex.value - 1 + banners.value.length) % banners.value.length
}

const getCarouselItemClass = (index) => {
  const classes = {}
  const diff = (index - currentIndex.value + banners.value.length) % banners.value.length
  
  if (diff === 0) {
    classes.active = true
  } else if (diff === 1 || diff === banners.value.length - 1) {
    classes.side = true
  }
  
  return classes
}

const getCarouselItemStyle = (index) => {
  const diff = (index - currentIndex.value + banners.value.length) % banners.value.length
  
  if (diff === 0) {
    // Active item
    return {
      zIndex: 3,
      transform: 'scale(1) translateX(0)',
      opacity: 1,
      boxShadow: '0 15px 30px rgba(0, 0, 0, 0.2)'
    }
  } else if (diff === 1) {
    // Next item (right)
    return {
      zIndex: 2,
      transform: 'scale(0.85) translateX(30%)',
      opacity: 0.7,
      filter: 'blur(1px)',
      boxShadow: '0 10px 20px rgba(0, 0, 0, 0.15)'
    }
  } else if (diff === banners.value.length - 1) {
    // Previous item (left)
    return {
      zIndex: 2,
      transform: 'scale(0.85) translateX(-30%)',
      opacity: 0.7,
      filter: 'blur(1px)',
      boxShadow: '0 10px 20px rgba(0, 0, 0, 0.15)'
    }
  } else {
    // Other items
    return {
      zIndex: 1,
      transform: 'scale(0.7) translateX(60%)',
      opacity: 0.4,
      filter: 'blur(2px)',
      boxShadow: '0 5px 10px rgba(0, 0, 0, 0.1)'
    }
  }
}
</script>

<style scoped>
/* Header Styles - 液态玻璃 */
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
  flex: 0 0 auto;
  white-space: nowrap;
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

.nav-menu {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 0 0 auto;
}

.nav-item {
  position: relative;
  padding: 10px 20px;
  white-space: nowrap;
  flex-shrink: 0;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  cursor: pointer;
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.nav-item:hover,
.nav-item.active {
  color: var(--color-text-primary);
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.nav-item::after {
  content: '';
  position: absolute;
  bottom: 6px;
  left: 50%;
  width: 0;
  height: 2px;
  background: var(--color-text-primary);
  border-radius: 2px;
  transform: translateX(-50%);
  transition: width var(--transition-fast);
}

.nav-item:hover::after,
.nav-item.active::after {
  width: 24px;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 0 0 auto;
  min-width: 0;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.search-box:hover {
  background: rgba(255, 255, 255, 0.7);
  border-color: rgba(255, 255, 255, 0.7);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-1px);
}

.search-box input {
  width: 140px;
  background: transparent;
  border: none;
  outline: none;
  font-size: 14px;
  color: var(--color-text-primary);
  transition: width var(--transition-fast);
}

.search-box input:focus {
  width: 180px;
}

.search-box input::placeholder {
  color: var(--color-text-tertiary);
}

.search-icon {
  color: var(--color-text-tertiary);
  font-size: 16px;
}

.cart-btn {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  color: var(--color-text-secondary);
  cursor: pointer;
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.cart-btn:hover {
  color: var(--color-text-primary);
  background: rgba(255, 255, 255, 0.7);
  border-color: rgba(255, 255, 255, 0.7);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-1px);
}

.cart-btn .el-icon {
  font-size: 20px;
}

.cart-badge {
  position: absolute;
  top: 2px;
  right: 2px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  font-size: 10px;
  font-weight: 600;
  color: var(--color-bg-primary);
  background: var(--color-text-primary);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 14px 6px 6px;
  border-radius: 30px;
  cursor: pointer;
  transition: all var(--transition-fast);
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.7);
  border-color: rgba(255, 255, 255, 0.7);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-1px);
}

.user-info :deep(.el-avatar) {
  border: 2px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all var(--transition-fast);
}

.user-info:hover :deep(.el-avatar) {
  border-color: var(--color-text-primary);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: scale(1.05);
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.auth-buttons {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* Button Styles */
.btn {
  padding: 10px 20px;
  font-size: 14px;
  font-weight: 500;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
  outline: none;
}

.btn-outline {
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  color: var(--color-text-secondary);
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.btn-outline:hover {
  color: var(--color-text-primary);
  background: rgba(255, 255, 255, 0.7);
  border-color: rgba(255, 255, 255, 0.7);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  transition: all var(--transition-fast);
}

.btn-primary:hover {
  background: var(--color-accent-hover);
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.2);
  transform: translateY(-2px);
}

.btn-white {
  background: rgba(255, 255, 255, 0.9);
  color: #000000;
  padding: 14px 32px;
  font-size: 15px;
  font-weight: 600;
  border-radius: var(--radius-md);
  transition: all 0.3s ease;
}

.btn-white:hover {
  background: #ffffff;
  box-shadow: 0 8px 30px rgba(255, 255, 255, 0.4);
  transform: translateY(-2px);
}

/* Main Content */
.main {
  padding-top: 120px;
}

/* Banner Section */
.banner-section {
  position: relative;
  padding: 0 24px 100px;
  min-height: 700px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: visible;
}

.banner-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80%;
  height: 60%;
  background: radial-gradient(ellipse, rgba(255, 255, 255, 0.03) 0%, transparent 70%);
  pointer-events: none;
  z-index: 0;
}

/* Stacked Carousel Styles */
.stacked-carousel {
  position: relative;
  perspective: 1000px;
  margin: 0 auto;
  max-width: 1200px;
  width: 100%;
  height: 100%;
  overflow: visible;
}

.banner-item {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-glass-lg);
  transition: all 0.5s cubic-bezier(0.25, 0.8, 0.25, 1);
  z-index: 1;
}



.banner-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.banner-item.active .banner-image {
  transform: scale(1.05);
}

.banner-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to right, 
    rgba(5, 5, 5, 0.7) 0%, 
    rgba(5, 5, 5, 0.4) 40%, 
    rgba(5, 5, 5, 0.1) 100%);
}

.banner-content {
  position: absolute;
  top: 50%;
  left: 80px;
  transform: translateY(-50%);
  max-width: 500px;
  z-index: 2;
  transition: all 0.5s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.glass-card {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: var(--radius-xl);
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.glass-card:hover {
  background: rgba(255, 255, 255, 0.15);
  border-color: rgba(255, 255, 255, 0.3);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.banner-item.active .banner-content {
  opacity: 1;
  transform: translateY(-50%) translateX(0);
}

.banner-item.prev .banner-content,
.banner-item.next .banner-content {
  opacity: 0;
  transform: translateY(-50%) translateX(-20px);
}

.banner-title {
  font-size: 56px;
  font-weight: 700;
  line-height: 1.1;
  color: #ffffff;
  margin-bottom: 24px;
  letter-spacing: -1px;
  text-shadow: 0 4px 12px rgba(0, 0, 0, 0.5);
}

.banner-desc {
  font-size: 18px;
  line-height: 1.7;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 40px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.5);
}

/* Carousel Indicators */
.carousel-indicators {
  position: absolute;
  bottom: -50px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 12px;
  z-index: 10;
}

.indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.indicator.active {
  width: 32px;
  border-radius: 6px;
  background: var(--color-text-primary);
}

/* Carousel Arrows */
.carousel-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  color: var(--color-text-primary);
  font-size: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: center;
}

.carousel-arrow:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-50%) translateY(-2px);
}

.carousel-arrow.left {
  left: 20px;
}

.carousel-arrow.right {
  right: 20px;
}

/* Section Styles */
.section {
  position: relative;
  padding: 80px 0;
}

.section-dark {
  background: var(--color-bg-secondary);
}

.section-new {
  background: var(--color-bg-secondary);
}

.section-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 300px;
  background: radial-gradient(ellipse at top, rgba(255, 255, 255, 0.02) 0%, transparent 70%);
  pointer-events: none;
}

.section-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 40px;
}

.section-hot .section-header,
.section-new .section-header {
  margin-bottom: 32px;
}

.section-title-wrapper {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.section-number {
  font-size: 12px;
  font-weight: 600;
  color: var(--color-text-muted);
  letter-spacing: 1px;
  padding-top: 4px;
}

.section-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  letter-spacing: -0.5px;
}

.section-more {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
  padding: 8px 12px;
  border-radius: var(--radius-md);
}

.section-more:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
}

.more-icon {
  transition: transform 0.3s ease;
}

.section-more:hover .more-icon {
  transform: translateX(4px);
}

/* Products Grid */
.products-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

/* Product Card */
.product-card {
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-glass-hover);
}

.product-image-wrapper {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-lg);
}

.product-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.5) 0%, rgba(0, 0, 0, 0) 50%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.product-card:hover .product-overlay {
  opacity: 1;
}

.product-badges {
  position: absolute;
  top: 10px;
  left: 10px;
  display: flex;
  gap: 6px;
}

.badge {
  padding: 4px 10px;
  font-size: 10px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border-radius: var(--radius-sm);
  backdrop-filter: blur(8px);
}

.badge-hot {
  background: rgba(248, 113, 113, 0.9);
  color: #fff;
}

.badge-new {
  background: rgba(74, 222, 128, 0.9);
  color: #fff;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.product-card:hover .product-image {
  transform: scale(1.05);
}

.product-info {
  padding: 14px 4px;
}

.product-brand {
  font-size: 11px;
  font-weight: 500;
  color: var(--color-text-tertiary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 4px;
}

.product-seller {
  font-size: 11px;
  font-weight: 400;
  color: var(--color-text-secondary);
  margin-bottom: 6px;
}

.product-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.4;
}

.product-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.product-price {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.product-sales {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

/* Footer */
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

/* Responsive */
@media (max-width: 1200px) {
  .products-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .nav-item {
    padding: 8px 12px;
    font-size: 13px;
  }

  .logo-subtitle {
    display: none;
  }

  .user-actions {
    gap: 8px;
  }

  .banner-title {
    font-size: 48px;
  }
}

@media (max-width: 1080px) {
  .nav-menu {
    display: none;
  }
}

@media (max-width: 992px) {
  .header {
    left: 16px;
    right: 16px;
  }
  
  .products-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .nav-menu {
    display: none;
  }
  
  .banner-title {
    font-size: 40px;
  }
  
  .banner-content {
    left: 40px;
    right: 40px;
  }
  
  .section-title {
    font-size: 28px;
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
  
  .products-grid {
    grid-template-columns: 1fr;
  }
  
  .search-box {
    display: none;
  }
  
  .section-title {
    font-size: 24px;
  }
  
  .banner-title {
    font-size: 32px;
  }
  
  .banner-content {
    left: 24px;
    right: 24px;
  }
  
  .footer-content {
    flex-direction: column;
    gap: 32px;
  }
  
  .footer-links {
    flex-wrap: wrap;
  }
}

/* ===== AI 智能推荐 ===== */
.ai-recommend-section {
  background: linear-gradient(180deg, rgba(99, 102, 241, 0.04) 0%, transparent 100%);
}

.ai-title-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.ai-title-badge .el-icon {
  color: #6366f1;
  font-size: 24px;
}

.ai-recommend-reason {
  font-size: 12px;
  color: #6366f1;
  background: rgba(99, 102, 241, 0.08);
  padding: 4px 12px;
  border-radius: 20px;
  align-self: center;
  white-space: nowrap;
}

.ai-product-card {
  border: 1px solid rgba(99, 102, 241, 0.12);
}

.ai-match-badge {
  position: absolute;
  left: 10px;
  right: 10px;
  bottom: 10px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 10px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
  font-size: 11px;
  font-weight: 600;
  color: #4b5563;
  white-space: nowrap;
}

.ai-match-badge :deep(.el-progress) {
  flex: 1;
}

.ai-recommend-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin: 0 0 8px 0;
}

.ai-reason-tag {
  font-size: 10px;
  color: #059669;
  background: rgba(16, 185, 129, 0.1);
  padding: 1px 6px;
  border-radius: 6px;
}

/* Login Dialog Styles */
.login-dialog .el-dialog {
  border-radius: var(--radius-xl);
}

.login-dialog-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  text-align: center;
}

.login-dialog-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-glass);
  border-radius: 50%;
  margin-bottom: 20px;
}

.login-dialog-icon .el-icon {
  font-size: 32px;
  color: var(--color-text-secondary);
}

.login-dialog-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.login-dialog-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0 0 28px 0;
}

.login-dialog-actions {
  display: flex;
  gap: 12px;
  width: 100%;
}

.login-dialog-actions .btn {
  flex: 1;
  padding: 12px 24px;
  font-size: 14px;
  font-weight: 600;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
  outline: none;
}

.login-dialog-actions .btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.login-dialog-actions .btn-primary:hover {
  background: var(--color-accent-hover);
}

.login-dialog-actions .btn-secondary {
  background: transparent;
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
}

.login-dialog-actions .btn-secondary:hover {
  color: var(--color-text-primary);
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass);
}

/* 液态透明玻璃下拉框 */
.liquid-dropdown-popper {
  min-width: 280px !important;
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
  backdrop-filter: none !important;
  padding: 0 !important;
  margin: 0 !important;
  opacity: 1 !important;
}

.liquid-dropdown-popper .el-popper,
.liquid-dropdown-popper .el-popper__arrow {
  display: none !important;
}

.liquid-dropdown-popper.el-popper,
.liquid-dropdown-popper .el-popper,
.liquid-dropdown-popper .el-dropdown-menu__wrapper {
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
  padding: 0 !important;
  margin: 0 !important;
  opacity: 1 !important;
}

.liquid-dropdown {
  width: 280px;
  padding: 16px 12px 12px;
  background: rgba(255, 255, 255, 0.78);
  backdrop-filter: blur(32px) saturate(180%);
  -webkit-backdrop-filter: blur(32px) saturate(180%);
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 24px;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.08),
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.9),
    inset 0 0 0 1px rgba(255, 255, 255, 0.4);
  animation: liquidDropdownIn 0.35s cubic-bezier(0.22, 0.61, 0.36, 1);
  position: relative;
  overflow: hidden;
  opacity: 1 !important;
  will-change: backdrop-filter;
  transform: translateZ(0);
}

.liquid-dropdown::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.8) 20%,
    rgba(255, 255, 255, 0.95) 50%,
    rgba(255, 255, 255, 0.8) 80%,
    transparent 100%
  );
  border-radius: 24px 24px 0 0;
  z-index: 1;
  pointer-events: none;
}

.liquid-dropdown::after {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(
    ellipse at 30% 20%,
    rgba(255, 255, 255, 0.3) 0%,
    transparent 60%
  );
  pointer-events: none;
  z-index: 0;
}

@keyframes liquidDropdownIn {
  from {
    transform: translateY(-8px) scale(0.96);
  }
  to {
    transform: translateY(0) scale(1);
  }
}

.dropdown-user-capsule {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 12px 12px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  position: relative;
  z-index: 1;
  width: 100%;
  box-sizing: border-box;
}

.dropdown-user-capsule :deep(.el-avatar) {
  flex-shrink: 0;
  border: 2px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.dropdown-user-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
  flex: 1;
}

.dropdown-user-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-user-email {
  font-size: 12px;
  color: var(--color-text-muted);
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-badge {
  flex-shrink: 0;
}

.dropdown-divider {
  height: 1px;
  margin: 10px 4px;
  background: linear-gradient(90deg,
    transparent 0%,
    rgba(0, 0, 0, 0.06) 20%,
    rgba(0, 0, 0, 0.08) 50%,
    rgba(0, 0, 0, 0.06) 80%,
    transparent 100%
  );
  position: relative;
  z-index: 1;
}

.dropdown-menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 14px;
  margin: 2px 0;
  border-radius: 14px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 1;
}

.dropdown-menu-item .el-icon {
  font-size: 18px;
  opacity: 0.7;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.dropdown-menu-item:hover {
  background: rgba(255, 255, 255, 0.65);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  color: var(--color-text-primary);
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  transform: translateX(2px);
}

.dropdown-menu-item:hover .el-icon {
  opacity: 1;
}

.dropdown-menu-item--danger {
  color: #e5484d;
}

.dropdown-menu-item--danger:hover {
  color: #dc2626;
  background: rgba(229, 72, 77, 0.08);
}

/* 头像触发器 */
.avatar-trigger {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 50%;
  cursor: pointer;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1.5px solid rgba(255, 255, 255, 0.6);
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.avatar-trigger:hover {
  background: rgba(255, 255, 255, 0.7);
  border-color: rgba(255, 255, 255, 0.8);
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.08),
    inset 0 0 0 1px rgba(255, 255, 255, 0.5);
  transform: scale(1.05);
}

.avatar-trigger :deep(.el-avatar) {
  border: 2px solid rgba(255, 255, 255, 0.9);
}

.avatar-trigger :deep(.el-badge) {
  display: flex;
}
</style>
