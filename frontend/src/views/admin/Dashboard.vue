<template>
  <div class="dashboard">
    <div class="bento-grid">
      <div class="bento-card welcome-card">
        <div class="welcome-bg">
          <div class="bg-shape shape-1"></div>
          <div class="bg-shape shape-2"></div>
          <div class="bg-shape shape-3"></div>
        </div>
        <div class="welcome-content">
          <div class="welcome-text">
            <h1 class="welcome-title">欢迎回来，管理员</h1>
            <p class="welcome-subtitle">{{ currentDate }} · 设计师玩具商城</p>
          </div>
          <div class="welcome-quick">
            <div class="quick-item">
              <span class="quick-value">{{ stats.todayOrders || 0 }}</span>
              <span class="quick-label">今日订单</span>
            </div>
            <div class="quick-divider"></div>
            <div class="quick-item">
              <span class="quick-value money">¥{{ stats.todaySales || 0 }}</span>
              <span class="quick-label">今日销售额</span>
            </div>
          </div>
        </div>
      </div>

      <div class="stat-cards-row">
        <div class="bento-card stat-card stat-products" @click="$router.push('/admin/products')">
          <div class="stat-icon">🧸</div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.productCount || 0 }}</span>
            <span class="stat-label">商品总数</span>
          </div>
        </div>

        <div class="bento-card stat-card stat-categories" @click="$router.push('/admin/categories')">
          <div class="stat-icon">📦</div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.categoryCount || 0 }}</span>
            <span class="stat-label">商品分类</span>
          </div>
        </div>

        <div class="bento-card stat-card stat-orders" @click="$router.push('/admin/orders')">
          <div class="stat-icon">📝</div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.orderCount || 0 }}</span>
            <span class="stat-label">订单总数</span>
          </div>
        </div>

        <div class="bento-card stat-card stat-after-sales" @click="$router.push('/admin/after-sales')">
          <div class="stat-icon">🔧</div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.afterSalesCount || 0 }}</span>
            <span class="stat-label">售后总数</span>
          </div>
        </div>

        <div class="bento-card stat-card stat-users" @click="$router.push('/admin/users')">
          <div class="stat-icon">👥</div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.userCount || 0 }}</span>
            <span class="stat-label">用户总数</span>
          </div>
        </div>
      </div>

      <div class="bento-card chart-card sales-chart">
        <div class="card-header">
          <div class="header-title">
            <span class="title-icon">📊</span>
            <div class="title-text">
              <h3>销售趋势</h3>
              <p>近7天销售数据</p>
            </div>
          </div>
          <el-radio-group v-model="salesPeriod" size="small" @change="handleSalesPeriodChange">
            <el-radio-button label="week">本周</el-radio-button>
            <el-radio-button label="month">本月</el-radio-button>
          </el-radio-group>
        </div>
        <div class="card-body">
          <div v-if="loading.sales" class="chart-loading">
            <el-icon class="loading-icon is-loading"><Loading /></el-icon>
          </div>
          <div v-else-if="!salesData || salesData.length === 0" class="chart-empty">
            <span>暂无销售数据</span>
          </div>
          <div v-else class="sales-content-new">
            <div class="sales-kpi-row">
              <div class="kpi-item">
                <span class="kpi-label">总销售额</span>
                <span class="kpi-value primary">¥{{ formatNumber(getTotalSales()) }}</span>
              </div>
              <div class="kpi-item">
                <span class="kpi-label">日均销售</span>
                <span class="kpi-value">¥{{ formatNumber(getAverageSales()) }}</span>
              </div>
              <div class="kpi-item">
                <span class="kpi-label">最高单日</span>
                <span class="kpi-value success">¥{{ formatNumber(getMaxSales()) }}</span>
              </div>
            </div>
            <div ref="salesChartRef" class="sales-chart-container"></div>
          </div>
        </div>
      </div>

      <div class="bento-card chart-card category-chart">
        <div class="card-header">
          <div class="header-title">
            <span class="title-icon">🏷️</span>
            <div class="title-text">
              <h3>分类销售</h3>
              <p>各类目销售排行</p>
            </div>
          </div>
        </div>
        <div class="card-body">
          <div v-if="loading.category" class="chart-loading">
            <el-icon class="loading-icon is-loading"><Loading /></el-icon>
          </div>
          <div v-else-if="!categoryChartData || categoryChartData.length === 0" class="chart-empty">
            <span>暂无分类数据</span>
          </div>
          <div v-else class="category-content-new">
            <div
              v-for="(item, index) in categoryChartData.slice(0, 6)"
              :key="index"
              class="category-card-item"
            >
              <div class="category-rank-badge" :class="'rank-' + (index + 1)">{{ index + 1 }}</div>
              <div class="category-info">
                <span class="category-name">{{ item.name }}</span>
                <span class="category-amount">¥{{ formatNumber(item.amount) }}</span>
              </div>
              <div class="category-progress-ring">
                <svg viewBox="0 0 36 36" class="circular-chart">
                  <path class="circle-bg"
                    d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831"
                  />
                  <path class="circle-fill"
                    :stroke="getCategoryColor(index)"
                    :stroke-dasharray="getCategoryPercent(item.amount) + ', 100'"
                    d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831"
                  />
                </svg>
                <span class="ring-percent">{{ getCategoryPercent(item.amount) }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="bento-card chart-card order-chart">
        <div class="card-header">
          <div class="header-title">
            <span class="title-icon">🍩</span>
            <div class="title-text">
              <h3>订单状态</h3>
              <p>各状态订单分布</p>
            </div>
          </div>
        </div>
        <div class="card-body">
          <div v-if="loading.orderStatus" class="chart-loading">
            <el-icon class="loading-icon"><Loading /></el-icon>
          </div>
          <div v-else-if="!orderStatusData || orderStatusData.length === 0" class="chart-empty">
            <span>暂无订单数据</span>
          </div>
          <div v-else ref="orderStatusChartRef" class="chart-container"></div>
        </div>
      </div>

      <div class="bento-card product-card">
        <div class="card-header">
          <div class="header-title">
            <span class="title-icon">🏆</span>
            <div class="title-text">
              <h3>热销榜单</h3>
              <p>TOP 5 热门商品</p>
            </div>
          </div>
          <el-button type="primary" text @click="$router.push('/admin/products')">
            查看更多 <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div class="product-list" v-if="topProducts && topProducts.length > 0">
          <div v-for="(product, index) in topProducts" :key="product.id" class="product-item">
            <div class="product-rank" :class="`rank-${index + 1}`">{{ index + 1 }}</div>
            <div class="product-image">
              <img :src="product.image" :alt="product.name" />
            </div>
            <div class="product-info">
              <div class="product-name">{{ product.name }}</div>
              <div class="product-brand">{{ product.brand || '暂无品牌' }}</div>
            </div>
            <div class="product-sales">
              <span class="sales-count">{{ product.sales_count || 0 }}</span>
              <span class="sales-unit">销量</span>
            </div>
            <div class="product-price">¥{{ product.price }}</div>
          </div>
        </div>
        <div v-else class="empty-state">
          <el-icon class="empty-icon"><Goods /></el-icon>
          <span>暂无热销商品</span>
        </div>
      </div>

      <div class="bento-card order-list-card">
        <div class="card-header">
          <div class="header-title">
            <span class="title-icon">🛒</span>
            <div class="title-text">
              <h3>最近订单</h3>
              <p>最新 5 笔订单</p>
            </div>
          </div>
          <el-button type="primary" text @click="$router.push('/admin/orders')">
            查看全部 <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div class="order-list" v-if="recentOrders && recentOrders.length > 0">
          <div v-for="order in recentOrders" :key="order.id" class="order-item">
            <div class="order-info">
              <div class="order-no">{{ order.order_no }}</div>
              <div class="order-time">{{ formatTime(order.created_at) }}</div>
            </div>
            <div class="order-user">{{ order.username || '用户' }}</div>
            <div class="order-amount">¥{{ order.total_amount }}</div>
            <el-tag :type="getOrderStatusType(order.order_status)" size="small" effect="light">
              {{ getOrderStatusText(order.order_status) }}
            </el-tag>
          </div>
        </div>
        <div v-else class="empty-state">
          <el-icon class="empty-icon"><Document /></el-icon>
          <span>暂无订单数据</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, Loading, Goods, Document } from '@element-plus/icons-vue'
