<template>
  <div class="products-page">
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
            <el-dropdown trigger="hover" placement="bottom-end">
              <div class="user-info glass">
                <el-badge :value="unreadMessageCount" :hidden="unreadMessageCount === 0" :max="99">
                  <el-avatar :size="32" :src="userStore.userInfo.avatar" />
                </el-badge>
                <span class="username">{{ userStore.userInfo.nickname || userStore.userInfo.username || '用户' }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu class="glass-dropdown-menu">
                  <el-dropdown-item @click="goToMessages">
                    <el-badge :value="unreadMessageCount" :hidden="unreadMessageCount === 0" :max="99">
                      <span><el-icon><ChatDotRound /></el-icon>我的消息</span>
                    </el-badge>
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/orders')">
                    <el-icon><ShoppingBag /></el-icon>我的订单
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/after-sales')">
                    <el-icon><Service /></el-icon>售后服务
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/favorite')">
                    <el-icon><Star /></el-icon>我的收藏
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/address')">
                    <el-icon><Location /></el-icon>地址管理
                  </el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/profile')">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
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
      <div class="container main-content">
        <!-- Sidebar -->
        <aside class="filter-sidebar glass-card">
          <div class="filter-section">
            <div class="filter-title">
              <el-icon><Grid /></el-icon>
              商品分类
            </div>
            <div class="category-list">
              <div v-if="categories.length === 0" class="loading-text">
                加载中...
              </div>
              <div 
                v-for="category in categories" 
                :key="category.id"
                class="category-block"
                @mouseenter="handleMouseEnter(category)"
                @mouseleave="handleMouseLeave"
              >
                <div 
                  class="category-main"
                  :class="{ 'active': categoryId1 === category.id && !categoryId2 }"
                  @click="handleCategoryClick(category)"
                >
                  <span class="category-text">{{ category.name }}</span>
                  <span v-if="category.children && category.children.length > 0" class="category-badge">
                    {{ category.children.length }}
                  </span>
                </div>
                <div 
                  v-if="category.children && category.children.length > 0" 
                  class="subcategory-grid"
                  :class="{ 'expanded': expandedCategories.includes(category.id) }"
                >
                  <div>
                    <div class="subcategory-tags">
                      <div 
                        v-for="subcategory in category.children" 
                        :key="subcategory.id"
                        class="subcategory-tag"
                        :class="{ 'active': categoryId2 === subcategory.id }"
                        @click.stop="handleSubcategoryClick(subcategory)"
                      >
                        {{ subcategory.name }}
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="filter-section hot-products-section">
            <div class="filter-title">热门商品</div>
            <div class="hot-products-list">
              <div 
                v-for="product in hotProducts" 
                :key="product.id"
                class="hot-product-item"
                @click="goToDetail(product.id)"
              >
                <div class="hot-product-image">
                  <ProductImage :src="product.mainImage" :alt="product.name" />
                </div>
                <div class="hot-product-info">
                  <div class="hot-product-name">{{ product.name }}</div>
                  <div class="hot-product-price">¥{{ product.price }}</div>
                </div>
              </div>
            </div>
          </div>
        </aside>

        <!-- Product List -->
        <div class="product-list-section">
          <div class="filter-bar glass">
            <div class="search-wrapper">
              <el-icon class="search-icon"><Search /></el-icon>
              <input 
                v-model="keyword" 
                type="text" 
                placeholder="搜索商品" 
                @keyup.enter="handleSearch"
              />
              <button class="search-btn" @click="handleSearch">搜索</button>
            </div>
            
            <el-select v-model="sortBy" placeholder="排序" @change="loadProducts" class="sort-select">
              <el-option label="默认" value="" />
              <el-option label="销量优先" value="sales" />
              <el-option label="价格从低到高" value="price_asc" />
              <el-option label="价格从高到低" value="price_desc" />
            </el-select>
          </div>

          <div class="products-grid" v-if="productList.length > 0">
            <div
              v-for="product in productList"
              :key="product.id"
              class="product-card glass-card"
              @click="goToDetail(product.id)"
            >
              <div class="product-image-wrapper">
                <ProductImage :src="product.mainImage" :alt="product.name" />
                <div class="product-overlay">
                  <span class="view-detail-btn">查看详情</span>
                </div>
              </div>
              <div class="product-info">
                <h3 class="product-name">{{ product.name }}</h3>
                <div class="product-description" v-if="product.description">{{ product.description }}</div>
                <div class="product-footer">
                  <span class="product-price">¥{{ product.price }}</span>
                  <span class="product-sales">
                    <el-icon><TrendCharts /></el-icon>
                    {{ product.sales || 0 }}
                  </span>
                </div>
              </div>
            </div>
          </div>

          <div class="empty-state glass-card" v-else-if="!loading">
            <div class="empty-icon">
              <el-icon><Search /></el-icon>
            </div>
            <h3>暂无商品</h3>
            <p v-if="keyword">未找到"{{ keyword }}"相关商品</p>
            <p v-else>该分类下暂无商品</p>
            <button class="btn btn-outline" @click="resetFilters" v-if="keyword || categoryId1">清除筛选</button>
          </div>

          <div class="loading-state" v-if="loading">
            <div class="skeleton-grid">
              <div class="skeleton-card" v-for="i in 12" :key="i">
                <div class="skeleton-image"></div>
                <div class="skeleton-info">
                  <div class="skeleton-title"></div>
                  <div class="skeleton-price"></div>
                </div>
              </div>
            </div>
          </div>

          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[12, 24, 48]"
            layout="total, sizes, prev, pager, next"
            @current-change="loadProducts"
            @size-change="loadProducts"
            class="pagination"
          />
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ShoppingCart, Search, ArrowDown, ShoppingBag, Star, Location, User, SwitchButton, ArrowRight, Warning, Service, TrendCharts, Grid, ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getTreeCategories } from '@/api/category'
import { getProductList, getHotProducts } from '@/api/product'
import { getCartList } from '@/api/cart'
import { getOrderList } from '@/api/order'
import ProductImage from '@/components/ProductImage.vue'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const categories = ref([])
const productList = ref([])
const hotProducts = ref([])
const keyword = ref('')
const sortBy = ref('')
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)
const categoryId1 = ref(null)
const categoryId2 = ref(null)
const expandedCategories = ref([])
const cartCount = ref(0)
const pendingShipCount = ref(0)
const unreadMessageCount = ref(0)
const showLoginDialog = ref(false)
const loading = ref(false)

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
  console.log('开始加载页面...')
  console.log('localStorage 中的 token:', localStorage.getItem('token'))
  console.log('localStorage 中的 userInfo:', localStorage.getItem('userInfo'))

  await loadCategories()
  await loadHotProducts()
  categoryId1.value = route.query.categoryId1 ? parseInt(route.query.categoryId1) : null
  categoryId2.value = route.query.categoryId2 ? parseInt(route.query.categoryId2) : null
  if (route.query.keyword) {
    keyword.value = route.query.keyword
  }
  if (route.query.sortBy) {
    sortBy.value = route.query.sortBy
  }
  await loadProducts()
  if (categoryId1.value) {
    expandedCategories.value.push(categoryId1.value)
  }
  
  console.log('检查用户登录状态:', userStore.isLoggedIn())
  console.log('用户令牌:', userStore.token)
  if (userStore.isLoggedIn()) {
    console.log('用户已登录，加载购物车和订单数量...')
    console.log('开始调用 loadCartCount()')
    await loadCartCount()
    console.log('开始调用 loadPendingShipCount()')
    await loadPendingShipCount()
    console.log('loadPendingShipCount() 调用完成')
    await loadUnreadMessageCount()
  } else {
    console.log('用户未登录，跳过加载购物车和订单数量...')
  }
})

