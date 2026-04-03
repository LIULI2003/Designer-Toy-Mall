<template>
  <div class="seller-dashboard">
    <div class="page-header">
      <h1 class="page-title">
        <svg class="page-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"></path>
          <polyline points="9 22 9 12 15 12 15 22"></polyline>
        </svg>
        工作台
      </h1>
      <p class="page-subtitle">{{ timeGreeting }}，{{ sellerInfo.brandName || sellerInfo.sellerName || '商家' }}</p>
    </div>

    <div class="stats-grid">
      <div class="stat-card glass-card" v-for="stat in quickStats" :key="stat.label">
        <div class="stat-icon" :style="{ background: stat.bgColor }">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" v-html="stat.icon"></svg>
        </div>
        <div class="stat-info">
          <span class="stat-value" :style="{ color: stat.color }">{{ stat.value }}</span>
          <span class="stat-label">{{ stat.label }}</span>
        </div>
        <div class="stat-trend" :class="stat.trend > 0 ? 'up' : 'down'" v-if="stat.trend !== undefined">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline v-if="stat.trend > 0" points="23 6 13.5 15.5 8.5 10.5 1 18"></polyline>
            <polyline v-else points="23 18 13.5 8.5 8.5 13.5 1 6"></polyline>
          </svg>
          <span>{{ Math.abs(stat.trend) }}%</span>
        </div>
      </div>
    </div>

    <div class="charts-grid">
      <div class="chart-card glass-card sales-trend-card">
        <div class="chart-header">
          <h3>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="20" x2="18" y2="10"></line>
              <line x1="12" y1="20" x2="12" y2="4"></line>
              <line x1="6" y1="20" x2="6" y2="14"></line>
            </svg>
            销售趋势
          </h3>
          <div class="chart-tabs">
            <button
              v-for="period in ['近7天', '近30天', '本年']"
              :key="period"
              :class="['tab-btn', { active: salesPeriod === period }]"
              @click="salesPeriod = period; loadSalesTrend()"
            >{{ period }}</button>
          </div>
        </div>
        <div class="chart-container">
          <div ref="salesChartRef" class="chart"></div>
        </div>
      </div>

      <div class="chart-card glass-card small order-status-card">
        <div class="chart-header">
          <h3>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21.21 15.89A10 10 0 1 1 8 2.83"></path>
              <path d="M22 12A10 10 0 0 0 12 2v10z"></path>
            </svg>
            订单状态分布
          </h3>
        </div>
        <div class="chart-container">
          <div ref="orderPieChartRef" class="chart"></div>
        </div>
      </div>

      <div class="chart-card glass-card small category-dist-card">
        <div class="chart-header">
          <h3>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
              <line x1="3" y1="9" x2="21" y2="9"></line>
              <line x1="9" y1="21" x2="9" y2="9"></line>
            </svg>
            商品类目占比
          </h3>
        </div>
        <div class="chart-container">
          <div ref="categoryPieChartRef" class="chart"></div>
        </div>
      </div>

      <div class="chart-card glass-card hot-products-card">
        <div class="chart-header">
          <h3>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
              <polyline points="17 8 12 3 7 8"></polyline>
              <line x1="12" y1="3" x2="12" y2="15"></line>
            </svg>
            热销商品 TOP 10
          </h3>
        </div>
        <div class="products-grid">
          <div v-if="!databoardData || !databoardData.topProducts || databoardData.topProducts.length === 0" class="empty-state">
            <span>暂无数据</span>
          </div>
          <div v-else class="product-card" v-for="(product, index) in databoardData.topProducts.slice(0, 10)" :key="index">
            <div class="rank-badge" :class="'rank-' + (index + 1)">
              <span>{{ index + 1 }}</span>
            </div>
            <img :src="product.image" :alt="product.name" class="product-card-image" />
            <div class="product-card-info">
              <span class="product-card-name">{{ product.name }}</span>
              <span class="product-card-sales">销量：{{ product.sales }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="chart-card glass-card price-dist-card">
        <div class="chart-header">
          <h3>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="12" y1="1" x2="12" y2="23"></line>
              <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path>
            </svg>
            客单价分布
          </h3>
        </div>
        <div class="chart-container">
          <div ref="priceDistChartRef" class="chart"></div>
        </div>
      </div>
    </div>

    <div class="bottom-section">
      <div class="content-card glass-card alert-card" v-if="lowStockProducts.length > 0">
        <div class="card-header-custom warning">
          <div class="header-title">
            <svg class="title-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path>
              <line x1="12" y1="9" x2="12" y2="13"></line>
              <line x1="12" y1="17" x2="12.01" y2="17"></line>
            </svg>
            <h3>库存预警</h3>
            <span class="alert-count">{{ lowStockProducts.length }} 件商品</span>
          </div>
          <el-button type="primary" text @click="$router.push('/seller/products?lowStock=true')">查看全部</el-button>
        </div>
        <div class="alert-list">
          <div v-for="item in lowStockProducts.slice(0, 5)" :key="item.id" class="alert-item" @click="goToProduct(item.id)">
            <img :src="item.mainImage || item.image" :alt="item.name" class="alert-img" />
            <div class="alert-info">
              <span class="alert-name">{{ item.name }}</span>
              <span class="alert-stock">剩余 {{ item.stock }} 件</span>
            </div>
            <el-tag type="danger" effect="dark" size="small">立即补货</el-tag>
          </div>
        </div>
      </div>

      <div class="content-card glass-card orders-card">
        <div class="card-header-custom">
          <div class="header-title">
            <svg class="title-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"></circle>
              <polyline points="12 6 12 12 16 14"></polyline>
            </svg>
            <h3>最新订单</h3>
          </div>
          <el-button type="primary" text @click="$router.push('/seller/orders')">查看全部</el-button>
        </div>
        <div class="orders-list" v-if="recentOrders.length > 0">
          <div v-for="order in recentOrders.slice(0, 5)" :key="order.id" class="order-item">
            <div class="order-info">
              <span class="order-no">{{ order.orderNo }}</span>
              <span class="order-time">{{ formatTime(order.createdAt) }}</span>
            </div>
            <div class="order-details">
              <span class="order-amount">¥{{ order.totalAmount }}</span>
              <el-tag size="small" type="warning">待发货</el-tag>
            </div>
          </div>
        </div>
        <div class="empty-state" v-else>
          <svg class="empty-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
            <polyline points="22 4 12 14.01 9 11.01"></polyline>
          </svg>
          <span>暂无待处理订单</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import request from '@/utils/request'

const router = useRouter()
const sellerInfo = ref({})
const lowStockProducts = ref([])
const recentOrders = ref([])
const databoardData = ref(null)

let salesChart = null
let orderPieChart = null
let categoryPieChart = null
let priceDistChart = null

const salesChartRef = ref(null)
const orderPieChartRef = ref(null)
const categoryPieChartRef = ref(null)
const priceDistChartRef = ref(null)

const salesPeriod = ref('近7天')

const timeGreeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜里好'
})

