<template>
  <div class="seller-layout">
    <aside class="sidebar" role="navigation" aria-label="商家导航">
      <div class="sidebar-header">
        <div class="logo" @click="$router.push('/seller')" role="button" tabindex="0" aria-label="返回工作台">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">商家中心</span>
        </div>
      </div>

      <nav class="sidebar-nav">
        <div class="nav-section">
          <span class="nav-section-title">主菜单</span>
          <router-link
            v-for="item in menuItems"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ active: currentPath === item.path }"
            :aria-label="item.name"
            :aria-current="currentPath === item.path ? 'page' : 'false'"
          >
            <div class="nav-icon" aria-hidden="true">
              <el-icon :size="20"><component :is="item.icon" /></el-icon>
            </div>
            <span>{{ item.name }}</span>
          </router-link>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div class="user-card">
          <div class="user-avatar" aria-hidden="true">
            <el-icon><User /></el-icon>
          </div>
          <div class="user-info">
            <span class="user-name">{{ sellerInfo.nickname || sellerInfo.username || '商家' }}</span>
            <span class="user-role">{{ sellerInfo.brandName || '商家用户' }}</span>
          </div>
          <button 
            class="logout-btn" 
            @click="handleLogout"
            aria-label="退出登录"
            title="退出登录"
          >
            <el-icon><SwitchButton /></el-icon>
          </button>
        </div>
      </div>
    </aside>

    <main class="main-content">
      <header class="top-header" role="banner">
        <div class="header-left">
          <h1 class="page-title">{{ pageTitle }}</h1>
        </div>
        <div class="header-right">
          <div class="header-actions">
            <button class="action-btn" @click="refreshPage" aria-label="刷新页面" title="刷新页面">
              <el-icon><Refresh /></el-icon>
            </button>
            <button class="action-btn" @click="goToFrontend" aria-label="访问前台" title="访问前台">
              <el-icon><View /></el-icon>
              <span class="btn-text">访问前台</span>
            </button>
          </div>
          <div class="seller-badge" aria-label="商家身份">
            <el-icon><Shop /></el-icon>
            <span>商家</span>
          </div>
        </div>
      </header>

      <div class="content-wrapper" role="main">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  HomeFilled, ShoppingBag, Tickets, ShoppingCart, User, Shop,
  SwitchButton, Refresh, View, Star, ChatDotRound
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const sellerInfo = ref({})

const menuItems = [
  { path: '/seller', name: '工作台', icon: HomeFilled },
  { path: '/seller/products', name: '商品管理', icon: ShoppingBag },
  { path: '/seller/orders', name: '订单管理', icon: ShoppingCart },
  { path: '/seller/reviews', name: '评价管理', icon: Star },
  { path: '/seller/consultations', name: '顾客消息', icon: ChatDotRound },
  { path: '/seller/after-sales', name: '售后服务', icon: Tickets }
]

const currentPath = computed(() => route.path)

const pageTitle = computed(() => {
  const item = menuItems.find(m => m.path === currentPath.value)
  return item ? item.name : '商家中心'
})

onMounted(() => {
  const info = localStorage.getItem('sellerInfo')
  if (info) {
    sellerInfo.value = JSON.parse(info)
  }
})

const handleLogout = () => {
  localStorage.removeItem('sellerToken')
  localStorage.removeItem('sellerInfo')
  router.push('/seller/login')
}

const refreshPage = () => {
  window.location.reload()
}

const goToFrontend = () => {
  window.open('/', '_blank')
}
</script>

<style scoped>
.seller-layout {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg-primary);
}

.sidebar {
  width: 270px;
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 20px;
  left: 20px;
  bottom: 20px;
  background: var(--color-bg-glass);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-glass-lg);
  z-index: 100;
  overflow: hidden;
  transition: box-shadow var(--transition-base), background var(--transition-base);
}

.sidebar:hover {
  box-shadow: var(--shadow-glass-hover);
  background: var(--color-bg-glass-hover);
}

.sidebar-header {
  padding: 32px 24px 24px;
  border-bottom: 1px solid var(--color-border);
}

.logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  min-height: var(--touch-target-min);
  padding: 8px 0;
  transition: opacity var(--transition-fast);
}

.logo:hover {
  opacity: 0.85;
}

.logo:active {
  opacity: 0.7;
}

.logo-text {
  font-size: 34px;
  font-weight: 800;
  color: var(--color-text-primary);
  letter-spacing: -1px;
}

.logo-subtitle {
  font-size: 12px;
  color: var(--color-text-tertiary);
  letter-spacing: 2px;
  text-transform: uppercase;
  font-weight: 600;
}

.sidebar-nav {
  flex: 1;
  padding: 20px 16px;
  overflow-y: auto;
}

.nav-section {
  margin-bottom: 24px;
}

