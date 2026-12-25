<template>
  <div class="stores-page">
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
              placeholder="搜索店铺"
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

    <main class="main">
      <div class="container">
        <div class="page-hero glass-card">
          <div class="hero-bg-pattern"></div>
          <div class="hero-content">
            <div class="hero-left">
              <div class="hero-badge">
                <el-icon><Shop /></el-icon>
                <span>品牌店铺</span>
              </div>
              <h1 class="hero-title">探索潮流品牌</h1>
              <p class="hero-desc">汇聚顶级设计师玩具品牌，发现独家限定商品</p>
              <div class="hero-stats">
                <div class="stat-box">
                  <span class="stat-number">{{ total }}</span>
                  <span class="stat-text">优质店铺</span>
                </div>
                <div class="stat-divider"></div>
                <div class="stat-box">
                  <span class="stat-number">{{ totalProducts }}</span>
                  <span class="stat-text">精选商品</span>
                </div>
              </div>
            </div>
            <div class="hero-right">
              <div class="floating-cards">
                <div class="float-card float-card-1">
                  <el-icon><Shop /></el-icon>
                </div>
                <div class="float-card float-card-2">
                  <el-icon><Goods /></el-icon>
                </div>
                <div class="float-card float-card-3">
                  <el-icon><Star /></el-icon>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="section-header">
          <div class="section-title-wrapper">
            <span class="section-number">01</span>
            <h2 class="section-title">热门店铺</h2>
          </div>
          <div class="toolbar">
            <div class="search-wrapper glass">
              <el-icon class="search-icon"><Search /></el-icon>
              <input
                v-model="keyword"
                type="text"
                placeholder="搜索店铺..."
                @keyup.enter="handleSearch"
              />
            </div>
            <el-select v-model="sortBy" placeholder="排序" @change="loadSellers" class="sort-select">
              <el-option label="默认排序" value="" />
              <el-option label="最新入驻" value="newest" />
            </el-select>
          </div>
        </div>

        <div class="category-tabs" v-if="brands.length > 0">
          <span
            :class="['category-tab', selectedBrand === '' ? 'active' : '']"
            @click="filterByBrand('')"
          >全部品牌</span>
          <span
            v-for="brand in brands"
            :key="brand"
            :class="['category-tab', selectedBrand === brand ? 'active' : '']"
            @click="filterByBrand(brand)"
          >{{ brand }}</span>
        </div>

        <div v-if="loading" class="loading-container">
          <div class="loading-spinner"></div>
          <span>加载中...</span>
        </div>

        <div v-else class="stores-grid">
          <div
            v-for="seller in sellers"
            :key="seller.id"
            class="store-card glass-card"
            @click="goToStore(seller.id)"
          >
            <div class="store-card-inner">
              <div class="store-header">
                <div class="store-logo">
                  <img v-if="seller.logo" :src="seller.logo" :alt="seller.sellerName" />
                  <span v-else class="logo-placeholder">🏪</span>
                </div>
                <div class="store-info">
                  <h3 class="store-name">{{ seller.sellerName }}</h3>
                  <span class="brand-tag">{{ seller.brandName }}</span>
                </div>
                <div class="store-status" v-if="seller.status === 1">
                  <span class="status-dot"></span>
                  <span class="status-text">营业中</span>
                </div>
              </div>

              <p class="store-desc" v-if="seller.description">{{ seller.description }}</p>

              <div class="store-products">
                <div class="products-label">
                  <span>热门商品</span>
                  <span class="more-link">
                    查看全部
                    <el-icon class="more-icon"><ArrowRight /></el-icon>
                  </span>
                </div>
                <div class="products-showcase">
                  <div
                    v-for="(product, index) in seller.products"
                    :key="product.id"
                    class="product-thumb"
                    @click.stop="goToProduct(product.id)"
                  >
                    <img :src="product.image" :alt="product.name" />
                    <div class="product-overlay">
                      <span class="price">¥{{ product.price }}</span>
                    </div>
                  </div>
                  <div v-if="!seller.products || seller.products.length === 0" class="no-products">
                    <el-icon><Goods /></el-icon>
                    <span>暂无商品</span>
                  </div>
                </div>
              </div>

              <div class="store-actions">
                <el-button type="primary" @click.stop="goToStore(seller.id)">
                  <el-icon><Shop /></el-icon>
                  进入店铺
                </el-button>
              </div>
            </div>
          </div>

          <div v-if="sellers.length === 0" class="empty-state glass-card">
            <div class="empty-icon">
              <el-icon><Goods /></el-icon>
            </div>
            <h3>暂无店铺</h3>
            <p v-if="keyword">未找到"{{ keyword }}"相关店铺</p>
            <p v-else>暂无入驻商家</p>
          </div>
        </div>

        <div class="pagination-wrapper" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[8, 12, 16]"
            layout="total, prev, pager, next"
            @current-change="loadSellers"
            @size-change="loadSellers"
          />
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ShoppingCart, Search, ArrowDown, ShoppingBag, Star, Location, User, SwitchButton, Service, ArrowRight, Shop, Goods, ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getSellers, getSellerProducts } from '@/api/seller'
import { getCartList } from '@/api/cart'
import { getOrderList } from '@/api/order'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()