import request from '@/utils/request'
import * as echarts from 'echarts'

const router = useRouter()

const currentDate = ref('')
const stats = ref({
  productCount: 0,
  categoryCount: 0,
  orderCount: 0,
  afterSalesCount: 0,
  userCount: 0,
  todayOrders: 0,
  todaySales: 0
})
const recentOrders = ref([])
const topProducts = ref([])
const salesPeriod = ref('week')
const salesData = ref([])
const categoryChartData = ref([])
const orderStatusData = ref([])

const loading = ref({
  stats: false,
  sales: false,
  orderStatus: false,
  category: false,
  topProducts: false,
  orders: false
})

let salesChart = null
let orderStatusChart = null
let categoryChart = null

const salesChartRef = ref(null)
const orderStatusChartRef = ref(null)
const categoryChartRef = ref(null)

const getCurrentDate = () => {
  const date = new Date()
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return `${date.getMonth() + 1}月${date.getDate()}日 ${weekDays[date.getDay()]}`
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}

const getOrderStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'CONFIRMED': 'primary',
    'DELIVERED': 'info',
    'COMPLETED': 'success',
    'CANCELLED': 'danger'
  }
  return types[status] || 'info'
}

const getOrderStatusText = (status) => {
  const texts = {
    'PENDING': '待支付',
    'CONFIRMED': '待发货',
    'DELIVERED': '待收货',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return texts[status] || status
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}/${date.getDate()}`
}

const formatAmount = (amount) => {
  if (!amount) return '0'
  if (amount >= 10000) {
    return (amount / 10000).toFixed(1) + '万'
  }
  return amount.toFixed(2)
}

const formatNumber = (num) => {
  if (!num) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toLocaleString()
}

const formatDateShort = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}/${date.getDate()}`
}

