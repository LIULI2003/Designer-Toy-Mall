import router from '@/router'

const SAFEBACK_PATHS = ['/', '/products', '/hot', '/cart', '/orders', '/profile']

export const navigateTo = {
  home: () => router.push('/'),
  products: (query = {}) => router.push({ path: '/products', query }),
  hot: () => router.push('/hot'),
  product: (id) => router.push(`/product/${id}`),
  cart: () => router.push('/cart'),
  orders: (query = {}) => router.push({ path: '/orders', query }),
  order: () => router.push('/order'),
  favorite: () => router.push('/favorite'),
  address: () => router.push('/address'),
  profile: () => router.push('/profile'),
  afterSales: () => router.push('/after-sales'),
  login: (redirect = null) => {
    if (redirect) {
      router.push({ path: '/login', query: { redirect } })
    } else {
      router.push('/login')
    }
  },
  register: () => router.push('/register'),
  back: () => {
    const history = window.history
    if (history.length > 1) {
      const referrer = document.referrer
      if (referrer && !referrer.includes(window.location.origin)) {
        router.go(-1)
      } else {
        const currentPath = router.currentRoute.value.path
        if (SAFEBACK_PATHS.includes(currentPath)) {
          router.push('/')
        } else {
          router.go(-1)
        }
      }
    } else {
      router.push('/')
    }
  },
  replace: (path) => router.replace(path)
}

export const saveNavigationState = (key, value) => {
  sessionStorage.setItem(`nav_${key}`, JSON.stringify(value))
}

export const getNavigationState = (key) => {
  const data = sessionStorage.getItem(`nav_${key}`)
  return data ? JSON.parse(data) : null
}

export const clearNavigationState = (key) => {
  sessionStorage.removeItem(`nav_${key}`)
}

export default {
  navigateTo,
  saveNavigationState,
  getNavigationState,
  clearNavigationState
}
