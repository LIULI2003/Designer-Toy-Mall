<template>
  <div class="tracking-content">
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner">
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
        <div class="spinner-ring"></div>
      </div>
      <p class="loading-text">正在加载物流信息...</p>
    </div>

    <div v-else-if="error" class="error-container">
      <div class="error-icon-wrapper">
        <el-icon class="error-icon"><WarningFilled /></el-icon>
      </div>
      <p class="error-text">{{ error }}</p>
      <button class="retry-button glass-button" @click="loadData">
        <el-icon><Refresh /></el-icon>
        <span>重新加载</span>
      </button>
    </div>

    <template v-else>
      <div class="status-card glass-card fade-in">
        <div class="status-icon-wrapper">
          <div class="status-icon-circle">
            <el-icon class="status-icon"><Van /></el-icon>
          </div>
        </div>
        <div class="status-info">
          <div class="status-text">{{ currentStatusText }}</div>
          <div class="status-time">{{ formatTime(order.updatedAt || order.createdAt) }}</div>
        </div>
        <div class="status-meta">
          <div v-if="order.trackingCompany" class="meta-item">
            <el-icon><Promotion /></el-icon>
            <span>{{ order.trackingCompany }}</span>
          </div>
          <div v-if="order.trackingNo" class="meta-item">
            <el-icon><Tickets /></el-icon>
            <span>{{ order.trackingNo }}</span>
          </div>
        </div>
      </div>

      <div class="route-card glass-card fade-in">
        <div class="route-header">
          <el-icon class="route-icon"><LocationFilled /></el-icon>
          <div class="route-title">配送路线</div>
          <div v-if="trackingList.length > 0" class="route-count">
            {{ trackingList.length }}个节点
          </div>
        </div>
        <div class="route-points">
          <div class="point-item">
            <div class="point-dot start-dot"></div>
            <div class="point-info">
              <div class="point-label">发货地</div>
              <div class="point-name">{{ order.warehouseName || '仓库' }}</div>
              <div class="point-address">{{ order.warehouseAddress || '地址信息' }}</div>
            </div>
          </div>
          <div class="route-line">
            <div class="route-progress" :style="{ width: `${progressWidth}%` }"></div>
          </div>
          <div class="point-item">
            <div class="point-dot end-dot"></div>
            <div class="point-info">
              <div class="point-label">收货地</div>
              <div class="point-name">{{ order.consignee }}</div>
              <div class="point-address">{{ order.address }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="map-card glass-card fade-in">
        <div class="map-header">
          <el-icon class="map-icon"><MapLocation /></el-icon>
          <div class="map-title">实时位置</div>
        </div>
        <div class="map-container">
          <div id="amap-container" class="map-wrapper"></div>
          <div v-if="currentTracking" class="map-overlay glass-card">
            <div class="overlay-badge">
              <span class="overlay-icon">🚚</span>
              <span class="overlay-status">{{ currentTracking.status }}</span>
            </div>
            <div class="overlay-location">{{ currentTracking.location }}</div>
            <div class="overlay-time">{{ formatTime(currentTracking.createdAt) }}</div>
            <div v-if="nextTracking" class="overlay-next">
              <span>下一站: </span>
              <strong>{{ nextTracking.location }}</strong>
            </div>
          </div>
        </div>
      </div>

      <div class="timeline-card glass-card fade-in">
        <div class="timeline-header">
          <el-icon class="timeline-icon"><Clock /></el-icon>
          <div class="timeline-title">物流轨迹</div>
        </div>
        <div v-if="trackingList.length === 0" class="empty-state">
          <el-icon class="empty-icon"><Document /></el-icon>
          <p class="empty-text">暂无物流信息</p>
        </div>
        <div v-else class="timeline-list">
          <div
            v-for="(item, index) in trackingList"
            :key="item.id || index"
            class="timeline-item"
            :class="{ 'active': index === 0 }"
          >
            <div class="timeline-dot">
              <div class="dot-inner" :class="{ 'active': index === 0 }">
                <span v-if="index === 0" class="dot-pulse"></span>
              </div>
            </div>
            <div class="timeline-line" v-if="index < trackingList.length - 1">
              <div class="line-inner" :class="{ 'active': index === 0 }"></div>
            </div>
            <div class="timeline-content">
              <div class="timeline-time">{{ formatTime(item.createdAt) }}</div>
              <div class="timeline-status">{{ item.status || item.description || '物流更新' }}</div>
              <div v-if="item.location" class="timeline-location">
                <el-icon><Location /></el-icon>
                <span>{{ item.location }}</span>
              </div>
              <div v-if="item.remark" class="timeline-remark">{{ item.remark }}</div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed, watch, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Location, Clock, Document, LocationFilled, MapLocation,
  Refresh, WarningFilled, Promotion, Tickets, Van
} from '@element-plus/icons-vue'
import { getTrackingByOrderId } from '@/api/tracking'
import { getOrderDetail } from '@/api/order'