const getTotalSales = () => {
  if (!salesData.value || salesData.value.length === 0) return 0
  return salesData.value.reduce((sum, item) => sum + (item.amount || 0), 0)
}

const getAverageSales = () => {
  const total = getTotalSales()
  if (!salesData.value || salesData.value.length === 0) return 0
  return Math.round(total / salesData.value.length)
}

const getMaxSales = () => {
  if (!salesData.value || salesData.value.length === 0) return 0
  return Math.max(...salesData.value.map(item => item.amount || 0))
}

const formatDateFull = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const getCategoryPercent = (amount) => {
  if (!categoryChartData.value || categoryChartData.value.length === 0) return 0
  const total = categoryChartData.value.reduce((sum, item) => sum + (item.amount || 0), 0)
  if (total === 0) return 0
  return ((amount / total) * 100).toFixed(1)
}

const getCategoryWidth = (amount) => {
  if (!categoryChartData.value || categoryChartData.value.length === 0) return 0
  const max = Math.max(...categoryChartData.value.map(item => item.amount || 0))
  if (max === 0) return 0
  return (amount / max * 100).toFixed(1)
}

const getSalesPercent = (amount) => {
  const total = getTotalSales()
  if (total === 0) return 0
  return ((amount / total) * 100).toFixed(1)
}

const getBarHeight = (amount) => {
  if (!salesData.value || salesData.value.length === 0) return 0
  const max = Math.max(...salesData.value.map(item => item.amount || 0))
  if (max === 0) return 0
  return ((amount || 0) / max * 100).toFixed(1)
}

const getBarColor = (index) => {
  const colors = ['#FF6B6B', '#FF8E8E', '#FFB347', '#4ECDC4', '#45B7D1', '#96CEB4', '#A8E6CF', '#FFEAA7']
  return colors[index % colors.length]
}

const getCategoryProgress = (amount) => {
  if (!categoryChartData.value || categoryChartData.value.length === 0) return 0
  const max = Math.max(...categoryChartData.value.map(item => item.amount || 0))
  if (max === 0) return 0
  return ((amount || 0) / max * 100).toFixed(1)
}

const getBarWidth = (amount) => {
  if (!salesData.value || salesData.value.length === 0) return 0
  const max = Math.max(...salesData.value.map(item => item.amount || 0))
  if (max === 0) return 0
  return ((amount || 0) / max * 100).toFixed(1)
}

const getCategoryBarWidth = (amount) => {
  if (!categoryChartData.value || categoryChartData.value.length === 0) return 0
  const max = Math.max(...categoryChartData.value.map(item => item.amount || 0))
  if (max === 0) return 0
  return ((amount || 0) / max * 100).toFixed(1)
}