const sellers = ref([])
const keyword = ref('')
const sortBy = ref('')
const pageNum = ref(1)
const pageSize = ref(8)
const total = ref(0)
const totalProducts = ref(0)
const cartCount = ref(0)
const pendingShipCount = ref(0)
const unreadMessageCount = ref(0)
const loading = ref(false)
const brands = ref([])
const selectedBrand = ref('')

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

onMounted(async () => {
  loadSellers()
  loadCart()
  loadOrderCounts()
  if (userStore.token) {
    await loadUnreadMessageCount()
  }
})

const loadSellers = async () => {
  loading.value = true
  try {
    const res = await getSellers({
      page: pageNum.value,
      size: pageSize.value,
      keyword: keyword.value
    })

    let records = res.data.records || []
    total.value = res.data.total || 0

    if (selectedBrand.value) {
      records = records.filter(s => s.brandName === selectedBrand.value)
    }

    const uniqueBrands = [...new Set(records.map(s => s.brandName).filter(Boolean))]
    brands.value = uniqueBrands

    for (const seller of records) {
      try {
        const productRes = await getSellerProducts(seller.id, { page: 1, size: 4 })
        seller.products = productRes.data.records || []
      } catch (e) {
        seller.products = []
      }
    }

    totalProducts.value = records.reduce((sum, s) => sum + (s.products?.length || 0), 0)
    sellers.value = records
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadCart = async () => {
  if (!userStore.isLoggedIn()) return
  try {
    const res = await getCartList()
    cartCount.value = res.data.length || 0
  } catch (e) {
    console.error(e)
  }
}

const loadOrderCounts = async () => {
  if (!userStore.isLoggedIn()) return
  try {
    const res = await getOrderList({ status: 'shipped', page: 1, size: 1 })
    pendingShipCount.value = res.data.total || 0
  } catch (e) {
    console.error(e)
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadSellers()
}

const filterByBrand = (brand) => {
  selectedBrand.value = brand
  pageNum.value = 1
  loadSellers()
}

const goToStore = (id) => {
  router.push(`/store/${id}`)
}

const goToProduct = (id) => {
  router.push(`/product/${id}`)
}

const handleCartClick = () => {
  if (!userStore.isLoggedIn()) {
    router.push('/login')
    return
  }
  router.push('/cart')
}

const handleLogout = () => {
  userStore.logout()
  router.push('/')
}
</script>

<style scoped>
.stores-page {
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
  border: 1px solid var(--color-border);
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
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
  width: calc(100% - 40px);
}

.nav-item.active {
  font-weight: 600;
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

.search-icon {
  color: var(--color-text-tertiary);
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
  gap: 12px;
}

.btn {
  padding: 10px 20px;
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 500;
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
  border: 1px solid var(--color-border);
  box-shadow: var(--shadow-sm);
}

.btn-outline:hover {
  background: rgba(255, 255, 255, 0.7);
  border-color: var(--color-border-hover);
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.btn-primary {
  background: var(--color-text-primary);
  border: 2px solid var(--color-text-primary);
  color: var(--color-bg-primary);
  font-weight: 600;
  box-shadow: var(--shadow-md);
  outline: none;
}

.btn-primary:hover {
  background: #333;
  border-color: #333;
  box-shadow: var(--shadow-lg);
  transform: translateY(-2px);
}

.main {
  padding-top: 100px;
  padding-bottom: 60px;
}

.page-hero {
  position: relative;
  margin-bottom: 40px;
  overflow: hidden;
}

.hero-bg-pattern {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    radial-gradient(circle at 20% 50%, rgba(var(--color-primary-rgb, 102, 126, 234), 0.03) 0%, transparent 50%),
    radial-gradient(circle at 80% 50%, rgba(var(--color-primary-rgb, 118, 75, 162), 0.03) 0%, transparent 50%);
  pointer-events: none;
}

.hero-content {
  position: relative;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 48px;
}

.hero-left {
  flex: 1;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-secondary);
  margin-bottom: 20px;
}

.hero-title {
  font-size: 42px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 12px;
  letter-spacing: -1px;
  line-height: 1.2;
}

.hero-desc {
  font-size: 16px;
  color: var(--color-text-tertiary);
  margin: 0 0 28px;
  max-width: 400px;
}

.hero-stats {
  display: flex;
  align-items: center;
  gap: 24px;
}

.stat-box {
  display: flex;
  flex-direction: column;
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1;
  margin-bottom: 4px;
}

.stat-text {
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.stat-divider {
  width: 1px;
  height: 36px;
  background: var(--color-border);
}

.hero-right {
  flex-shrink: 0;
  width: 200px;
  height: 160px;
  position: relative;
}

.floating-cards {
  position: relative;
  width: 100%;
  height: 100%;
}

.float-card {
  position: absolute;
  width: 64px;
  height: 64px;
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: var(--color-text-secondary);
  box-shadow: var(--shadow-glass);
}

.float-card-1 {
  top: 0;
  left: 20px;
  animation: float 6s ease-in-out infinite;
}

.float-card-2 {
  top: 50px;
  right: 20px;
  animation: float 6s ease-in-out infinite 2s;
}

.float-card-3 {
  bottom: 0;
  left: 60px;
  animation: float 6s ease-in-out infinite 4s;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-12px); }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 24px;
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
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.toolbar {
  display: flex;
  gap: 12px;
}

.search-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border-radius: var(--radius-md);
}

.search-wrapper input {
  border: none;
  background: transparent;
  outline: none;
  font-size: 14px;
  color: var(--color-text-primary);
  width: 160px;
}

.search-wrapper input::placeholder {
  color: var(--color-text-tertiary);
}

.sort-select {
  width: 130px;
}

.category-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 28px;
  flex-wrap: wrap;
  padding: 16px 20px;
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-glass);
}

.category-tab {
  padding: 8px 18px;
  border-radius: var(--radius-md);
  font-size: 13px;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
  background: transparent;
  border: 1px solid transparent;
}

.category-tab:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
  border-color: var(--color-border);
}