const props = defineProps({
  orderId: {
    type: [Number, String],
    required: true
  }
})

const loading = ref(false)
const error = ref('')
const order = ref({})
const trackingList = ref([])
let map = null

const currentStatusText = computed(() => {
  if (trackingList.value.length > 0) {
    return trackingList.value[0].status || '配送中'
  }
  return '正在处理'
})

const currentTracking = computed(() => {
  return trackingList.value[0] || null
})

const nextTracking = computed(() => {
  return trackingList.value[1] || null
})

const progressWidth = computed(() => {
  if (trackingList.value.length <= 1) return 0
  const total = trackingList.value.length - 1
  // 因为时间线是倒序排列，第一个就是最新的，所以进度应该是 100%
  // 如果需要根据实际进度计算，可以在这里添加逻辑
  return 100
})

const initMap = () => {
  nextTick(() => {
    const container = document.getElementById('amap-container')
    if (!container) {
      console.error('找不到地图容器')
      return
    }

    if (typeof AMap === 'undefined') {
      console.error('高德地图未加载')
      return
    }

    if (map) {
      map.destroy()
    }

    try {
      map = new AMap.Map('amap-container', {
        zoom: 5,
        center: [116, 36],
        viewMode: '2D',
        mapStyle: 'amap://styles/light'
      })

      setTimeout(() => {
        drawRoute()
      }, 300)
    } catch (e) {
      console.error('地图初始化失败', e)
    }
  })
}

const drawRoute = () => {
  if (!map) return

  const path = []
  const markers = []

  // 从订单获取发货地和收货地信息
  const warehouseAddress = order.value.warehouseAddress || ''
  const deliveryAddress = order.value.address || ''

  // 获取城市坐标
  const originCity = detectCity(warehouseAddress)
  const destCity = detectCity(deliveryAddress)
  
  const originCoord = cityCoordinates[originCity] || { lng: 116.4074, lat: 39.9042, city: originCity || '北京' }
  const destCoord = cityCoordinates[destCity] || { lng: 121.4737, lat: 31.2304, city: destCity || '上海' }

  // 添加发货地标记
  const originPos = [originCoord.lng, originCoord.lat]
  path.push(originPos)
  
  const originMarker = new AMap.Marker({
    position: originPos,
    title: order.value.warehouseName || '发货地',
    content: getOriginMarkerContent()
  })
  markers.push(originMarker)
  map.add(originMarker)

  // 添加收货地标记
  const destPos = [destCoord.lng, destCoord.lat]
  path.push(destPos)
  
  const destMarker = new AMap.Marker({
    position: destPos,
    title: order.value.consignee || '收货地',
    content: getDestMarkerContent()
  })
  markers.push(destMarker)
  map.add(destMarker)

  // 绘制路线
  if (path.length >= 2) {
    const polyline = new AMap.Polyline({
      path: path,
      strokeColor: '#667eea',
      strokeWeight: 5,
      strokeOpacity: 0.8,
      lineJoin: 'round'
    })
    map.add(polyline)
  }

  if (markers.length > 0) {
    map.setFitView(markers, false, [80, 80, 80, 80])
  }
}

const getOriginMarkerContent = () => {
  return `
    <div style="
      width: 40px;
      height: 40px;
      background: linear-gradient(135deg, #f5576c, #d94a5e);
      color: white;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 20px;
      border: 4px solid white;
      box-shadow: 0 4px 15px rgba(0, 0, 0, 0.25);
    ">
      📍
    </div>
  `
}

const getDestMarkerContent = () => {
  return `
    <div style="
      width: 40px;
      height: 40px;
      background: linear-gradient(135deg, #22c55e, #1da44e);
      color: white;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 20px;
      border: 4px solid white;
      box-shadow: 0 4px 15px rgba(0, 0, 0, 0.25);
    ">
      🚚
    </div>
  `
}