const getCategoryColor = (index) => {
  const colors = ['#FF6B6B', '#4ECDC4', '#45B7D1', '#96CEB4', '#FFEAA7', '#DDA0DD', '#98D8C8', '#F7DC6F']
  return colors[index % colors.length]
}

const handleSalesPeriodChange = () => {
  loadSalesData()
}

const initSalesChart = (data) => {
  if (!salesChartRef.value) return
  if (salesChart) salesChart.dispose()
  salesChart = echarts.init(salesChartRef.value)

  if (!data || data.length === 0) return

  const days = data.map(item => {
    const date = new Date(item.date)
    return `${date.getMonth() + 1}/${date.getDate()}`
  })
  const amounts = data.map(item => item.amount || 0)

  salesChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#eee',
      borderWidth: 1,
      textStyle: { color: '#333' },
      formatter: '{b}<br/>销售额: ¥{c}'
    },
    grid: { left: '3%', right: '4%', bottom: '8%', top: '8%', containLabel: true },
    xAxis: {
      type: 'category',
      data: days,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#999', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f5f5f5', type: 'dashed' } },
      axisLabel: { color: '#999', fontSize: 10, formatter: val => val >= 1000 ? (val/1000).toFixed(0) + 'k' : val }
    },
    series: [{
      name: '销售额',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { color: '#FF6B6B', width: 3 },
      itemStyle: {
        color: '#FF6B6B',
        borderWidth: 2,
        borderColor: '#fff'
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(255, 107, 107, 0.4)' },
          { offset: 1, color: 'rgba(255, 107, 107, 0.05)' }
        ])
      },
      data: amounts
    }]
  })
}

const initOrderStatusChart = (data) => {
  if (!orderStatusChartRef.value) return
  if (orderStatusChart) orderStatusChart.dispose()
  orderStatusChart = echarts.init(orderStatusChartRef.value)

  if (!data || data.length === 0) return

  const statusColors = {
    'PENDING': '#FFB84C',
    'CONFIRMED': '#A8E6CF',
    'DELIVERED': '#69B3E7',
    'COMPLETED': '#56CCF2',
    'CANCELLED': '#EB5757'
  }

  const chartData = data.map(item => ({
    value: item.count || 0,
    name: getOrderStatusText(item.status),
    itemStyle: { color: statusColors[item.status] || '#ccc' }
  }))

  orderStatusChart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#eee',
      textStyle: { color: '#333' },
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      show: true,
      bottom: 5,
      left: 'center',
      itemWidth: 10,
      itemHeight: 10,
      textStyle: { fontSize: 11, color: '#666' }
    },
    series: [{
      name: '订单状态',
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 3 },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 13, fontWeight: 'bold' }
      },
      data: chartData
    }]
  })
}

const initCategoryChart = (data) => {
  if (!categoryChartRef.value) return
  if (categoryChart) categoryChart.dispose()
  categoryChart = echarts.init(categoryChartRef.value)

  if (!data || data.length === 0) return

  const chartColors = ['#FF6B6B', '#4ECDC4', '#45B7D1', '#96CEB4', '#FFEAA7']

  const chartData = data.map((item, i) => ({
    name: item.name,
    value: item.amount || 0,
    itemStyle: { color: chartColors[i % chartColors.length] }
  }))

  categoryChart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#eee',
      textStyle: { color: '#333' },
      formatter: '{b}: ¥{c} ({d}%)'
    },
    legend: {
      show: true,
      bottom: 5,
      left: 'center',
      itemWidth: 10,
      itemHeight: 10,
      textStyle: { fontSize: 11, color: '#666' }
    },
    series: [{
      name: '分类销售',
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 13, fontWeight: 'bold' }
      },
      data: chartData
    }]
  })
}

