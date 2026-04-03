<template>
  <div class="store-detail-page">
    <header class="header glass">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">Designer Toy Mall</span>
        </div>

        <button class="back-btn" @click="$router.push('/stores')">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </button>
      </div>
    </header>

    <main class="main">
      <div class="container">
        <div class="store-header-card glass-card">
          <div class="store-info-section">
            <div class="store-logo">
              <img v-if="seller.logo" :src="seller.logo" :alt="seller.sellerName" />
              <span v-else class="logo-placeholder">🏪</span>
            </div>
            <div class="store-details">
              <h1 class="store-name">{{ seller.sellerName }}</h1>
              <div class="store-badges">
                <span class="brand-badge">{{ seller.brandName }}</span>
                <span class="status-badge" v-if="seller.status === 1">
                  <span class="status-dot"></span>
                  营业中
                </span>
              </div>
              <p class="store-desc">{{ seller.description || '官方正品保障，优质服务' }}</p>
              <div class="store-contact" v-if="seller.contactPhone || seller.contactEmail">
                <span v-if="seller.contactPhone">
                  <el-icon><Phone /></el-icon>
                  {{ seller.contactPhone }}
                </span>
                <span v-if="seller.contactEmail">
                  <el-icon><Message /></el-icon>
                  {{ seller.contactEmail }}
                </span>
              </div>
            </div>
            <div class="store-stats">
              <div class="stat-item">
                <span class="stat-value">{{ total }}</span>
                <span class="stat-label">商品数量</span>
              </div>
            </div>
            <div class="store-actions">
              <el-button @click="$router.push('/stores')">
                <el-icon><Shop /></el-icon>
                更多店铺
              </el-button>
            </div>
          </div>
        </div>

        <div class="section-header">
          <div class="section-title-wrapper">
            <span class="section-number">01</span>
            <h2 class="section-title">店内商品</h2>
          </div>
          <div class="filter-bar">
            <span class="products-count">共 {{ total }} 件商品</span>
            <div class="filter-tabs">
              <span
                :class="['tab-item', sortType === 'default' ? 'active' : '']"
                @click="handleSort('default')"
              >默认</span>
              <span
                :class="['tab-item', sortType === 'sales' ? 'active' : '']"
                @click="handleSort('sales')"
              >销量</span>
              <span
                :class="['tab-item', sortType === 'price-asc' ? 'active' : '']"
                @click="handleSort('price-asc')"
              >价格 ↑</span>
              <span
                :class="['tab-item', sortType === 'price-desc' ? 'active' : '']"
                @click="handleSort('price-desc')"
              >价格 ↓</span>
            </div>
          </div>
        </div>

        <div v-if="loading" class="loading-container">
          <div class="loading-spinner"></div>
          <span>加载中...</span>
        </div>

        <div v-else class="products-grid">
          <div
            v-for="product in products"
            :key="product.id"
            class="product-card glass-card"
            @click="goToProduct(product.id)"
          >
            <div class="product-image-wrapper">
              <img :src="product.image" :alt="product.name" />
              <div class="product-badges" v-if="product.isHot || product.isNew">
                <span v-if="product.isHot" class="badge badge-hot">热销</span>
                <span v-if="product.isNew" class="badge badge-new">新品</span>
              </div>
            </div>
            <div class="product-info">
              <div class="product-name">{{ product.name }}</div>
              <div class="product-price">
                <span class="current-price">¥{{ product.price }}</span>
                <span v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
                  ¥{{ product.originalPrice }}
                </span>
              </div>
              <div class="product-meta">
                <span class="sales">销量 {{ product.salesCount || product.sales_count || 0 }}</span>
                <span class="stock">库存 {{ product.stock }}</span>
              </div>
            </div>
          </div>

          <div v-if="products.length === 0" class="empty-state glass-card">
            <div class="empty-icon">
              <el-icon><Goods /></el-icon>
            </div>
            <h3>暂无商品</h3>
            <p>该店铺暂无商品</p>
          </div>
        </div>

        <div class="pagination-wrapper" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[20, 40, 60]"
            layout="total, prev, pager, next"
            @current-change="loadProducts"
            @size-change="loadProducts"
          />
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ShoppingCart, Search, ArrowDown, ShoppingBag, Star, Location, User, SwitchButton, ChatDotRound, Service, ArrowLeft, Phone, Message, Shop, Goods } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getSellerById, getSellerProducts } from '@/api/seller'
import { getCartList } from '@/api/cart'
import { getOrderList } from '@/api/order'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const sellerId = route.params.id

const loading = ref(false)
const seller = ref({})
const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(20)
const sortType = ref('default')
const cartCount = ref(0)
const pendingShipCount = ref(0)
const keyword = ref('')

onMounted(async () => {
  loadSeller()
  loadProducts()
  loadCart()
  loadOrderCounts()
})

const loadSeller = async () => {
  try {
    const res = await getSellerById(sellerId)
    if (res.code === 200) {
      seller.value = res.data
    }
  } catch (e) {
    console.error(e)
  }
}