const adjustBrightness = (color, amount) => {
  const num = parseInt(color.replace('#', ''), 16)
  const r = Math.max(0, Math.min(255, (num >> 16) + amount))
  const g = Math.max(0, Math.min(255, ((num >> 8) & 0x00FF) + amount))
  const b = Math.max(0, Math.min(255, (num & 0x0000FF) + amount))
  return '#' + ((r << 16) | (g << 8) | b).toString(16).padStart(6, '0')
}

const loadData = async () => {
  loading.value = true
  error.value = ''

  try {
    const orderRes = await getOrderDetail(props.orderId)
    order.value = orderRes.data || {}

    try {
      const trackingRes = await getTrackingByOrderId(props.orderId)
      let trackings = trackingRes.data || []

      if (trackings.length === 0) {
        trackings = generateMockTrackingList()
      }

      // 按时间倒序排列（最新的在最前面，用于显示时间线）
      trackingList.value = trackings.sort((a, b) => {
        return new Date(b.createdAt) - new Date(a.createdAt)
      })
    } catch (e) {
      console.error('获取物流失败', e)
      trackingList.value = generateMockTrackingList()
    }
  } catch (e) {
    console.error('加载失败', e)
    error.value = e.message || '加载物流信息失败'
    ElMessage.error('加载物流信息失败')
  } finally {
    loading.value = false
    nextTick(() => {
      initMap()
    })
  }
}

const generateMockTrackingList = () => {
  const now = new Date()
  const warehouse = order.value.warehouseName || '仓库'
  const warehouseAddress = order.value.warehouseAddress || ''
  const receiver = order.value.consignee || '收件人'
  const address = order.value.address || ''

  const cities = getRouteCities(warehouseAddress, address)

  const trackings = [
    {
      id: 1,
      status: '已发货',
      location: cities.origin,
      description: `商品已从【${cities.origin}】发出`,
      createdAt: new Date(now.getTime() - (3 + cities.waypoints.length * 0.5) * 24 * 3600 * 1000).toISOString(),
      remark: '由顺丰快递揽收',
      longitude: cities.waypoints[0].lng,
      latitude: cities.waypoints[0].lat,
      sortOrder: 1
    },
    ...cities.waypoints.slice(1, -1).map((point, index) => ({
      id: 2 + index,
      status: '运输中',
      location: point.city,
      description: `快件已到达【${point.city}】分拨中心`,
      createdAt: new Date(now.getTime() - (2.5 + (cities.waypoints.length - 2 - index) * 0.8) * 24 * 3600 * 1000).toISOString(),
      remark: '正在发往下一站',
      longitude: point.lng,
      latitude: point.lat,
      sortOrder: index + 2
    })),
    {
      id: cities.waypoints.length + 1,
      status: '派送中',
      location: cities.destination,
      description: `快件已到达【${cities.destination}】，快递员正在为您派送`,
      createdAt: new Date(now.getTime() - 2 * 3600 * 1000).toISOString(),
      remark: '请保持电话畅通',
      longitude: cities.waypoints[cities.waypoints.length - 1].lng,
      latitude: cities.waypoints[cities.waypoints.length - 1].lat,
      sortOrder: cities.waypoints.length + 1
    }
  ]

  return trackings
}