const loadCategories = async () => {
  try {
    console.log('开始加载分类...')
    const res = await getTreeCategories()
    console.log('分类API响应:', res)
    categories.value = res.data || []
    console.log('最终分类数据:', categories.value)
  } catch (e) {
    console.error('加载分类失败:', e)
    console.error('错误详情:', e.response)
    categories.value = []
  }
}

const loadHotProducts = async () => {
  try {
    const res = await getHotProducts({ limit: 5 })
    hotProducts.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const loadProducts = async () => {
  loading.value = true
  try {
    const res = await getProductList({
      page: pageNum.value,
      size: pageSize.value,
      categoryId1: categoryId1.value,
      categoryId2: categoryId2.value,
      keyword: keyword.value,
      sortBy: sortBy.value
    })
    productList.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  keyword.value = ''
  categoryId1.value = null
  categoryId2.value = null
  sortBy.value = ''
  pageNum.value = 1
  router.push({ path: '/products' })
  loadProducts()
}

const loadCartCount = async () => {
  try {
    const res = await getCartList()
    cartCount.value = res.data.length
  } catch (e) {
    console.error(e)
  }
}

const loadPendingShipCount = async () => {
  console.log('开始加载待发货订单数量...')
  try {
    console.log('调用 getOrderList 之前')
    const res = await getOrderList({ status: 'CONFIRMED' })
    console.log('调用 getOrderList 之后，响应:', res)
    if (res && res.code === 200 && res.data) {
      console.log('响应数据:', res.data)
      console.log('待发货订单数量:', res.data.total)
      pendingShipCount.value = res.data.total
      console.log('设置 pendingShipCount 为:', pendingShipCount.value)
      console.log('pendingShipCount.value > 0:', pendingShipCount.value > 0)
    } else {
      console.error('响应格式不正确:', res)
    }
  } catch (e) {
    console.error('加载待发货订单数量失败:', e)
    if (e.response) {
      console.error('错误响应:', e.response)
      console.error('错误状态码:', e.response.status)
      console.error('错误消息:', e.response.data?.message)
    } else if (e.message) {
      console.error('错误消息:', e.message)
    }
  }
}

const handleCategoryClick = (category) => {
  categoryId1.value = category.id
  categoryId2.value = null
  pageNum.value = 1
  loadProducts()
}

const handleMouseEnter = (category) => {
  if (category.children && category.children.length > 0) {
    expandedCategories.value = [category.id]
  }
}

const handleMouseLeave = () => {
  expandedCategories.value = []
}

const toggleCategory = (category) => {
  if (expandedCategories.value.includes(category.id)) {
    expandedCategories.value = []
  } else {
    expandedCategories.value = [category.id]
  }
}

const handleSubcategoryClick = (subcategory) => {
  categoryId2.value = subcategory.id
  categoryId1.value = subcategory.parentId
  pageNum.value = 1
  loadProducts()
}

const handleSearch = () => {
  pageNum.value = 1
  router.push({
    path: '/products',
    query: {
      keyword: keyword.value,
      categoryId1: categoryId1.value || undefined,
      categoryId2: categoryId2.value || undefined,
      sortBy: sortBy.value || undefined
    }
  })
  loadProducts()
}

const goToDetail = (id) => {
  sessionStorage.setItem('products_categoryId1', categoryId1.value || '')
  sessionStorage.setItem('products_categoryId2', categoryId2.value || '')
  sessionStorage.setItem('products_keyword', keyword.value || '')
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

const goToHotProducts = () => {
  router.push({ 
    path: '/products', 
    query: { 
      sortBy: 'sales',
      keyword: ''
    } 
  })
}

watch(
  () => route.query,
  (newQuery) => {
    if (newQuery.categoryId1) {
      categoryId1.value = parseInt(newQuery.categoryId1)
      expandedCategories.value = [categoryId1.value]
    } else {
      categoryId1.value = null
      expandedCategories.value = []
    }
    if (newQuery.categoryId2) {
      categoryId2.value = parseInt(newQuery.categoryId2)
    } else {
      categoryId2.value = null
    }
    if (newQuery.keyword) {
      keyword.value = newQuery.keyword
    } else {
      keyword.value = ''
    }
    if (newQuery.sortBy) {
      sortBy.value = newQuery.sortBy
    } else {
      sortBy.value = ''
    }
    pageNum.value = 1
    loadProducts()
  },
  { deep: true }
)
</script>

<style scoped>
.products-page {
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

.order-text {
  margin-right: 8px;
}

.order-badge {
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
  margin-left: 4px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px 6px 6px;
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

.username {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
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

/* Main */
.main {
  padding-top: 120px;
  padding-bottom: 60px;
}

.main-content {
  display: flex;
  gap: 24px;
}

/* Sidebar */
.filter-sidebar {
  width: 280px;
  flex-shrink: 0;
  height: fit-content;
  position: sticky;
  top: 96px;
  padding: 24px;
}

.filter-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid var(--color-primary-light);
}

.filter-section {
  margin-bottom: 32px;
}

.filter-section:last-child {
  margin-bottom: 0;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.loading-text {
  padding: 20px 16px;
  color: var(--color-text-tertiary);
  text-align: center;
}

.category-block {
  background: var(--color-bg-glass);
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: all var(--transition-base);
}

.category-block:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.category-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  cursor: pointer;
  transition: all var(--transition-base);
}

.category-text {
  font-size: 15px;
  font-weight: 500;
  color: var(--color-text-secondary);
  transition: color var(--transition-fast);
}

.category-badge {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  color: white;
  font-size: 11px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 12px;
  min-width: 20px;
  text-align: center;
  transition: all var(--transition-fast);
}

.category-main:hover .category-text {
  color: var(--color-primary);
}

.category-main.active {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
}

.category-main.active .category-text {
  color: white;
}

.category-main.active .category-badge {
  background: rgba(255, 255, 255, 0.3);
}

.subcategory-grid {
  display: grid;
  grid-template-rows: 0fr;
  transition: grid-template-rows var(--transition-slow);
  overflow: hidden;
}

.subcategory-grid.expanded {
  grid-template-rows: 1fr;
}

.subcategory-grid > div {
  overflow: hidden;
}

.subcategory-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  padding: 0 12px 12px;
  opacity: 0;
  transform: translateY(-8px);
  transition: all var(--transition-base);
}

.subcategory-grid.expanded .subcategory-tags {
  opacity: 1;
  transform: translateY(0);
}

.subcategory-tag {
  padding: 8px 16px;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 400;
  color: #6b7280;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
}

.subcategory-tag:hover {
  background: white;
  border-color: #4f46e5;
  color: #4f46e5;
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(79, 70, 229, 0.15);
}

.subcategory-tag.active {
  background: white;
  border-color: #4f46e5;
  color: #4f46e5;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.2);
}

.simple-category-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.simple-category-item {
  padding: 12px 16px;
  background: var(--color-bg-glass);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  font-size: 14px;
  color: var(--color-text-secondary);
  text-align: center;
}

.simple-category-item:hover {
  background: var(--color-bg-glass-hover);
  color: var(--color-text-primary);
}

.simple-category-item.active {
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-dark));
  color: white;
  font-weight: 500;
}

/* Hot Products Section */
.hot-products-section {
  border-top: 1px solid var(--color-border);
  padding-top: 24px;
}

.hot-products-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.hot-product-item {
  display: flex;
  gap: 12px;
  padding: 10px;
  background: var(--color-bg-glass);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.hot-product-item:hover {
  background: var(--color-bg-glass-hover);
  transform: translateX(4px);
}

.hot-product-image {
  width: 60px;
  height: 60px;
  border-radius: var(--radius-sm);
  overflow: hidden;
  flex-shrink: 0;
  background: var(--color-bg-tertiary);
}

.hot-product-image :deep(.product-image) {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.hot-product-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 4px;
}

.hot-product-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color var(--transition-fast);
}

.hot-product-item:hover .hot-product-name {
  color: var(--color-text-primary);
}

.hot-product-price {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

/* Product List */
.product-list-section {
  flex: 1;
  min-width: 0;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 16px 20px;
  border-radius: var(--radius-lg);
}

.search-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  max-width: 400px;
}

.search-wrapper .search-icon {
  color: var(--color-text-tertiary);
  font-size: 16px;
}

.search-wrapper input {
  flex: 1;
  background: transparent;
  border: none;
  outline: none;
  font-size: 14px;
  color: var(--color-text-primary);
}

.search-wrapper input::placeholder {
  color: var(--color-text-tertiary);
}

.search-btn {
  padding: 8px 20px;
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  border: none;
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.search-btn:hover {
  background: var(--color-accent-hover);
}

.sort-select {
  width: 160px;
}

/* Products Grid */
.products-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  margin-bottom: 40px;
}

.product-card {
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);
}

.product-image-wrapper {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
  background: var(--color-bg-tertiary);
}

.product-image-wrapper :deep(.product-image) {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.product-card:hover .product-image-wrapper :deep(.product-image) {
  transform: scale(1.08);
}

.product-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.product-card:hover .product-overlay {
  opacity: 1;
}

.view-detail-btn {
  padding: 10px 24px;
  background: rgba(255, 255, 255, 0.95);
  color: var(--color-text-primary);
  border-radius: 30px;
  font-size: 13px;
  font-weight: 600;
  backdrop-filter: blur(10px);
  transform: translateY(10px);
  transition: transform 0.3s ease;
}

.product-card:hover .view-detail-btn {
  transform: translateY(0);
}

.product-info {
  padding: 16px 20px;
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

.product-description {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.product-price {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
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
}

/* Empty State */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 40px;
  text-align: center;
}

.empty-icon {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-glass);
  border-radius: 50%;
  margin-bottom: 24px;
}

.empty-icon .el-icon {
  font-size: 36px;
  color: var(--color-text-tertiary);
}

.empty-state h3 {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.empty-state p {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0 0 24px 0;
}

/* Loading Skeleton */
.loading-state {
  width: 100%;
}

.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}

.skeleton-card {
  background: var(--color-bg-glass);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.skeleton-image {
  aspect-ratio: 1;
  background: linear-gradient(90deg, var(--color-bg-tertiary) 25%, var(--color-bg-secondary) 50%, var(--color-bg-tertiary) 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-info {
  padding: 16px 20px;
}

.skeleton-title {
  height: 20px;
  background: linear-gradient(90deg, var(--color-bg-tertiary) 25%, var(--color-bg-secondary) 50%, var(--color-bg-tertiary) 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
  margin-bottom: 12px;
  width: 80%;
}

.skeleton-price {
  height: 24px;
  background: linear-gradient(90deg, var(--color-bg-tertiary) 25%, var(--color-bg-secondary) 50%, var(--color-bg-tertiary) 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 4px;
  width: 40%;
}

@keyframes shimmer {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

/* Pagination */
.pagination {
  justify-content: center;
  margin-top: 40px;
}

/* Responsive */
@media (max-width: 1200px) {
  .products-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .skeleton-grid {
    grid-template-columns: repeat(2, 1fr);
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

  .filter-sidebar {
    display: none;
  }

  .products-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .skeleton-grid {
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

  .filter-bar {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .search-wrapper {
    max-width: none;
  }

  .sort-select {
    width: 100%;
  }

  .products-grid {
    grid-template-columns: 1fr;
  }

  .skeleton-grid {
    grid-template-columns: 1fr;
  }
}
</style>