const quickStats = computed(() => {
  if (!databoardData.value) {
    return [
      { label: '总销售额', value: '¥0', icon: '<line x1="12" y1="1" x2="12" y2="23"></line><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path>', color: '#000000', bgColor: 'rgba(0, 0, 0, 0.1)', trend: 0 },
      { label: '总订单数', value: '0', icon: '<path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"></path><line x1="3" y1="6" x2="21" y2="6"></line>', color: '#f56c6c', bgColor: 'rgba(245, 108, 108, 0.1)', trend: 0 },
      { label: '待发货', value: '0', icon: '<circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline>', color: '#f59e0b', bgColor: 'rgba(245, 158, 11, 0.1)', trend: 0 },
      { label: '今日订单', value: '0', icon: '<path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path><circle cx="12" cy="12" r="3"></circle>', color: '#22c55e', bgColor: 'rgba(34, 197, 94, 0.1)', trend: 0 }
    ]
  }
  const d = databoardData.value
  return [
    {
      label: '总销售额',
      value: '¥' + formatNumber(d.totalSales || 0),
      icon: '<line x1="12" y1="1" x2="12" y2="23"></line><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path>',
      color: '#000000',
      bgColor: 'rgba(0, 0, 0, 0.1)',
      trend: d.weekSales && d.totalSales ? Math.round((d.weekSales / d.totalSales) * 100) : 0
    },
    {
      label: '总订单数',
      value: formatNumber(d.totalOrders || 0),
      icon: '<path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"></path><line x1="3" y1="6" x2="21" y2="6"></line>',
      color: '#f56c6c',
      bgColor: 'rgba(245, 108, 108, 0.1)',
      trend: 0
    },
    {
      label: '待发货',
      value: formatNumber(d.pendingOrders || 0),
      icon: '<circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline>',
      color: '#f59e0b',
      bgColor: 'rgba(245, 158, 11, 0.1)',
      trend: 0
    },
    {
      label: '今日订单',
      value: formatNumber(d.todayOrders || 0),
      icon: '<path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path><circle cx="12" cy="12" r="3"></circle>',
      color: '#22c55e',
      bgColor: 'rgba(34, 197, 94, 0.1)',
      trend: 0
    }
  ]
})