const loadStats = async () => {
  loading.value.stats = true
  try {
    const [statsRes, todayStatsRes] = await Promise.all([
      request({ url: '/admin/dashboard/stats', method: 'get' }),
      request({ url: '/admin/dashboard/today-stats', method: 'get' })
    ])

    if (statsRes.data) {
      stats.value.productCount = statsRes.data.productCount || 0
      stats.value.categoryCount = statsRes.data.categoryCount || 0
      stats.value.orderCount = statsRes.data.orderCount || 0
      stats.value.afterSalesCount = statsRes.data.afterSalesCount || 0
      stats.value.userCount = statsRes.data.userCount || 0
    }

    if (todayStatsRes.data) {
      stats.value.todayOrders = todayStatsRes.data.orderCount || 0
      stats.value.todaySales = todayStatsRes.data.salesAmount || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  } finally {
    loading.value.stats = false
  }
}

const loadRecentOrders = async () => {
  loading.value.orders = true
  try {
    const res = await request({
      url: '/admin/dashboard/recent-orders',
      method: 'get',
      params: { limit: 5 }
    })
    recentOrders.value = res.data || []
  } catch (error) {
    console.error('加载最近订单失败:', error)
    recentOrders.value = []
  } finally {
    loading.value.orders = false
  }
}

const loadTopProducts = async () => {
  loading.value.topProducts = true
  try {
    const res = await request({
      url: '/admin/products',
      method: 'get',
      params: { page: 1, size: 10 }
    })
    topProducts.value = (res.data?.records || [])
      .sort((a, b) => (b.sales_count || 0) - (a.sales_count || 0))
      .slice(0, 5)
  } catch (error) {
    console.error('加载热销商品失败:', error)
    topProducts.value = []
  } finally {
    loading.value.topProducts = false
  }
}

const loadSalesData = async () => {
  loading.value.sales = true
  try {
    const res = await request({
      url: `/admin/dashboard/sales-${salesPeriod.value}`,
      method: 'get'
    })
    salesData.value = res.data || []
    if (res.data && res.data.length > 0) {
      initSalesChart(res.data)
    }
  } catch (error) {
    console.error('加载销售数据失败:', error)
    salesData.value = []
  } finally {
    loading.value.sales = false
  }
}

const loadOrderStatusData = async () => {
  loading.value.orderStatus = true
  try {
    const res = await request({
      url: '/admin/dashboard/order-status',
      method: 'get'
    })
    orderStatusData.value = res.data || []
    if (res.data && res.data.length > 0) {
      initOrderStatusChart(res.data)
    }
  } catch (error) {
    console.error('加载订单状态数据失败:', error)
    orderStatusData.value = []
  } finally {
    loading.value.orderStatus = false
  }
}

const loadCategoryData = async () => {
  loading.value.category = true
  try {
    const res = await request({
      url: '/admin/dashboard/category-sales',
      method: 'get'
    })
    categoryChartData.value = res.data || []
    if (res.data && res.data.length > 0) {
      initCategoryChart(res.data)
    }
  } catch (error) {
    console.error('加载分类销售数据失败:', error)
    categoryChartData.value = []
  } finally {
    loading.value.category = false
  }
}

const handleResize = () => {
  salesChart?.resize()
  orderStatusChart?.resize()
  categoryChart?.resize()
}

watch(salesPeriod, () => {
  loadSalesData()
})

onMounted(() => {
  currentDate.value = getCurrentDate()
  loadStats()
  loadRecentOrders()
  loadTopProducts()
  loadSalesData()
  loadOrderStatusData()
  loadCategoryData()

  setTimeout(() => {
    if (salesData.value && salesData.value.length > 0) {
      initSalesChart(salesData.value)
    }
  }, 500)
  setTimeout(() => {
    if (orderStatusData.value && orderStatusData.value.length > 0) {
      initOrderStatusChart(orderStatusData.value)
    }
  }, 600)
  setTimeout(() => {
    if (categoryChartData.value && categoryChartData.value.length > 0) {
      initCategoryChart(categoryChartData.value)
    }
  }, 700)

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  salesChart?.dispose()
  orderStatusChart?.dispose()
  categoryChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.bento-grid {
  display: grid;
  grid-template-columns: repeat(12, 1fr);
  grid-template-rows: auto;
  gap: 16px;
}

.bento-card {
  background: #fff;
  border-radius: 20px;
  padding: 20px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.bento-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.08);
}

.welcome-card {
  grid-column: span 12;
  background: linear-gradient(135deg, #FF6B6B 0%, #FF8E8E 50%, #FFB84C 100%);
  color: #fff;
  position: relative;
  overflow: hidden;
  padding: 28px 32px;
}

.stat-cards-row {
  grid-column: span 12;
  display: flex;
  gap: 16px;
}

.stat-cards-row .stat-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: 24px 16px;
}

.stat-cards-row .stat-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.stat-cards-row .stat-info {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-cards-row .stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
}

.stat-cards-row .stat-label {
  font-size: 13px;
  color: #999;
}

.welcome-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  opacity: 0.1;
}

.shape-1 {
  width: 300px;
  height: 300px;
  background: #fff;
  top: -100px;
  right: -50px;
}

.shape-2 {
  width: 200px;
  height: 200px;
  background: #fff;
  bottom: -80px;
  left: 20%;
}

.shape-3 {
  width: 150px;
  height: 150px;
  background: #fff;
  top: 50%;
  right: 30%;
}

.welcome-content {
  position: relative;
  z-index: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-title {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px 0;
  letter-spacing: -0.5px;
}

.welcome-subtitle {
  font-size: 14px;
  opacity: 0.9;
  margin: 0;
}

.welcome-quick {
  display: flex;
  align-items: center;
  gap: 24px;
  background: rgba(255, 255, 255, 0.2);
  padding: 16px 28px;
  border-radius: 16px;
  backdrop-filter: blur(10px);
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.quick-value {
  font-size: 28px;
  font-weight: 700;
}

.quick-value.money {
  color: #FFEAA7;
}

.quick-label {
  font-size: 12px;
  opacity: 0.85;
}

.quick-divider {
  width: 1px;
  height: 40px;
  background: rgba(255, 255, 255, 0.3);
}

.stat-card {
  grid-column: span 3;
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 24px;
  border: 1px solid #f0f0f0;
}

.stat-card .stat-icon {
  font-size: 36px;
  line-height: 1;
}

.stat-card .stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-card .stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
}

.stat-card .stat-label {
  font-size: 13px;
  color: #999;
}

.stat-products {
  background: linear-gradient(135deg, #FFF5F5, #FFF);
  border-color: #FFE5E5;
}

.stat-categories {
  background: linear-gradient(135deg, #F5F9FF, #FFF);
  border-color: #E5F0FF;
}

.stat-orders {
  background: linear-gradient(135deg, #F5FFF8, #FFF);
  border-color: #E5FFE5;
}

.stat-after-sales {
  background: linear-gradient(135deg, #FFF5F5, #FFF);
  border-color: #FFE5E5;
}

.stat-users {
  background: linear-gradient(135deg, #FFF8F0, #FFF);
  border-color: #FFF0E5;
}

.sales-trend-card {
  grid-column: span 7;
}

.category-sales-card {
  grid-column: span 5;
}

.chart-card {
  border: 1px solid #f0f0f0;
}

.sales-chart {
  grid-column: span 7;
}

.category-chart {
  grid-column: span 5;
}

.sales-content-new {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 100%;
}

.sales-kpi-row {
  display: flex;
  gap: 16px;
}

.kpi-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 10px;
}

.kpi-label {
  font-size: 11px;
  color: #999;
}

.kpi-value {
  font-size: 18px;
  font-weight: 700;
  color: #333;
}

.kpi-value.primary {
  color: #FF6B6B;
}

.kpi-value.success {
  color: #52c41a;
}

.sales-chart-container {
  flex: 1;
  min-height: 120px;
}

.category-content-new {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
  height: calc(100% - 50px);
  align-content: start;
}

.category-card-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  background: #f8f9fa;
  border-radius: 10px;
  transition: all 0.2s ease;
}

.category-card-item:hover {
  background: #f0f0f0;
  transform: translateY(-2px);
}

.category-rank-badge {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  color: #fff;
  flex-shrink: 0;
}

.category-rank-badge.rank-1 { background: linear-gradient(135deg, #FFD700, #FFA500); }
.category-rank-badge.rank-2 { background: linear-gradient(135deg, #C0C0C0, #A0A0A0); }
.category-rank-badge.rank-3 { background: linear-gradient(135deg, #CD7F32, #B8860B); }
.category-rank-badge.rank-4,
.category-rank-badge.rank-5,
.category-rank-badge.rank-6 { background: #e0e0e0; color: #666; }

.category-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 0;
}

.category-info .category-name {
  font-size: 12px;
  color: #333;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.category-info .category-amount {
  font-size: 11px;
  color: #999;
}

.category-progress-ring {
  position: relative;
  width: 36px;
  height: 36px;
  flex-shrink: 0;
}

.circular-chart {
  width: 100%;
  height: 100%;
}

.circle-bg {
  fill: none;
  stroke: #eee;
  stroke-width: 3;
}

.circle-fill {
  fill: none;
  stroke-width: 3;
  stroke-linecap: round;
  transform: rotate(-90deg);
  transform-origin: 50% 50%;
  transition: stroke-dasharray 0.6s ease;
}

.ring-percent {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 7px;
  font-weight: 600;
  color: #666;
}

.order-chart {
  grid-column: span 5;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  font-size: 24px;
}

.title-text h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 4px 0;
}

.title-text p {
  font-size: 12px;
  color: #999;
  margin: 0;
}

.card-body {
  height: 200px;
  position: relative;
}

.chart-container {
  width: 100%;
  height: 100%;
}

.chart-loading,
.chart-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #999;
  font-size: 14px;
}

.loading-icon {
  font-size: 24px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.product-card {
  grid-column: span 7;
  border: 1px solid #f0f0f0;
}

.product-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.product-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #fafafa;
  border-radius: 12px;
  transition: all 0.2s ease;
}

.product-item:hover {
  background: #f0f0f0;
  transform: translateX(4px);
}

.product-rank {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
  color: #fff;
  flex-shrink: 0;
}

.product-rank.rank-1 { background: linear-gradient(135deg, #FFD700, #FFA500); }
.product-rank.rank-2 { background: linear-gradient(135deg, #C0C0C0, #A0A0A0); }
.product-rank.rank-3 { background: linear-gradient(135deg, #CD7F32, #B87333); }
.product-rank.rank-4, .product-rank.rank-5 { background: linear-gradient(135deg, #8B7355, #6B5344); }

.product-image {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  overflow: hidden;
  flex-shrink: 0;
  background: #fff;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 14px;
  font-weight: 500;
  color: #1a1a1a;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.product-brand {
  font-size: 12px;
  color: #999;
}

.product-sales {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.sales-count {
  font-size: 16px;
  font-weight: 700;
  color: #FF6B6B;
}

.sales-unit {
  font-size: 10px;
  color: #999;
}

.product-price {
  font-size: 15px;
  font-weight: 700;
  color: #1a1a1a;
  min-width: 70px;
  text-align: right;
}

.order-list-card {
  grid-column: span 12;
  border: 1px solid #f0f0f0;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px;
  background: #fafafa;
  border-radius: 12px;
  transition: all 0.2s ease;
}

.order-item:hover {
  background: #f0f0f0;
}

.order-info {
  flex: 1;
}

.order-no {
  font-size: 13px;
  font-weight: 600;
  color: #1a1a1a;
  font-family: 'Courier New', monospace;
}

.order-time {
  font-size: 11px;
  color: #999;
  margin-top: 2px;
}

.order-user {
  font-size: 14px;
  color: #666;
  min-width: 80px;
}

.order-amount {
  font-size: 15px;
  font-weight: 700;
  color: #FF6B6B;
  min-width: 80px;
  text-align: right;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #999;
  font-size: 14px;
  gap: 8px;
}

.empty-icon {
  font-size: 36px;
  opacity: 0.5;
}

@media (max-width: 1200px) {
  .sales-chart, .category-chart, .order-chart, .product-card {
    grid-column: span 6;
  }

  .stat-cards-row {
    flex-wrap: wrap;
  }

  .stat-cards-row .stat-card {
    min-width: calc(33.333% - 16px);
  }
}

@media (max-width: 992px) {
  .bento-grid {
    grid-template-columns: repeat(6, 1fr);
  }

  .welcome-card,
  .sales-chart, .category-chart, .order-chart,
  .product-card, .order-list-card {
    grid-column: span 6;
  }

  .stat-cards-row .stat-card {
    min-width: calc(33.333% - 16px);
  }
}

@media (max-width: 768px) {
  .bento-grid {
    grid-template-columns: 1fr;
  }

  .welcome-card,
  .stat-cards-row,
  .sales-chart, .category-chart, .order-chart,
  .product-card, .order-list-card {
    grid-column: span 1;
  }

  .stat-cards-row {
    flex-direction: column;
  }

  .stat-cards-row .stat-card {
    flex-direction: row;
    justify-content: flex-start;
    gap: 16px;
    text-align: left;
    min-width: 100%;
  }

  .stat-cards-row .stat-icon {
    margin-bottom: 0;
  }

  .stat-cards-row .stat-info {
    align-items: flex-start;
  }
}
</style>
