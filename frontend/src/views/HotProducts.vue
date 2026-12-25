<template>
  <div class="hot-products-page">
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
          <div class="search-box glass">
            <el-icon class="search-icon"><Search /></el-icon>
            <input 
              v-model="keyword" 
              type="text" 
              placeholder="搜索商品" 
              @keyup.enter="handleSearch"
            />
          </div>
          
          <div class="cart-btn glass" @click="handleCartClick">
            <el-icon><ShoppingCart /></el-icon>
            <span v-if="cartCount > 0" class="cart-badge">{{ cartCount }}</span>
          </div>
          
          <template v-if="userStore.isLoggedIn()">
            <el-dropdown trigger="hover" placement="bottom-end" popper-class="liquid-dropdown-popper" :popper-options="{ modifiers: [{ name: 'offset', options: { offset: [112, 12] } }] }">
              <div class="avatar-trigger glass">
                <el-badge :value="unreadMessageCount" :hidden="unreadMessageCount === 0" :max="99">
                  <el-avatar :size="34" :src="userStore.userInfo.avatar" />
                </el-badge>
              </div>
              <template #dropdown>
                <div class="liquid-dropdown">
                  <div class="dropdown-user-capsule">
                    <el-avatar :size="44" :src="userStore.userInfo.avatar" />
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

    <!-- Hero Section -->
    <section class="hero-section">
      <div class="hero-bg">
        <div class="hero-glow"></div>
      </div>
      <div class="container hero-content">
        <div class="section-title-wrapper">
          <span class="section-number">01</span>
          <h1 class="hero-title">热门商品</h1>
        </div>
        <p class="hero-subtitle">精选潮流玩具 | 人气爆款 | 值得收藏</p>
        <div class="hero-stats glass">
          <div class="stat-item">
            <span class="stat-number">{{ totalProducts }}</span>
            <span class="stat-label">精选商品</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-number">{{ totalSales }}</span>
            <span class="stat-label">累计销量</span>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <span class="stat-number">50+</span>
            <span class="stat-label">潮流品牌</span>
          </div>
        </div>
      </div>
    </section>

    <!-- Products Grid -->
    <section class="products-section">
      <div class="container">
        <div class="products-showcase" v-if="hotProducts.length > 0">
          <div 
            v-for="(product, index) in hotProducts" 
            :key="product.id" 
            class="product-card glass-card"
            :class="[`product-card-${index}`, { featured: index === 0 }]"
            @click="goToDetail(product.id)"
          >
            <div class="product-image-container">
              <div class="product-image-wrapper">
                <ProductImage :src="product.mainImage" :alt="product.name" />
              </div>
              <div class="product-overlay">
                <div class="overlay-content">
                  <span class="view-detail">查看详情</span>
                </div>
              </div>
              <div class="product-badges" v-if="product.isHot || product.isNew">
                <span v-if="product.isHot" class="badge badge-hot">
                  <span class="badge-dot"></span>热销
                </span>
                <span v-if="product.isNew" class="badge badge-new">
                  <span class="badge-dot"></span>新品
                </span>
              </div>
              <div class="product-rank" v-if="index < 3">
                <span class="rank-number">{{ index + 1 }}</span>
              </div>
            </div>
            <div class="product-info">
              <div class="product-brand-tag">{{ product.brand }}</div>
              <h3 class="product-name">{{ product.name }}</h3>
              <div class="product-footer">
                <div class="price-wrapper">
                  <span class="product-price">¥{{ product.price }}</span>
                  <span v-if="product.originalPrice" class="product-original">¥{{ product.originalPrice }}</span>
                </div>
                <div class="product-sales">
                  <el-icon><FireIcon /></el-icon>
                  <span>{{ product.sales || Math.floor(Math.random() * 500 + 100) }}人付款</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <!-- Empty State -->
        <div class="empty-state" v-else>
          <div class="empty-icon">
            <el-icon><Box /></el-icon>
          </div>
          <h3>暂无商品</h3>
          <p>暂无热门商品，敬请期待！</p>
        </div>
      </div>
    </section>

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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Search, ArrowDown, ShoppingBag, Star, Location, User, SwitchButton, ArrowRight, Box, Warning, Service, Star as FireIcon, ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getHotProducts } from '@/api/product'
import { getCartList } from '@/api/cart'
import ProductImage from '@/components/ProductImage.vue'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()