const formatNumber = (num) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  }
  return num.toLocaleString()
}

const initSalesChart = () => {
  if (!salesChartRef.value) return
  
  if (!salesChart) {
    salesChart = echarts.init(salesChartRef.value)
  }

  let labels = []
  let salesData = []
  let ordersData = []

  console.log('databoardData:', databoardData.value)

  if (databoardData.value) {
    const trend = salesPeriod.value === '近7天'
      ? databoardData.value.salesTrendWeek
      : databoardData.value.salesTrendMonth

    console.log('trend:', trend)

    if (trend) {
      labels = trend.labels || []
      salesData = trend.sales || []
      ordersData = trend.orders || []
    }
  }

  console.log('salesData:', salesData)
  console.log('ordersData:', ordersData)

  if (labels.length === 0) {
    if (salesPeriod.value === '近7天') {
      for (let i = 6; i >= 0; i--) {
        const d = new Date()
        d.setDate(d.getDate() - i)
        labels.push((d.getMonth() + 1) + '/' + d.getDate())
        salesData.push(0)
        ordersData.push(0)
      }
    } else if (salesPeriod.value === '近30天') {
      for (let i = 29; i >= 0; i--) {
        const d = new Date()
        d.setDate(d.getDate() - i)
        labels.push((d.getMonth() + 1) + '/' + d.getDate())
        salesData.push(0)
        ordersData.push(0)
      }
    } else {
      const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
      const currentMonth = new Date().getMonth()
      for (let i = 0; i <= currentMonth; i++) {
        labels.push(months[i])
        salesData.push(0)
        ordersData.push(0)
      }
    }
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: 'rgba(0, 0, 0, 0.1)',
      borderWidth: 1,
      textStyle: { color: '#000' },
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['销售额', '订单数'],
      bottom: 0,
      textStyle: { color: 'rgba(0, 0, 0, 0.5)' }
    },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: labels,
      axisLine: { lineStyle: { color: 'rgba(0, 0, 0, 0.1)' } },
      axisLabel: { color: 'rgba(0, 0, 0, 0.5)' }
    },
    yAxis: [
      {
        type: 'value',
        name: '销售额',
        axisLine: { lineStyle: { color: '#000' } },
        axisLabel: { color: 'rgba(0, 0, 0, 0.5)', formatter: val => '¥' + (val >= 1000 ? (val / 1000).toFixed(0) + 'k' : val) }
      },
      {
        type: 'value',
        name: '订单数',
        axisLine: { lineStyle: { color: '#f56c6c' } },
        axisLabel: { color: 'rgba(0, 0, 0, 0.5)' }
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'bar',
        data: salesData,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#000' },
            { offset: 1, color: '#666' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '35%'
      },
      {
        name: '订单数',
        type: 'bar',
        yAxisIndex: 1,
        data: ordersData,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#f56c6c' },
            { offset: 1, color: '#f59e0b' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '35%'
      }
    ]
  }
  salesChart.setOption(option, true)
}