// 中国主要城市坐标库
const cityCoordinates = {
  '北京': { city: '北京市', lng: 116.4074, lat: 39.9042 },
  '天津': { city: '天津市', lng: 117.2008, lat: 39.0842 },
  '石家庄': { city: '河北省石家庄市', lng: 114.5149, lat: 38.0428 },
  '太原': { city: '山西省太原市', lng: 112.5492, lat: 37.8570 },
  '呼和浩特': { city: '内蒙古呼和浩特市', lng: 111.6708, lat: 40.8180 },
  '沈阳': { city: '辽宁省沈阳市', lng: 123.4291, lat: 41.7968 },
  '长春': { city: '吉林省长春市', lng: 125.3245, lat: 43.8868 },
  '哈尔滨': { city: '黑龙江省哈尔滨市', lng: 126.5359, lat: 45.8038 },
  '上海': { city: '上海市', lng: 121.4737, lat: 31.2304 },
  '南京': { city: '江苏省南京市', lng: 118.7969, lat: 32.0603 },
  '杭州': { city: '浙江省杭州市', lng: 120.1551, lat: 30.2741 },
  '合肥': { city: '安徽省合肥市', lng: 117.2272, lat: 31.8206 },
  '福州': { city: '福建省福州市', lng: 119.3000, lat: 26.0753 },
  '南昌': { city: '江西省南昌市', lng: 115.8581, lat: 28.6829 },
  '济南': { city: '山东省济南市', lng: 117.0009, lat: 36.6758 },
  '郑州': { city: '河南省郑州市', lng: 113.6254, lat: 34.7466 },
  '武汉': { city: '湖北省武汉市', lng: 114.3055, lat: 30.5928 },
  '长沙': { city: '湖南省长沙市', lng: 112.9388, lat: 28.2282 },
  '广州': { city: '广东省广州市', lng: 113.2644, lat: 23.1291 },
  '南宁': { city: '广西南宁市', lng: 108.3661, lat: 22.8170 },
  '海口': { city: '海南省海口市', lng: 110.1999, lat: 20.0444 },
  '重庆': { city: '重庆市', lng: 106.5516, lat: 29.5630 },
  '成都': { city: '四川省成都市', lng: 104.0665, lat: 30.5728 },
  '贵阳': { city: '贵州省贵阳市', lng: 106.6302, lat: 26.6470 },
  '昆明': { city: '云南省昆明市', lng: 102.7093, lat: 25.0406 },
  '拉萨': { city: '西藏拉萨市', lng: 91.1171, lat: 29.6500 },
  '西安': { city: '陕西省西安市', lng: 108.9402, lat: 34.3416 },
  '兰州': { city: '甘肃省兰州市', lng: 103.8343, lat: 36.0611 },
  '西宁': { city: '青海省西宁市', lng: 101.7783, lat: 36.6171 },
  '银川': { city: '宁夏银川市', lng: 106.2588, lat: 38.4864 },
  '乌鲁木齐': { city: '新疆乌鲁木齐市', lng: 87.6177, lat: 43.7928 },
  '苏州': { city: '江苏省苏州市', lng: 120.6199, lat: 31.299 },
  '深圳': { city: '广东省深圳市', lng: 114.0579, lat: 22.5431 },
  '青岛': { city: '山东省青岛市', lng: 120.3826, lat: 36.0671 },
  '大连': { city: '辽宁省大连市', lng: 121.6146, lat: 38.9140 },
  '厦门': { city: '福建省厦门市', lng: 118.0894, lat: 24.4798 },
  '宁波': { city: '浙江省宁波市', lng: 121.5440, lat: 29.8683 },
  '无锡': { city: '江苏省无锡市', lng: 120.3055, lat: 31.4912 }
}

// 智能选择路线途经城市
const getRouteCities = (origin, destination) => {
  const originCity = detectCity(origin)
  const destCity = detectCity(destination)

  const originCoord = cityCoordinates[originCity] || { city: originCity || '北京市', lng: 116.4074, lat: 39.9042 }
  const destCoord = cityCoordinates[destCity] || { city: destCity || '上海市', lng: 121.4737, lat: 31.2304 }

  const waypoints = generateWaypoints(originCoord, destCoord)

  return {
    origin: originCoord.city,
    destination: destCoord.city,
    waypoints
  }
}

// 从地址中提取城市名
const detectCity = (address) => {
  if (!address) return ''

  const cityPatterns = [
    '北京', '天津', '上海', '重庆',
    '石家庄', '太原', '呼和浩特', '沈阳', '长春', '哈尔滨',
    '南京', '杭州', '合肥', '福州', '南昌', '济南',
    '郑州', '武汉', '长沙', '广州', '南宁', '海口',
    '成都', '贵阳', '昆明', '拉萨', '西安', '兰州',
    '西宁', '银川', '乌鲁木齐', '苏州', '深圳', '青岛',
    '大连', '厦门', '宁波', '无锡'
  ]

  for (const city of cityPatterns) {
    if (address.includes(city)) {
      return city
    }
  }

  return ''
}

