import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/hot',
    name: 'HotProducts',
    component: () => import('@/views/HotProducts.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },
  {
    path: '/products',
    name: 'Products',
    component: () => import('@/views/Products.vue')
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: () => import('@/views/ProductDetail.vue')
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('@/views/Cart.vue')
  },
  {
    path: '/order',
    name: 'Order',
    component: () => import('@/views/Order.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('@/views/Orders.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/messages',
    name: 'Messages',
    component: () => import('@/views/Messages.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/favorite',
    name: 'Favorite',
    component: () => import('@/views/Favorite.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/address',
    name: 'Address',
    component: () => import('@/views/Address.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/after-sales',
    name: 'AfterSales',
    component: () => import('@/views/AfterSales.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/stores',
    name: 'Stores',
    component: () => import('@/views/Stores.vue')
  },
  {
    path: '/store/:id',
    name: 'StoreDetail',
    component: () => import('@/views/StoreDetail.vue')
  },
  {
    path: '/store/:id/chat',
    name: 'StoreChat',
    component: () => import('@/views/StoreChat.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/AdminLogin.vue')
  },
  {
    path: '/admin',
    component: () => import('@/views/admin/AdminLayout.vue'),
    meta: { requiresAdminAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue')
      },
      {
        path: 'products',
        name: 'ProductManage',
        component: () => import('@/views/admin/ProductManage.vue')
      },
      {
        path: 'categories',
        name: 'CategoryManage',
        component: () => import('@/views/admin/CategoryManage.vue')
      },
      {
        path: 'orders',
        name: 'OrderManage',
        component: () => import('@/views/admin/OrderManage.vue')
      },
      {
        path: 'after-sales',
        name: 'AfterSalesManage',
        component: () => import('@/views/admin/AfterSalesManage.vue')
      },
      {
        path: 'users',
        name: 'UserManage',
        component: () => import('@/views/admin/UserManage.vue')
      },
      {
        path: 'sellers',
        name: 'AdminSellerManage',
        component: () => import('@/views/admin/AdminSellerManage.vue')
      },
      {
        path: 'banners',
        name: 'BannerManage',
        component: () => import('@/views/admin/BannerManage.vue')
      }
    ]
  },
  {
    path: '/seller/login',
    name: 'SellerLogin',
    component: () => import('@/views/seller/SellerLogin.vue')
  },
  {
    path: '/seller',
    component: () => import('@/views/seller/SellerLayout.vue'),
    meta: { requiresSellerAuth: true },
    children: [
      {
        path: '',
        name: 'SellerDashboard',
        component: () => import('@/views/seller/SellerDashboard.vue')
      },
      {
        path: 'products',
        name: 'SellerProductManage',
        component: () => import('@/views/seller/SellerProductManage.vue')
      },
      {
        path: 'orders',
        name: 'SellerOrderManage',
        component: () => import('@/views/seller/SellerOrderManage.vue')
      },
      {
        path: 'reviews',
        name: 'SellerReviewManage',
        component: () => import('@/views/seller/SellerReviewManage.vue')
      },
      {
        path: 'consultations',
        name: 'SellerConsultationManage',
        component: () => import('@/views/seller/SellerConsultationManage.vue')
      },
      {
        path: 'consultations/:id',
        name: 'SellerChatDetail',
        component: () => import('@/views/seller/SellerChatDetail.vue')
      },
      {
        path: 'after-sales',
        name: 'SellerAfterSalesManage',
        component: () => import('@/views/seller/SellerAfterSalesManage.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior(to, from, savedPosition) {
    if (to.name === 'ProductDetail' || to.name === 'Home' || to.name === 'Stores' || to.name === 'StoreDetail') {
      return { top: 0 }
    }
    if (to.path.startsWith('/seller') || to.path.startsWith('/admin')) {
      return { top: 0 }
    }
    if (savedPosition) {
      return new Promise((resolve) => {
        setTimeout(() => {
          resolve(savedPosition)
        }, 300)
      })
    } else {
      if (to.hash) {
        return { el: to.hash }
      }
      return { top: 0 }
    }
  }
})

router.beforeEach((to, from, next) => {
  if (from.name && from.name !== to.name) {
    sessionStorage.setItem('scroll_position_' + from.name, window.scrollY.toString())
  }

  if (to.meta.requiresAdminAuth) {
    const adminToken = localStorage.getItem('adminToken')
    if (!adminToken) {
      next({
        path: '/admin/login',
        query: { redirect: to.fullPath }
      })
      return
    }
  }

  if (to.meta.requiresSellerAuth) {
    const sellerToken = localStorage.getItem('sellerToken')
    if (!sellerToken) {
      next({
        path: '/seller/login',
        query: { redirect: to.fullPath }
      })
      return
    }
  }

  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    if (!token) {
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
      return
    }
  }

  next()
})

export default router