const initOrderPieChart = () => {
  if (!orderPieChartRef.value) return
  
  if (!orderPieChart) {
    orderPieChart = echarts.init(orderPieChartRef.value)
  }

  console.log('orderStatusDist:', databoardData.value?.orderStatusDist)

  let pieData = []
  if (databoardData.value && databoardData.value.orderStatusDist) {
    const dist = databoardData.value.orderStatusDist
    pieData.push({ value: dist.pending || 0, name: '待发货', itemStyle: { color: '#f59e0b' } })
    pieData.push({ value: dist.completed || 0, name: '已完成', itemStyle: { color: '#22c55e' } })
    pieData.push({ value: dist.cancelled || 0, name: '已取消', itemStyle: { color: 'rgba(0, 0, 0, 0.3)' } })
    if (dist.other) pieData.push({ value: dist.other, name: '其他', itemStyle: { color: '#3b82f6' } })
  } else {
    pieData = [
      { value: 0, name: '待发货', itemStyle: { color: '#f59e0b' } },
      { value: 0, name: '已完成', itemStyle: { color: '#22c55e' } },
      { value: 0, name: '已取消', itemStyle: { color: 'rgba(0, 0, 0, 0.3)' } }
    ]
  }

  console.log('order pieData:', pieData)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: 'rgba(0, 0, 0, 0.1)',
      textStyle: { color: '#000' }
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: 'rgba(0, 0, 0, 0.5)' }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: { show: true, fontSize: 14, fontWeight: 'bold' }
      },
      data: pieData
    }]
  }
  orderPieChart.setOption(option, true)
}

const initCategoryPieChart = () => {
  if (!categoryPieChartRef.value) return
  
  if (!categoryPieChart) {
    categoryPieChart = echarts.init(categoryPieChartRef.value)
  }

  console.log('categoryDist:', databoardData.value?.categoryDist)

  let pieData = []
  const colors = ['#000', '#f56c6c', '#f59e0b', '#22c55e', 'rgba(0, 0, 0, 0.3)']
  if (databoardData.value && databoardData.value.categoryDist && databoardData.value.categoryDist.categories) {
    databoardData.value.categoryDist.categories.forEach((cat, idx) => {
      pieData.push({
        value: cat.value,
        name: cat.name || '类目 ' + cat.id,
        itemStyle: { color: colors[idx % colors.length] }
      })
    })
  }

  console.log('category pieData:', pieData)

  if (pieData.length === 0) {
    pieData = [
      { value: 0, name: '暂无数据', itemStyle: { color: 'rgba(0, 0, 0, 0.3)' } }
    ]
  }

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: 'rgba(0, 0, 0, 0.1)',
      textStyle: { color: '#000' }
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: 'rgba(0, 0, 0, 0.5)' }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['35%', '50%'],
      roseType: 'radius',
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      data: pieData
    }]
  }
  categoryPieChart.setOption(option, true)
}

const initPriceDistChart = () => {
  if (!priceDistChartRef.value) return
  
  if (!priceDistChart) {
    priceDistChart = echarts.init(priceDistChartRef.value)
  }

  console.log('priceDist:', databoardData.value?.priceDist)

  const allRanges = ['0-30元', '30-50元', '50-80元', '80-120元', '120-200元', '200-350元', '350-500元', '500-800元', '800-1200元', '1200元以上']
  const colors = ['#000', '#374151', '#6b7280', '#9ca3af', '#f59e0b', '#ea580c', '#dc2626', '#f56c6c', '#ec4899', '#db2777']
  
  let barData = allRanges.map((name, idx) => ({
    value: 0,
    name: name,
    itemStyle: { color: colors[idx] }
  }))

  if (databoardData.value && databoardData.value.priceDist && databoardData.value.priceDist.ranges) {
    databoardData.value.priceDist.ranges.forEach((item) => {
      const idx = allRanges.indexOf(item.name)
      if (idx !== -1) {
        barData[idx].value = item.value
      }
    })
  }

  console.log('price barData:', barData)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: 'rgba(0, 0, 0, 0.1)',
      textStyle: { color: '#000' }
    },
    grid: { left: '3%', right: '3%', bottom: '12%', top: '8%', containLabel: true },
    xAxis: {
      type: 'category',
      data: barData.map(item => item.name),
      axisLine: { lineStyle: { color: 'rgba(0, 0, 0, 0.1)' } },
      axisLabel: { color: 'rgba(0, 0, 0, 0.5)', fontSize: 10, rotate: 30 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: 'rgba(0, 0, 0, 0.5)' },
      splitLine: { lineStyle: { color: 'rgba(0, 0, 0, 0.05)' } }
    },
    series: [{
      type: 'bar',
      data: barData,
      barWidth: '70%',
      itemStyle: {
        borderRadius: [4, 4, 0, 0]
      }
    }]
  }
  priceDistChart.setOption(option, true)
}