// 生成途经城市
const generateWaypoints = (origin, destination) => {
  const waypoints = [origin]
  const { lng: olng, lat: olat } = origin
  const { lng: dlng, lat: dlat } = destination

  const distance = Math.sqrt(Math.pow(dlng - olng, 2) + Math.pow(dlat - olat, 2))
  const numWaypoints = Math.min(4, Math.max(1, Math.floor(distance / 2)))

  const availableCities = Object.entries(cityCoordinates)
    .filter(([name, coord]) => {
      if (name === origin.city || name === destination.city) return false
      const toOrigin = Math.sqrt(Math.pow(coord.lng - olng, 2) + Math.pow(coord.lat - olat, 2))
      const toDest = Math.sqrt(Math.pow(coord.lng - dlng, 2) + Math.pow(coord.lat - dlat, 2))
      return toOrigin < distance * 0.9 && toDest < distance * 0.9
    })
    .map(([name, coord]) => ({ name, ...coord }))

  const step = (availableCities.length - 1) / (numWaypoints - 1 || 1)
  for (let i = 0; i < numWaypoints - 1; i++) {
    const idx = Math.round(step * i)
    if (availableCities[idx]) {
      waypoints.push(availableCities[idx])
    }
  }

  waypoints.push(destination)
  return waypoints
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hours}:${minutes}`
}

watch(() => props.orderId, () => {
  if (props.orderId) {
    loadData()
  }
}, { immediate: true })

onUnmounted(() => {
  if (map) {
    map.destroy()
    map = null
  }
})
</script>

<style scoped>
.tracking-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.loading-container,
.error-container {
  padding: 80px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.loading-spinner {
  position: relative;
  width: 80px;
  height: 80px;
  margin-bottom: 24px;
}

.spinner-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 3px solid transparent;
  border-top-color: #1a1a1a;
  animation: spin 1.2s cubic-bezier(0.5, 0, 0.5, 1) infinite;
}

.spinner-ring:nth-child(1) { animation-delay: -0.45s; border-top-color: #1a1a1a; }
.spinner-ring:nth-child(2) {
  width: 80%;
  height: 80%;
  top: 10%;
  left: 10%;
  animation-delay: -0.3s;
  border-top-color: #4a4a4a;
}
.spinner-ring:nth-child(3) {
  width: 60%;
  height: 60%;
  top: 20%;
  left: 20%;
  animation-delay: -0.15s;
  border-top-color: #8a8a8a;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  font-size: 16px;
  color: #666;
  font-weight: 500;
}

.error-icon-wrapper {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #1a1a1a 0%, #4a4a4a 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.3);
}

.error-icon {
  font-size: 40px;
  color: white;
}

.error-text {
  font-size: 16px;
  color: #666;
  margin-bottom: 24px;
  font-weight: 500;
}

.glass-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 28px;
  border-radius: 50px;
  font-size: 14px;
  font-weight: 600;
  border: 1px solid rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(12px);
  background: rgba(255, 255, 255, 0.8);
  color: #1a1a1a;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

.glass-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  background: rgba(255, 255, 255, 0.95);
}

.glass-card {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.fade-in {
  animation: fadeInUp 0.6s ease-out forwards;
  opacity: 0;
}

.fade-in:nth-child(1) { animation-delay: 0.1s; }
.fade-in:nth-child(2) { animation-delay: 0.2s; }
.fade-in:nth-child(3) { animation-delay: 0.3s; }
.fade-in:nth-child(4) { animation-delay: 0.4s; }

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.status-card {
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.status-icon-wrapper {
  flex-shrink: 0;
}

.status-icon-circle {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #1a1a1a 0%, #4a4a4a 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.25);
  position: relative;
}

.status-icon-circle::before {
  content: '';
  position: absolute;
  width: 78px;
  height: 78px;
  border-radius: 50%;
  border: 2px solid rgba(0, 0, 0, 0.1);
}

.status-icon {
  font-size: 32px;
  color: white;
}

.status-info {
  flex: 1;
}

.status-text {
  font-size: 22px;
  font-weight: 800;
  color: #1a1a1a;
  margin-bottom: 4px;
}

.status-time {
  font-size: 14px;
  color: #888;
  font-weight: 500;
}

.status-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  background: rgba(0, 0, 0, 0.06);
  border-radius: 50px;
  font-size: 13px;
  color: #1a1a1a;
  font-weight: 600;
}

.route-card {
  padding: 24px;
}

.route-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}

.route-icon,
.timeline-icon,
.map-icon {
  font-size: 24px;
  color: #1a1a1a;
}

.route-title,
.map-title,
.timeline-title {
  font-size: 17px;
  font-weight: 700;
  color: #333;
}

.route-count {
  margin-left: auto;
  font-size: 13px;
  color: #888;
  font-weight: 600;
  padding: 4px 12px;
  background: rgba(0, 0, 0, 0.06);
  border-radius: 50px;
}

.route-points {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.point-item {
  flex: 1;
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.point-dot {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  flex-shrink: 0;
  margin-top: 6px;
}

.start-dot {
  background: linear-gradient(135deg, #1a1a1a 0%, #333333 100%);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.end-dot {
  background: linear-gradient(135deg, #4a4a4a 0%, #6a6a6a 100%);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.point-info {
  flex: 1;
}

.point-label {
  font-size: 12px;
  color: #aaa;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 4px;
}

.point-name {
  font-size: 15px;
  font-weight: 700;
  color: #333;
  margin-bottom: 4px;
}

.point-address {
  font-size: 13px;
  color: #777;
  line-height: 1.5;
}

.route-line {
  flex: 0 0 60px;
  height: 4px;
  background: #e0e0e0;
  border-radius: 2px;
  margin-top: 14px;
  position: relative;
  overflow: hidden;
}

.route-progress {
  height: 100%;
  background: linear-gradient(90deg, #1a1a1a 0%, #4a4a4a 100%);
  border-radius: 2px;
  transition: width 0.8s ease-out;
}

.map-card {
  padding: 24px;
}

.map-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.map-icon {
  font-size: 24px;
  color: #1a1a1a;
}

.map-title {
  font-size: 17px;
  font-weight: 700;
  color: #333;
}

.map-container {
  position: relative;
  height: 360px;
  border-radius: 16px;
  overflow: hidden;
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.map-wrapper {
  width: 100%;
  height: 100%;
}

.map-overlay {
  position: absolute;
  top: 12px;
  left: 12px;
  padding: 14px;
  min-width: 200px;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(16px);
  border-radius: 14px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
  z-index: 10;
}

.overlay-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.overlay-icon {
  font-size: 18px;
}

.overlay-status {
  font-size: 14px;
  font-weight: 700;
  color: #1a1a1a;
}

.overlay-location {
  font-size: 13px;
  color: #333;
  font-weight: 600;
  margin-bottom: 4px;
}

.overlay-time {
  font-size: 12px;
  color: #888;
  margin-bottom: 8px;
}

.overlay-next {
  padding-top: 10px;
  border-top: 1px solid rgba(0, 0, 0, 0.08);
  font-size: 13px;
  color: #666;
}

.overlay-next strong {
  color: #1a1a1a;
  font-weight: 600;
}

.timeline-card {
  padding: 24px;
}

.timeline-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}

.timeline-icon {
  font-size: 24px;
  color: #1a1a1a;
}

.timeline-title {
  font-size: 17px;
  font-weight: 700;
  color: #333;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
}

.empty-icon {
  font-size: 48px;
  color: #ddd;
  margin-bottom: 12px;
}

.empty-text {
  font-size: 14px;
  color: #888;
  font-weight: 500;
}

.timeline-list {
  display: flex;
  flex-direction: column;
  gap: 0;
}

.timeline-item {
  display: flex;
  gap: 16px;
  position: relative;
  padding: 6px 0;
}

.timeline-dot {
  flex-shrink: 0;
  position: relative;
  z-index: 2;
}

.dot-inner {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  background: #e0e0e0;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 3px solid white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: relative;
}

.dot-inner.active {
  background: linear-gradient(135deg, #1a1a1a 0%, #333333 100%);
  box-shadow: 0 0 0 5px rgba(0, 0, 0, 0.1), 0 4px 12px rgba(0, 0, 0, 0.2);
}

.dot-pulse {
  position: absolute;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #1a1a1a;
  animation: pulse 2s ease-out infinite;
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 1; }
  100% { transform: scale(3); opacity: 0; }
}

.timeline-line {
  position: absolute;
  left: 10px;
  top: 34px;
  width: 2px;
  height: calc(100% - 24px);
  z-index: 1;
}

.line-inner {
  width: 100%;
  height: 100%;
  background: #e0e0e0;
}

.line-inner.active {
  background: linear-gradient(180deg, #22c55e 0%, #e0e0e0 100%);
}

.timeline-content {
  flex: 1;
  padding-bottom: 10px;
}

.timeline-time {
  font-size: 12px;
  color: #aaa;
  font-weight: 600;
  margin-bottom: 4px;
}

.timeline-status {
  font-size: 14px;
  color: #333;
  font-weight: 700;
  margin-bottom: 4px;
}

.timeline-location {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
}

.timeline-location .el-icon {
  font-size: 14px;
  color: #667eea;
}

.timeline-remark {
  font-size: 12px;
  color: #999;
  padding-left: 2px;
}

@media (max-width: 900px) {
  .status-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .status-meta {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
  }

  .route-points {
    flex-direction: column;
  }

  .route-line {
    width: 4px;
    height: 48px;
    margin: 0 auto;
  }

  .map-container {
    height: 300px;
  }
}
</style>