const loadProducts = async () => {
  loading.value = true
  try {
    const res = await getSellerProducts(sellerId, {
      page: pageNum.value,
      size: pageSize.value
    })
    let records = res.data.records || []
    total.value = res.data.total || 0

    if (sortType.value === 'sales') {
      records.sort((a, b) => (b.salesCount || b.sales_count || 0) - (a.salesCount || a.sales_count || 0))
    } else if (sortType.value === 'price-asc') {
      records.sort((a, b) => a.price - b.price)
    } else if (sortType.value === 'price-desc') {
      records.sort((a, b) => b.price - a.price)
    }

    products.value = records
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

const handleSort = (type) => {
  sortType.value = type
  loadProducts()
}

const handleSearch = () => {
  pageNum.value = 1
  loadProducts()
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
.store-detail-page {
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
  justify-content: space-between;
  align-items: center;
  height: 64px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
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
  gap: 6px;
  color: var(--color-text-secondary);
  font-weight: 500;
  transition: all var(--transition-fast);
  padding: 8px 16px;
  border-radius: var(--radius-md);
  background: transparent;
  border: none;
  cursor: pointer;
}

.back-btn:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
}

.main {
  padding-top: 100px;
  padding-bottom: 60px;
}

.store-header-card {
  margin-bottom: 32px;
}

.store-info-section {
  display: flex;
  align-items: flex-start;
  gap: 28px;
  padding: 32px;
}

.store-logo {
  width: 100px;
  height: 100px;
  border-radius: var(--radius-lg);
  overflow: hidden;
  background: var(--color-bg-tertiary);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1px solid var(--color-border);
}

.store-logo img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.logo-placeholder {
  font-size: 42px;
}

.store-details {
  flex: 1;
}

.store-name {
  font-size: 26px;
  font-weight: 700;
  margin: 0 0 12px;
  color: var(--color-text-primary);
}

.store-badges {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.brand-badge {
  display: inline-block;
  padding: 5px 14px;
  background: var(--color-bg-glass);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  color: var(--color-text-secondary);
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 600;
  border: 1px solid var(--color-border);
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 14px;
  background: rgba(74, 222, 128, 0.08);
  color: #4ade80;
  border: 1px solid rgba(74, 222, 128, 0.2);
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 600;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4ade80;
  box-shadow: 0 0 6px rgba(74, 222, 128, 0.5);
}

.store-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0 0 12px;
  line-height: 1.6;
}

.store-contact {
  display: flex;
  gap: 24px;
  font-size: 13px;
  color: var(--color-text-tertiary);
  flex-wrap: wrap;
}

.store-contact span {
  display: flex;
  align-items: center;
  gap: 6px;
}

.store-stats {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 32px;
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.store-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
  flex-shrink: 0;
}

.store-actions .el-button {
  border-radius: var(--radius-md);
  min-width: 140px;
  font-weight: 500;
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

.filter-bar {
  display: flex;
  align-items: center;
  gap: 20px;
}

.products-count {
  font-size: 14px;
  color: var(--color-text-tertiary);
}

.filter-tabs {
  display: flex;
  gap: 8px;
}

.tab-item {
  padding: 8px 16px;
  border-radius: var(--radius-md);
  cursor: pointer;
  font-size: 13px;
  color: var(--color-text-secondary);
  transition: all var(--transition-fast);
  border: 1px solid transparent;
}

.tab-item:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
  border-color: var(--color-border);
}

.tab-item.active {
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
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

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.product-card {
  cursor: pointer;
}

.product-image-wrapper {
  position: relative;
  width: 100%;
  padding-top: 100%;
  background: var(--color-bg-tertiary);
  overflow: hidden;
  border-radius: var(--radius-lg) var(--radius-lg) 0 0;
}

.product-image-wrapper img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-base);
}

.product-card:hover .product-image-wrapper img {
  transform: scale(1.05);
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
}

.badge-hot {
  background: rgba(248, 113, 113, 0.9);
  color: #fff;
}

.badge-new {
  background: rgba(74, 222, 128, 0.9);
  color: #fff;
}

.product-info {
  padding: 16px;
}

.product-name {
  font-size: 14px;
  color: var(--color-text-primary);
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
  height: 3em;
}

.product-price {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.current-price {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.original-price {
  font-size: 12px;
  color: var(--color-text-muted);
  text-decoration: line-through;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--color-text-tertiary);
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
  padding: 30px 0;
}

@media (max-width: 768px) {
  .header {
    left: 12px;
    right: 12px;
    padding: 0 16px;
  }

  .logo-subtitle {
    display: none;
  }

  .store-info-section {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .store-name {
    font-size: 22px;
  }

  .store-badges {
    justify-content: center;
  }

  .store-contact {
    justify-content: center;
  }

  .store-stats {
    width: 100%;
    flex-direction: row;
    justify-content: center;
    gap: 40px;
    padding: 16px;
  }

  .store-stats .stat-item {
    flex-direction: row;
    gap: 8px;
  }

  .store-stats .stat-value {
    font-size: 24px;
  }

  .store-actions {
    flex-direction: row;
    width: 100%;
  }

  .store-actions .el-button {
    flex: 1;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .filter-bar {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    width: 100%;
  }

  .products-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
}
</style>