const loadSalesTrend = () => {
  if (salesChart) {
    initSalesChart()
  }
}

const loadAllData = async () => {
  try {
    const res = await request({ url: '/seller/info', method: 'get' })
    sellerInfo.value = res.data || {}
  } catch (e) {
    console.error(e)
  }

  try {
    const databoardRes = await request({ url: '/seller/dashboard/databoard', method: 'get' })
    databoardData.value = databoardRes.data || null
    
    setTimeout(() => {
      initSalesChart()
      initOrderPieChart()
      initCategoryPieChart()
      initPriceDistChart()
    }, 50)
  } catch (e) {
    console.error(e)
  }

  try {
    const res = await request({
      url: '/seller/products',
      method: 'get',
      params: { page: 1, size: 5, lowStock: true }
    })
    lowStockProducts.value = res.data.records || []
  } catch (e) {
    console.error(e)
  }

  try {
    const res = await request({
      url: '/seller/orders',
      method: 'get',
      params: { page: 1, size: 5 }
    })
    recentOrders.value = res.data.records || []
  } catch (e) {
    console.error(e)
  }
}

const goToProduct = (id) => {
  router.push(`/seller/products?edit=${id}`)
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

const handleResize = () => {
  salesChart?.resize()
  orderPieChart?.resize()
  categoryPieChart?.resize()
  priceDistChart?.resize()
}

onMounted(() => {
  const info = localStorage.getItem('sellerInfo')
  if (info) {
    sellerInfo.value = JSON.parse(info)
  }

  loadAllData()

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  salesChart?.dispose()
  orderPieChart?.dispose()
  categoryPieChart?.dispose()
  priceDistChart?.dispose()
})
</script>

<style scoped>
.seller-dashboard {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 0;
  font-size: 26px;
  font-weight: 700;
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
}

.page-icon {
  width: 32px;
  height: 32px;
  color: var(--color-text-primary);
}

.page-subtitle {
  margin: 0;
  font-size: 14px;
  color: var(--color-text-tertiary);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  padding: 24px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all var(--transition-fast);
  cursor: pointer;
}

.stat-card:hover {
  transform: translateY(-4px);
  background: var(--color-bg-glass-hover);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon svg {
  width: 26px;
  height: 26px;
  color: #fff;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 800;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-tertiary);
  font-weight: 500;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 500;
  padding: 4px 8px;
  border-radius: var(--radius-sm);
}

.stat-trend svg {
  width: 14px;
  height: 14px;
}

.stat-trend.up {
  color: #22c55e;
  background: rgba(34, 197, 94, 0.1);
}

.stat-trend.down {
  color: #f56c6c;
  background: rgba(245, 108, 108, 0.1);
}

.charts-grid {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr;
  grid-template-rows: auto auto;
  gap: 16px;
}

.chart-card {
  border-radius: var(--radius-lg);
  padding: 20px;
}

.sales-trend-card {
  grid-row: 1;
  grid-column: 1;
}

.hot-products-card {
  grid-row: 2;
  grid-column: 1;
}

.price-dist-card {
  grid-row: 1;
  grid-column: 2 / span 2;
}

.order-status-card {
  grid-row: 2;
  grid-column: 2;
}

.category-dist-card {
  grid-row: 2;
  grid-column: 3;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.chart-header h3 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
}

.chart-header h3 svg {
  width: 18px;
  height: 18px;
  color: var(--color-text-primary);
}

.chart-tabs {
  display: flex;
  gap: 4px;
  background: var(--color-bg-glass);
  padding: 4px;
  border-radius: var(--radius-md);
}

.tab-btn {
  padding: 6px 12px;
  border: none;
  background: transparent;
  border-radius: var(--radius-sm);
  font-size: 12px;
  color: var(--color-text-tertiary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.tab-btn:hover {
  color: var(--color-text-primary);
}

.tab-btn.active {
  background: var(--color-bg-secondary);
  color: var(--color-text-primary);
  box-shadow: var(--shadow-sm);
}

.chart-container {
  position: relative;
}

.chart {
  width: 100%;
  height: 280px;
}

.chart-card.small .chart {
  height: 200px;
}

.bottom-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.content-card {
  border-radius: var(--radius-lg);
  padding: 20px;
}

.card-header-custom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-header-custom.warning .header-title {
  color: #f56c6c;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title-icon {
  width: 20px;
  height: 20px;
  color: var(--color-text-primary);
}

.header-title h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.alert-count {
  font-size: 12px;
  color: #f56c6c;
  background: rgba(245, 108, 108, 0.1);
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  margin-left: 8px;
}

.alert-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.alert-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(245, 108, 108, 0.05);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.alert-item:hover {
  background: rgba(245, 108, 108, 0.1);
  transform: translateX(4px);
}

.alert-img {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-sm);
  object-fit: cover;
  background: var(--color-bg-tertiary);
}

.alert-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.alert-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.alert-stock {
  font-size: 12px;
  color: #f56c6c;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.order-item:hover {
  background: var(--color-bg-glass);
  transform: translateX(4px);
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-no {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
  font-family: 'Courier New', monospace;
}

.order-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.order-details {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.order-amount {
  font-size: 14px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 32px;
  color: #22c55e;
}

.empty-icon {
  width: 48px;
  height: 48px;
  opacity: 0.5;
}

.empty-state span {
  font-size: 14px;
}

@media (max-width: 1400px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .charts-grid {
    grid-template-columns: 1fr 1fr;
  }
  .sales-trend-card {
    grid-column: span 2;
    grid-row: 1;
  }
  .hot-products-card {
    grid-column: 1;
    grid-row: 2;
  }
  .price-dist-card {
    grid-column: 2;
    grid-row: 2;
  }
  .order-status-card,
  .category-dist-card {
    grid-row: 3;
  }
  .order-status-card {
    grid-column: 1;
  }
  .category-dist-card {
    grid-column: 2;
  }
}

@media (max-width: 1000px) {
  .charts-grid {
    grid-template-columns: 1fr;
  }
  .sales-trend-card,
  .hot-products-card,
  .price-dist-card,
  .order-status-card,
  .category-dist-card {
    grid-column: 1;
  }
  .price-dist-card {
    grid-row: 3;
  }
  .order-status-card {
    grid-row: 4;
  }
  .category-dist-card {
    grid-row: 5;
  }
  .bottom-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  max-height: 280px;
  overflow-y: auto;
  padding-right: 4px;
}

.products-grid::-webkit-scrollbar {
  width: 6px;
}

.products-grid::-webkit-scrollbar-track {
  background: transparent;
}

.products-grid::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.1);
  border-radius: 3px;
}

.products-grid::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.2);
}

.product-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 12px;
  background: var(--color-bg-secondary);
  border-radius: 16px;
  transition: all var(--transition-fast);
  cursor: pointer;
}

.product-card:hover {
  background: var(--color-bg-glass-hover);
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.product-card .rank-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  z-index: 1;
}

.product-card-image {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  object-fit: cover;
}

.product-card-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  width: 100%;
  text-align: center;
}

.product-card-name {
  font-size: 12px;
  font-weight: 600;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  width: 100%;
}

.product-card-sales {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.rank-badge {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 800;
  font-size: 14px;
  color: #fff;
  flex-shrink: 0;
}

.rank-badge.rank-1 {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
}

.rank-badge.rank-2 {
  background: linear-gradient(135deg, #94a3b8 0%, #64748b 100%);
}

.rank-badge.rank-3 {
  background: linear-gradient(135deg, #d97706 0%, #b45309 100%);
}

.rank-badge:not(.rank-1):not(.rank-2):not(.rank-3) {
  background: var(--color-text-tertiary);
  font-size: 12px;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: var(--color-bg-secondary);
  border-radius: 12px;
  transition: all var(--transition-fast);
  cursor: pointer;
}

.order-item:hover {
  background: var(--color-bg-glass-hover);
  transform: translateX(4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-no {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
  font-family: 'Courier New', monospace;
}

.order-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.order-details {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.order-amount {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
}
</style>