const hotProducts = ref([])
const keyword = ref('')
const cartCount = ref(0)
const unreadMessageCount = ref(0)
const showLoginDialog = ref(false)

const totalProducts = computed(() => hotProducts.value.length)
const totalSales = computed(() => {
  return hotProducts.value.reduce((sum, p) => sum + (p.sales || 0), 0)
})

const loadHotProducts = async () => {
  try {
    const res = await getHotProducts({ limit: 8 })
    hotProducts.value = res.data || []
  } catch (error) {
    console.error('Failed to load hot products:', error)
  }
}

const loadCartCount = async () => {
  try {
    const res = await getCartList()
    cartCount.value = res.data.length
  } catch (e) {
    console.error(e)
  }
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

const handleSearch = () => {
  if (keyword.value.trim()) {
    router.push({ path: '/products', query: { keyword: keyword.value } })
  }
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

onMounted(async () => {
  await loadHotProducts()
  if (userStore.token) {
    await loadCartCount()
    await loadUnreadMessageCount()
  }
})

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

const goToMessages = () => {
  router.push('/messages')
}
</script>

<style scoped>
.hot-products-page {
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

.nav-menu {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-item {
  position: relative;
  padding: 10px 20px;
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

.avatar-trigger {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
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

.auth-buttons {
  display: flex;
  align-items: center;
  gap: 10px;
}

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
  background: transparent;
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
}

.btn-outline:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
  border-color: var(--color-border-hover);
}

.btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  font-weight: 600;
}

.btn-primary:hover {
  background: var(--color-accent-hover);
  box-shadow: 0 4px 20px rgba(255, 255, 255, 0.2);
}

/* Hero Section */
.hero-section {
  position: relative;
  padding: 140px 24px 80px;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.hero-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 60%;
  height: 60%;
  background: radial-gradient(ellipse, rgba(102, 126, 234, 0.08) 0%, transparent 70%);
  pointer-events: none;
}

.hero-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 800px;
  margin: 0 auto;
}

.section-title-wrapper {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  justify-content: center;
  margin-bottom: 16px;
}

.section-number {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-muted);
  letter-spacing: 1px;
  padding-top: 4px;
}

.hero-title {
  font-size: 48px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  letter-spacing: -0.5px;
}

.hero-subtitle {
  font-size: 16px;
  color: var(--color-text-tertiary);
  margin: 0 0 40px 0;
}

.hero-stats {
  display: inline-flex;
  align-items: center;
  gap: 40px;
  padding: 24px 48px;
  border-radius: var(--radius-xl);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: var(--color-border);
}

/* Products Section */
.products-section {
  padding: 60px 24px 80px;
}

.products-showcase {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  grid-template-rows: repeat(2, auto);
  gap: 24px;
}

.product-card {
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.product-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
}

.product-card-0 {
  grid-column: span 2;
  grid-row: span 2;
}

.product-card-0 .product-image-wrapper {
  aspect-ratio: 1;
}

.product-card-0 .product-name {
  font-size: 22px;
}

.product-card-0 .product-price {
  font-size: 28px;
}

.product-card-0 .product-rank {
  width: 48px;
  height: 48px;
  font-size: 20px;
}

.product-card-0 .rank-number {
  font-size: 24px;
}

.product-image-container {
  position: relative;
  overflow: hidden;
}

.product-image-wrapper {
  aspect-ratio: 1;
  overflow: hidden;
  background: var(--color-bg-tertiary);
}

.product-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.6) 0%, rgba(0, 0, 0, 0) 50%);
  opacity: 0;
  transition: opacity 0.3s ease;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 20px;
}

.product-card:hover .product-overlay {
  opacity: 1;
}

.overlay-content {
  transform: translateY(20px);
  transition: transform 0.3s ease;
}

