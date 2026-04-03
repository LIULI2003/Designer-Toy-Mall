<template>
  <div class="admin-layout">
    <!-- Sidebar -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <div class="logo" @click="$router.push('/admin')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">后台管理</span>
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
          >
            <div class="nav-icon">
              <el-icon :size="18"><component :is="item.icon" /></el-icon>
            </div>
            <span>{{ item.name }}</span>
          </router-link>
        </div>
      </nav>
      
      <div class="sidebar-footer">
        <div class="user-card">
          <div class="user-avatar">
            <el-icon><User /></el-icon>
          </div>
          <div class="user-info">
            <span class="user-name">{{ adminInfo.username || '管理员' }}</span>
            <span class="user-role">超级管理员</span>
          </div>
          <button class="logout-btn" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
          </button>
        </div>
      </div>
    </aside>

    <!-- Main Content -->
    <main class="main-content">
      <!-- Top Header -->
      <header class="top-header">
        <div class="header-left">
          <h1 class="page-title">{{ pageTitle }}</h1>
        </div>
        <div class="header-right">
          <div class="header-actions">
            <div class="action-btn" @click="refreshPage">
              <el-icon><Refresh /></el-icon>
            </div>
            <div class="action-btn" @click="goToFrontend">
              <el-icon><View /></el-icon>
              <span>访问前台</span>
            </div>
          </div>
          <div class="admin-badge">
            <el-icon><UserFilled /></el-icon>
            <span>管理员</span>
          </div>
        </div>
      </header>
      
      <!-- Content Area -->
      <div class="content-wrapper">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { 
  HomeFilled, ShoppingBag, Tickets, ShoppingCart, User, UserFilled, 
  Picture, SwitchButton, Refresh, View, HelpFilled, Shop
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const adminInfo = ref({})

const menuItems = [
  { path: '/admin', name: '仪表盘', icon: HomeFilled },
  { path: '/admin/products', name: '商品管理', icon: ShoppingBag },
  { path: '/admin/categories', name: '分类管理', icon: Tickets },
  { path: '/admin/orders', name: '订单管理', icon: ShoppingCart },
  { path: '/admin/after-sales', name: '售后服务', icon: HelpFilled },
  { path: '/admin/sellers', name: '商家管理', icon: Shop },
  { path: '/admin/users', name: '用户管理', icon: User },
  { path: '/admin/banners', name: '轮播图管理', icon: Picture }
]

const currentPath = computed(() => route.path)

const pageTitle = computed(() => {
  const item = menuItems.find(m => m.path === currentPath.value)
  return item ? item.name : '管理后台'
})

onMounted(() => {
  const info = localStorage.getItem('adminInfo')
  if (info) {
    adminInfo.value = JSON.parse(info)
  }
})

const handleLogout = () => {
  localStorage.removeItem('adminToken')
  localStorage.removeItem('adminInfo')
  router.push('/admin/login')
}

const refreshPage = () => {
  window.location.reload()
}

const goToFrontend = () => {
  window.open('/', '_blank')
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg-primary);
}

/* Sidebar */
.sidebar {
  width: 260px;
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 24px;
  left: 24px;
  bottom: 24px;
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-glass-lg);
  z-index: 100;
  overflow: hidden;
  transition: all var(--transition-base);
}

.sidebar:hover {
  box-shadow: var(--shadow-glass-hover);
  transform: translateY(-4px);
}

.sidebar-header {
  padding: 28px 24px;
  border-bottom: 1px solid var(--color-border);
}

.logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.logo:hover {
  transform: scale(1.02);
}

.logo-text {
  font-size: 32px;
  font-weight: 800;
  color: var(--color-text-primary);
  letter-spacing: -1px;
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #409eff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.logo-subtitle {
  font-size: 12px;
  color: var(--color-text-tertiary);
  letter-spacing: 2px;
  text-transform: uppercase;
  font-weight: 500;
}

.sidebar-nav {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
}