.category-tab.active {
  color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
  border-color: var(--color-border-hover);
  font-weight: 600;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
  gap: 16px;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid var(--color-border);
  border-top-color: var(--color-text-primary);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.stores-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
}

.store-card {
  cursor: pointer;
  transition: all 0.3s ease;
}

.store-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.store-card-inner {
  padding: 28px;
}

.store-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.store-logo {
  width: 72px;
  height: 72px;
  border-radius: var(--radius-lg);
  overflow: hidden;
  background: var(--color-bg-tertiary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1px solid var(--color-border);
  transition: transform 0.3s ease;
}

.store-card:hover .store-logo {
  transform: scale(1.05);
}

.store-logo img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.logo-placeholder {
  font-size: 32px;
}

.store-info {
  flex: 1;
  min-width: 0;
}

.store-name {
  font-size: 18px;
  font-weight: 700;
  margin: 0 0 8px;
  color: var(--color-text-primary);
}

.brand-tag {
  display: inline-block;
  padding: 4px 12px;
  background: var(--color-bg-glass);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  color: var(--color-text-secondary);
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 600;
  border: 1px solid var(--color-border);
}

.store-status {
  display: flex;
  align-items: center;
  gap: 6px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #4ade80;
  box-shadow: 0 0 8px rgba(74, 222, 128, 0.4);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.6; }
}