.nav-section-title {
  display: block;
  font-size: 11px;
  font-weight: 700;
  color: var(--color-text-tertiary);
  text-transform: uppercase;
  letter-spacing: 1.5px;
  padding: 0 12px;
  margin-bottom: 12px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  min-height: var(--touch-target-min);
  color: var(--color-text-secondary);
  text-decoration: none;
  border-radius: var(--radius-md);
  margin-bottom: 6px;
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}

.nav-item:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-hover);
}

.nav-item.active {
  color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
}

.nav-icon {
  width: 40px;
  height: 40px;
  min-width: 40px;
  min-height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-md);
  background: var(--color-bg-secondary);
  border: 1px solid var(--color-border);
  transition: all var(--transition-fast);
}

.nav-item:hover .nav-icon {
  background: var(--color-bg-tertiary);
  border-color: var(--color-border-light);
}

.nav-item.active .nav-icon {
  background: var(--color-text-primary);
  border-color: var(--color-text-primary);
}

.nav-item.active .nav-icon .el-icon {
  color: var(--color-bg-primary);
}

.nav-icon .el-icon {
  font-size: 20px;
  color: var(--color-text-primary);
}

.nav-item span {
  font-size: 15px;
  font-weight: 500;
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid var(--color-border);
}

.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border-radius: var(--radius-lg);
  background: var(--color-bg-glass-hover);
  border: 1px solid var(--color-border);
}

.user-avatar {
  width: 44px;
  height: 44px;
  min-width: 44px;
  min-height: 44px;
  border-radius: var(--radius-md);
  background: var(--color-text-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-bg-primary);
  font-size: 20px;
}

.user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  line-height: 1.4;
}

.user-role {
  font-size: 12px;
  color: var(--color-text-tertiary);
  line-height: 1.4;
}

.logout-btn {
  width: 44px;
  height: 44px;
  min-width: 44px;
  min-height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(239, 68, 68, 0.08);
  border: 1px solid rgba(239, 68, 68, 0.2);
  border-radius: var(--radius-md);
  color: #ef4444;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.logout-btn:hover {
  background: rgba(239, 68, 68, 0.15);
  border-color: rgba(239, 68, 68, 0.3);
}

.logout-btn:active {
  background: rgba(239, 68, 68, 0.2);
}

.logout-btn .el-icon {
  font-size: 18px;
}

.main-content {
  flex: 1;
  margin-left: 310px;
  margin-right: 20px;
  margin-top: 20px;
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.top-header {
  height: 72px;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-bg-glass);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-glass-lg);
  position: sticky;
  top: 20px;
  z-index: 50;
  transition: box-shadow var(--transition-base), background var(--transition-base);
}

.top-header:hover {
  box-shadow: var(--shadow-glass-hover);
  background: var(--color-bg-glass-hover);
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  letter-spacing: -0.3px;
  line-height: 1.3;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  min-height: var(--touch-target-min);
  border-radius: var(--radius-md);
  cursor: pointer;
  border: 1px solid var(--color-border);
  background: var(--color-bg-glass);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  transition: all var(--transition-fast);
}

.action-btn:hover {
  background: var(--color-bg-glass-hover);
  color: var(--color-text-primary);
  border-color: var(--color-border-light);
}

.action-btn:active {
  background: var(--color-bg-hover);
}

.action-btn .el-icon {
  font-size: 18px;
}

.seller-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  font-size: 14px;
  font-weight: 600;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
}

.seller-badge .el-icon {
  font-size: 18px;
}

.content-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 24px 0 0;
  margin-top: 20px;
}

@media (max-width: 1024px) {
  .sidebar {
    width: 88px;
    top: 16px;
    left: 16px;
    bottom: 16px;
  }

  .sidebar-header {
    padding: 24px 12px 20px;
  }

  .logo-text {
    font-size: 20px;
  }

  .logo-subtitle,
  .nav-item span,
  .user-info,
  .btn-text {
    display: none;
  }

  .nav-item {
    justify-content: center;
    padding: 12px;
  }

  .nav-icon {
    width: 44px;
    height: 44px;
  }

  .sidebar-footer {
    padding: 12px;
  }

  .user-card {
    justify-content: center;
    padding: 12px;
  }

  .user-avatar {
    width: 44px;
    height: 44px;
  }

  .main-content {
    margin-left: 124px;
    margin-right: 16px;
    margin-top: 16px;
    margin-bottom: 16px;
  }

  .top-header {
    top: 16px;
  }

  .action-btn {
    padding: 10px 14px;
  }
}

@media (max-width: 768px) {
  .top-header {
    padding: 0 16px;
    height: 64px;
  }

  .page-title {
    font-size: 18px;
  }

  .seller-badge span {
    display: none;
  }
}
</style>