.nav-section {
  margin-bottom: 20px;
}

.nav-section-title {
  display: block;
  font-size: 11px;
  font-weight: 600;
  color: var(--color-text-tertiary);
  text-transform: uppercase;
  letter-spacing: 1px;
  padding: 0 12px;
  margin-bottom: 10px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 18px;
  color: var(--color-text-secondary);
  text-decoration: none;
  border-radius: var(--radius-md);
  margin-bottom: 6px;
  transition: all var(--transition-fast);
  position: relative;
  overflow: hidden;
}

.nav-item::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(0, 0, 0, 0.05) 0%, rgba(0, 0, 0, 0.02) 100%);
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.nav-item:hover {
  color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
  transform: translateX(4px);
  box-shadow: var(--shadow-sm);
}

.nav-item:hover::before {
  opacity: 1;
}

.nav-item.active {
  color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
  box-shadow: var(--shadow-md);
}

.nav-item.active::before {
  opacity: 1;
}

.nav-icon {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  background: #ffffff;
  border: 1px solid var(--color-border);
  transition: all var(--transition-fast);
  box-shadow: var(--shadow-sm);
}

.nav-icon .el-icon {
  font-size: 18px;
  color: #000000;
}

.nav-icon:hover {
  background: var(--color-bg-glass-hover);
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.nav-item.active .nav-icon {
  background: var(--color-accent);
  box-shadow: var(--shadow-md);
}

.nav-item.active .nav-icon .el-icon {
  color: #ffffff;
}



.nav-item .el-icon {
  font-size: 18px;
}

.nav-item span {
  font-size: 15px;
  font-weight: 500;
  position: relative;
  z-index: 1;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid var(--color-border);
}

.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  border-radius: var(--radius-lg);
  transition: all var(--transition-fast);
  background: var(--color-bg-glass-hover);
}

.user-card:hover {
  background: var(--color-bg-hover);
  box-shadow: var(--shadow-md);
}

.user-avatar {
  width: 42px;
  height: 42px;
  border-radius: var(--radius-sm);
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #409eff 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
}

.user-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.user-role {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.logout-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(245, 108, 108, 0.1);
  border: none;
  border-radius: var(--radius-sm);
  color: #f56c6c;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.logout-btn:hover {
  background: rgba(245, 108, 108, 0.2);
  transform: scale(1.05);
  box-shadow: var(--shadow-sm);
}

/* Main Content */
.main-content {
  flex: 1;
  margin-left: 308px;
  margin-right: 24px;
  margin-top: 24px;
  margin-bottom: 24px;
  display: flex;
  flex-direction: column;
}

.top-header {
  height: 72px;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-glass-lg);
  position: sticky;
  top: 0;
  z-index: 50;
  transition: all var(--transition-base);
}

.top-header:hover {
  box-shadow: var(--shadow-glass-hover);
  transform: translateY(-2px);
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  letter-spacing: -0.5px;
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
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  font-size: 13px;
  color: var(--color-text-secondary);
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
}

.action-btn:hover {
  background: var(--color-bg-glass-hover);
  color: var(--color-text-primary);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.action-btn .el-icon {
  font-size: 16px;
}

.admin-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  font-size: 13px;
  font-weight: 600;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
}

.admin-badge .el-icon {
  font-size: 16px;
}

.content-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
}

/* Responsive */
@media (max-width: 1024px) {
  .sidebar {
    width: 80px;
    top: 16px;
    left: 16px;
    bottom: 16px;
  }
  
  .sidebar-header {
    padding: 20px 12px;
  }
  
  .logo-text {
    font-size: 20px;
  }
  
  .logo-subtitle,
  .nav-item span,
  .user-info {
    display: none;
  }
  
  .nav-item {
    justify-content: center;
    padding: 14px;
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
    margin-left: 112px;
    margin-right: 16px;
    margin-top: 16px;
    margin-bottom: 16px;
  }
  
  .action-btn span {
    display: none;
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
}
</style>