.status-text {
  font-size: 12px;
  color: #4ade80;
  font-weight: 500;
}

.store-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0 0 16px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.store-products {
  margin-bottom: 20px;
}

.products-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.more-link {
  display: flex;
  align-items: center;
  gap: 4px;
  color: var(--color-text-secondary);
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.more-link:hover {
  color: var(--color-text-primary);
}

.more-icon {
  transition: transform var(--transition-fast);
}

.more-link:hover .more-icon {
  transform: translateX(4px);
}

.products-showcase {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.product-thumb {
  position: relative;
  width: 100%;
  padding-top: 100%;
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
}

.product-thumb img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-base);
}

.product-thumb:hover img {
  transform: scale(1.08);
}

.product-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 8px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.product-thumb:hover .product-overlay {
  opacity: 1;
}

.product-overlay .price {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.no-products {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 30px;
  color: var(--color-text-muted);
  gap: 8px;
}

.no-products .el-icon {
  font-size: 28px;
}

.store-actions {
  display: flex;
  gap: 12px;
}

.store-actions .el-button {
  flex: 1;
  border-radius: var(--radius-md);
  font-weight: 500;
}

.empty-state {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px;
}

.empty-icon {
  font-size: 64px;
  color: var(--color-text-muted);
  margin-bottom: 16px;
}

.empty-state h3 {
  margin: 0 0 8px;
  font-size: 20px;
  color: var(--color-text-primary);
}

.empty-state p {
  margin: 0;
  color: var(--color-text-tertiary);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

@media (max-width: 1024px) {
  .stores-grid {
    grid-template-columns: 1fr;
  }

  .products-showcase {
    grid-template-columns: repeat(4, 1fr);
  }

  .hero-content {
    flex-direction: column;
    text-align: center;
    padding: 32px;
  }

  .hero-right {
    display: none;
  }

  .hero-desc {
    margin-left: auto;
    margin-right: auto;
  }

  .hero-stats {
    justify-content: center;
  }
}

@media (max-width: 768px) {
  .header {
    left: 12px;
    right: 12px;
  }

  .nav-menu {
    display: none;
  }

  .page-hero {
    margin-bottom: 24px;
  }

  .hero-content {
    padding: 24px;
  }

  .hero-title {
    font-size: 28px;
  }

  .hero-desc {
    font-size: 14px;
  }

  .hero-stats {
    gap: 16px;
  }

  .stat-number {
    font-size: 24px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .toolbar {
    width: 100%;
  }

  .search-wrapper {
    flex: 1;
  }

  .products-showcase {
    grid-template-columns: repeat(3, 1fr);
  }

  .category-tabs {
    overflow-x: auto;
    flex-wrap: nowrap;
    padding-bottom: 12px;
    -webkit-overflow-scrolling: touch;
  }

  .category-tab {
    white-space: nowrap;
    flex-shrink: 0;
  }
}
</style>