.product-card:hover .overlay-content {
  transform: translateY(0);
}

.view-detail {
  display: inline-block;
  padding: 10px 24px;
  background: rgba(255, 255, 255, 0.95);
  color: #1a1a1a;
  border-radius: 30px;
  font-size: 13px;
  font-weight: 600;
  backdrop-filter: blur(10px);
  cursor: pointer;
}

.product-rank {
  position: absolute;
  top: 12px;
  right: 12px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  font-weight: 700;
  font-size: 14px;
}

.product-card-0 .product-rank {
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  color: #fff;
  box-shadow: 0 4px 15px rgba(255, 215, 0, 0.4);
}

.product-card-1 .product-rank {
  background: linear-gradient(135deg, #c0c0c0, #808080);
  color: #fff;
  box-shadow: 0 4px 15px rgba(192, 192, 192, 0.4);
}

.product-card-2 .product-rank {
  background: linear-gradient(135deg, #cd7f32, #8b4513);
  color: #fff;
  box-shadow: 0 4px 15px rgba(205, 127, 50, 0.4);
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-slow);
}

.product-card:hover .product-image {
  transform: scale(1.08);
}

.product-badges {
  position: absolute;
  top: 12px;
  left: 12px;
  display: flex;
  gap: 8px;
}

.badge {
  padding: 6px 12px;
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border-radius: var(--radius-sm);
  backdrop-filter: blur(10px);
}

.badge-hot {
  background: rgba(248, 113, 113, 0.15);
  color: #f87171;
  border: 1px solid rgba(248, 113, 113, 0.2);
}

.badge-new {
  background: rgba(74, 222, 128, 0.15);
  color: #4ade80;
  border: 1px solid rgba(74, 222, 128, 0.2);
}

.product-info {
  padding: 20px;
}

.product-brand-tag {
  display: inline-block;
  padding: 4px 12px;
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 1px;
  color: var(--color-text-tertiary);
  background: var(--color-bg-tertiary);
  border-radius: 20px;
  margin-bottom: 12px;
}

.product-name {
  font-size: 15px;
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
  margin-top: 12px;
}

.price-wrapper {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.product-price {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.product-original {
  font-size: 14px;
  color: var(--color-text-muted);
  text-decoration: line-through;
}

.product-sales {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.product-sales .el-icon {
  font-size: 14px;
  color: #f59e0b;
}

.sales-icon {
  display: none;
}

/* Empty State */
.empty-state {
  text-align: center;
  padding: 80px 0;
}

.empty-icon {
  font-size: 64px;
  color: var(--color-text-tertiary);
  margin-bottom: 24px;
}

.empty-state h3 {
  font-size: 24px;
  color: var(--color-text-primary);
  margin: 0 0 12px 0;
}

.empty-state p {
  color: var(--color-text-tertiary);
  margin: 0;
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
  .products-showcase {
    grid-template-columns: repeat(3, 1fr);
  }
  
  .product-card-0 {
    grid-column: span 2;
    grid-row: span 1;
  }
}

@media (max-width: 992px) {
  .header {
    left: 16px;
    right: 16px;
  }
  
  .nav-menu {
    display: none;
  }
  
  .hero-title {
    font-size: 36px;
  }
  
  .hero-stats {
    flex-direction: column;
    gap: 20px;
    padding: 24px;
  }
  
  .stat-divider {
    width: 60px;
    height: 1px;
  }
  
  .products-showcase {
    grid-template-columns: repeat(2, 1fr);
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
  
  .search-box {
    display: none;
  }
  
  .hero-section {
    padding: 120px 12px 60px;
  }
  
  .hero-title {
    font-size: 28px;
  }
  
  .products-section {
    padding: 40px 12px 60px;
  }
  
  .products-showcase {
    grid-template-columns: 1fr;
  }
  
  .product-card-0 {
    grid-column: span 1;
  }
  
  .footer-content {
    flex-direction: column;
    gap: 32px;
  }
  
  .footer-links {
    flex-wrap: wrap;
  }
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
</style>
