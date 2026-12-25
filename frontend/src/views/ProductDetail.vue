<template>
  <div class="product-detail-page">
    <!-- Header -->
    <header class="header glass">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">Designer Toy Mall</span>
        </div>
        
        <button class="back-btn" @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </button>
      </div>
    </header>

    <!-- Main Content -->
    <main class="main" v-if="product">
      <div class="container main-content">
        <div class="product-layout">
          <!-- Image Section -->
          <div class="image-section">
            <div class="main-image-wrapper glass-card">
              <ProductImage :src="currentImage" :alt="product.name" />
            </div>
            <!-- Thumbnail Images -->
            <div class="thumbnail-list" v-if="imageList.length > 1">
              <div 
                v-for="(img, index) in imageList" 
                :key="index"
                class="thumbnail-item"
                :class="{ active: currentImageIndex === index }"
                @click="currentImageIndex = index"
              >
                <img :src="img" :alt="product.name + '-' + (index + 1)" />
              </div>
            </div>

            <!-- seller Card -->
            <div class="seller-card glass-card" v-if="sellerInfo.name">
              <div class="seller-header" @click="goToStore">
                <div class="seller-info">
                  <el-avatar :size="56" :src="sellerInfo.avatar" class="seller-avatar">
                    <el-icon v-if="!sellerInfo.avatar"><Shop /></el-icon>
                  </el-avatar>
                  <div class="seller-details">
                    <h4 class="seller-name">{{ sellerInfo.name }}</h4>
                    <div class="seller-meta">
                      <span class="seller-tag">
                        <el-icon><Collection /></el-icon>
                        {{ sellerInfo.productCount }}件商品
                      </span>
                      <span class="seller-rating">
                        <el-icon><Star /></el-icon>
                        {{ sellerInfo.rating }}分
                      </span>
                    </div>
                  </div>
                </div>
                <button class="btn-customer-service" @click.stop="handleChatWithSeller">
                  <el-icon><ChatDotRound /></el-icon>
                  客服
                </button>
              </div>
              <div class="seller-products" v-if="sellerProducts.length > 0">
                <div
                  v-for="item in sellerProducts"
                  :key="item.id"
                  class="seller-product-item"
                  @click="goToDetail(item.id)"
                >
                  <div class="seller-product-image">
                    <ProductImage :src="item.mainImage || item.image" :alt="item.name" />
                  </div>
                  <div class="seller-product-name">{{ item.name }}</div>
                  <div class="seller-product-price">¥{{ item.price }}</div>
                </div>
              </div>
            </div>
          </div>

          <!-- Info Section -->
          <div class="info-section">
            <div class="info-card glass-card">
              <h1 class="product-name">{{ product.name }}</h1>
              
              <div class="product-meta">
                <span v-if="product.brand" class="meta-item clickable" @click="goToStore">
                  <el-icon><Collection /></el-icon>
                  品牌：{{ product.brand }}
                  <el-icon class="link-icon"><ArrowRight /></el-icon>
                </span>
                <span class="meta-item">
                  <el-icon><TrendCharts /></el-icon>
                  销量：{{ product.salesCount || 0 }}
                </span>
                <span class="meta-item">
                  <el-icon><Star /></el-icon>
                  评分：{{ productRating }}分
                </span>
              </div>

              <div class="price-section">
                <div class="price-row">
                  <span class="current-price">¥{{ product.price }}</span>
                  <span v-if="product.originalPrice" class="original-price">¥{{ product.originalPrice }}</span>
                  <span v-if="product.originalPrice" class="discount-tag">
                    {{ discountPercentage }}%OFF
                  </span>
                </div>
                <div class="stock-info">
                  <el-icon><Box /></el-icon>
                  库存：{{ product.stock }}
                </div>
              </div>

              <!-- Product Tags -->
              <div class="product-tags" v-if="productTags.length > 0">
                <span 
                  v-for="tag in productTags" 
                  :key="tag"
                  class="tag"
                  :class="getTagClass(tag)"
                >
                  {{ tag }}
                </span>
              </div>

              <div class="description glass">
                {{ product.description }}
              </div>

              <!-- Product Attributes -->
              <div class="attributes-section" v-if="productAttributes.length > 0">
                <h3 class="section-title">商品属性</h3>
                <div class="attributes-list">
                  <div 
                    v-for="(attr, index) in productAttributes" 
                    :key="index"
                    class="attribute-item"
                  >
                    <span class="attribute-label">{{ attr.label }}：</span>
                    <span class="attribute-value">{{ attr.value }}</span>
                  </div>
                </div>
              </div>

              <div class="action-section">
                <div class="quantity-selector glass">
                  <button class="qty-btn" @click="quantity > 1 && quantity--">-</button>
                  <input v-model="quantity" type="number" :min="1" :max="product.stock" readonly />
                  <button class="qty-btn" @click="quantity < product.stock && quantity++">+</button>
                </div>
                
                <div class="action-buttons">
                  <button class="btn btn-primary" @click="handleAddToCart">
                    <el-icon><ShoppingCart /></el-icon>
                    加入购物车
                  </button>
                  <button class="btn btn-outline glass" @click="handleBuyNow">
                    立即购买
                  </button>
                  <button class="btn btn-icon glass" @click="handleFavorite">
                    <el-icon v-if="isFavorited"><StarFilled /></el-icon>
                    <el-icon v-else><Star /></el-icon>
                  </button>
                </div>
              </div>
            </div>

            <!-- Shipping Info -->
            <div class="shipping-card glass-card" v-if="shippingInfo">
              <h3 class="section-title">配送信息</h3>
              <div class="shipping-details">
                <div class="shipping-item">
                  <el-icon><Goods /></el-icon>
                  <span>运费：{{ shippingInfo.fee }}</span>
                </div>
                <div class="shipping-item">
                  <el-icon><Clock /></el-icon>
                  <span>预计发货：{{ shippingInfo.estimatedShip }}</span>
                </div>
                <div class="shipping-item">
                  <el-icon><Location /></el-icon>
                  <span>配送范围：{{ shippingInfo.range }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Product Details Section -->
        <div class="details-section glass-card">
          <div class="section-header">
            <h3 class="section-title">
              <el-icon><Document /></el-icon>
              商品详情
            </h3>
          </div>
          <div class="detail-content" v-html="productDetailContent"></div>
        </div>

        <!-- Reviews Section -->
        <div class="reviews-section glass-card">
          <div class="section-header">
            <h3 class="section-title">
              <el-icon><ChatLineRound /></el-icon>
              用户评价
            </h3>
            <div class="review-stats" v-if="reviewsData.total > 0">
              <span class="total-count">共 {{ reviewsData.total }} 条</span>
              <div class="rating-summary">
                <span class="rating-label">好评率</span>
                <el-rate :model-value="4.5" :disabled="true" :max="5" size="small" />
              </div>
            </div>
          </div>

          <div class="reviews-list" v-if="reviewsData.records?.length > 0">
            <div
              v-for="review in reviewsData.records"
              :key="review.id"
              class="review-card"
            >
              <div class="review-card-header">
                <div class="reviewer-left">
                  <el-avatar :size="44" :src="review.avatar || ''" class="reviewer-avatar">
                    <el-icon v-if="!review.avatar"><User /></el-icon>
                  </el-avatar>
                  <div class="reviewer-info">
                    <div class="reviewer-name-row">
                      <span class="reviewer-name" :class="{ 'is-owner': review.isOwner }">
                        {{ review.isOwner ? '我' : (review.username || '用户' + review.userId) }}
                      </span>
                      <el-tag v-if="review.isOwner" size="small" type="warning" class="owner-tag">作者</el-tag>
                    </div>
                    <div class="review-meta">
                      <el-rate
                        v-model="review.rating"
                        :disabled="true"
                        :max="5"
                        size="small"
                        class="review-rating"
                      />
                      <span class="review-date">{{ formatDate(review.createdAt) }}</span>
                    </div>
                  </div>
                </div>
                <div class="review-actions" v-if="review.isOwner">
                  <el-button type="danger" size="small" text @click="handleDeleteReview(review.id)">
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </div>
              </div>
              <div class="review-card-body">
                <p class="review-text">{{ review.content }}</p>
                <div class="review-images" v-if="review.images">
                  <el-image
                    v-for="(img, index) in review.images.split(',')"
                    :key="index"
                    :src="img"
                    :preview-src-list="review.images.split(',')"
                    fit="cover"
                    class="review-image"
                    preview-teleported
                  />
                </div>
              </div>
            </div>
          </div>
          <div class="reviews-empty" v-if="reviewsData.records?.length === 0">
            <el-icon :size="48"><Message /></el-icon>
            <p>暂无评价，成为第一个评价的人吧！</p>
          </div>
          <div class="pagination-wrapper" v-if="reviewsData.total > reviewsData.size">
            <el-pagination
              v-model:current-page="reviewsPage"
              :page-size="reviewsData.size"
              :total="reviewsData.total"
              layout="prev, pager, next"
              @current-change="loadReviews"
            />
          </div>
        </div>

        <!-- AI 智能推荐 -->
        <div class="related-section">
          <div class="related-header">
            <h3 class="section-title">
              <span class="ai-title-badge"><el-icon><MagicStick /></el-icon>AI 猜你喜欢</span>
            </h3>
            <span class="ai-recommend-reason" v-if="relatedReason">{{ relatedReason }}</span>
          </div>
          <div class="related-products" v-if="relatedProducts.length">
            <div 
              v-for="item in relatedProducts" 
              :key="item.id"
              class="related-product"
              @click="goToDetail(item.id)"
            >
              <div class="related-image">
                <ProductImage :src="item.mainImage || item.image" :alt="item.name" />
                <div class="related-match" v-if="item.match">
                  <el-progress :percentage="item.match" :stroke-width="4" :show-text="false" :color="aiMatchColor(item.match)" />
                  <span>匹配 {{ item.match }}%</span>
                </div>
              </div>
              <div class="related-info">
                <h4 class="related-name">{{ item.name }}</h4>
                <div class="related-reasons" v-if="item.reasons && item.reasons.length">
                  <span v-for="(r, ri) in item.reasons.slice(0, 2)" :key="ri" class="ai-reason-tag">{{ r }}</span>
                </div>
                <div class="related-price">¥{{ item.price }}</div>
              </div>
            </div>
          </div>
          <div class="related-empty" v-else>暂无推荐，看看全部商品吧</div>
        </div>
      </div>
    </main>
    
    <!-- Loading State -->
    <div class="loading-state" v-else>
      <el-icon :size="48"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <!-- Login Dialog -->
    <el-dialog
      v-model="showLoginDialog"
      width="400px"
      :show-close="false"
      class="login-dialog"
    >
      <div class="login-dialog-content">
        <div class="login-dialog-icon">
          <el-icon><Warning /></el-icon>
        </div>
        <h3 class="login-dialog-title">请先登录</h3>
        <p class="login-dialog-desc">此操作需要登录账号</p>
        <div class="login-dialog-actions">
          <button class="btn btn-primary" @click="goToLogin">去登录</button>
          <button class="btn btn-secondary" @click="goBack">返回</button>
        </div>
      </div>
    </el-dialog>

    <!-- Customer Chat Dialog -->
    <CustomerChatDialog
      v-model="showChatDialog"
      :product-id="product?.id"
      :seller-id="product?.sellerId"
      :seller-name="sellerInfo.name"
      :seller-avatar="sellerInfo.avatar"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, ElRate, ElAvatar, ElImage } from 'element-plus'
import { ArrowLeft, ArrowRight, Collection, TrendCharts, Box, ShoppingCart, Document, Star, StarFilled, Warning, Message, Goods, Clock, Location, ChatLineRound, Loading, Shop, ChatDotRound, User, Delete, MagicStick } from '@element-plus/icons-vue'
import { getProductDetail } from '@/api/product'
import { aiRelated } from '@/api/ai'
import { addToCart } from '@/api/cart'
import { addFavorite, deleteFavorite, checkFavorite } from '@/api/favorite'
import { getSellerProducts } from '@/api/seller'
import { useUserStore } from '@/stores/user'
import ProductImage from '@/components/ProductImage.vue'
import CustomerChatDialog from '@/components/CustomerChatDialog.vue'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const product = ref(null)
const quantity = ref(1)
const isFavorited = ref(false)
const currentImageIndex = ref(0)
const showLoginDialog = ref(false)
const showChatDialog = ref(false)
const sellerProducts = ref([])
const sellerProductsLoading = ref(false)

// 解析图片列表
const imageList = computed(() => {
  if (!product.value) return []
  const images = []
  // 主图放在第一位
  if (product.value.mainImage) {
    images.push(product.value.mainImage)
  } else if (product.value.image) {
    images.push(product.value.image)
  }
  // 解析images字段（JSON字符串）
  if (product.value.images) {
    try {
      const parsedImages = JSON.parse(product.value.images)
      if (Array.isArray(parsedImages)) {
        images.push(...parsedImages)
      }
    } catch (e) {
      // 如果不是JSON数组，尝试按逗号分割
      const imageArray = product.value.images.split(',').map(img => img.trim()).filter(img => img)
      images.push(...imageArray)
    }
  }
  return images
})

// 当前显示的图片
const currentImage = computed(() => {
  if (imageList.value.length === 0) return ''
  return imageList.value[currentImageIndex.value] || imageList.value[0]
})

// 商品评分（模拟数据）
const productRating = computed(() => {
  return (4.5).toFixed(1)
})

// 折扣百分比
const discountPercentage = computed(() => {
  if (!product.value || !product.value.originalPrice) return 0
  const discount = ((product.value.originalPrice - product.value.price) / product.value.originalPrice) * 100
  return Math.round(discount)
})

// 商品标签
const productTags = computed(() => {
  const tags = []
  if (!product.value) return tags
  if (product.value.isHot) tags.push('热销')
  if (product.value.isNew) tags.push('新品')
  if (product.value.isRecommend) tags.push('推荐')
  if (product.value.originalPrice && product.value.originalPrice > product.value.price) {
    tags.push('优惠')
  }
  return tags
})

// 商品属性（模拟数据）
const productAttributes = computed(() => {
  return [
    { label: '材质', value: 'PVC/ABS' },
    { label: '尺寸', value: '约10-15cm' },
    { label: '包装', value: '彩盒包装' },
    { label: '适用年龄', value: '14岁以上' }
  ]
})

// 配送信息
const shippingInfo = computed(() => {
  return {
    fee: '满99元免运费',
    estimatedShip: '1-3个工作日',
    range: '全国配送'
  }
})

// 商家信息
const sellerInfo = computed(() => {
  if (!product.value) return { name: '', avatar: '', productCount: 0, rating: '0.0' }
  return {
    name: product.value.sellerName || product.value.storeName || product.value.brand || '官方旗舰店',
    avatar: product.value.sellerAvatar || product.value.storeLogo || '',
    productCount: product.value.sellerProductCount || 168,
    rating: product.value.sellerRating || '4.8',
    sellerId: product.value.sellerId || null
  }
})

// 加载商家商品
const loadSellerProducts = async () => {
  if (!product.value || !product.value.sellerId) return
  sellerProductsLoading.value = true
  try {
    const res = await getSellerProducts(product.value.sellerId, { pageNum: 1, pageSize: 5 })
    sellerProducts.value = res.data?.list || res.data || []
  } catch (e) {
    if (e.response?.status !== 401) {
      console.error(e)
    }
    sellerProducts.value = []
  } finally {
    sellerProductsLoading.value = false
  }
}

// 商品详情内容
const productDetailContent = computed(() => {
  if (!product.value) return ''
  return `
    <div class="detail-content-inner">
      <h3>产品介绍</h3>
      <p>${product.value.description || '暂无详细介绍'}</p>
      <h3>产品特点</h3>
      <ul>
        <li>高品质材质，做工精细</li>
        <li>细节处理到位，还原度高</li>
        <li>收藏价值高，适合摆饰</li>
        <li>官方正版授权</li>
      </ul>
      <h3>注意事项</h3>
      <p>1. 本品为收藏品，非玩具，请勿给儿童玩耍</p>
      <p>2. 避免阳光直射，防潮防尘</p>
      <p>3. 轻微色差属于正常现象</p>
      <p>4. 包装可能因批次不同有所差异</p>
    </div>
  `
})

// 用户评价（模拟数据）
const reviews = computed(() => {
  return [
    {
      id: 1,
      username: '玩具收藏家',
      avatar: 'https://img.alicdn.com/bao/uploaded/i1/2206410632830/O1CN01XYZ123456789_!!2206410632830.jpg',
      rating: 5,
      date: '2026-03-15',
      content: '非常棒的手办，细节处理得很到位，包装也很精美，物超所值！',
      images: []
    },
    {
      id: 2,
      username: '动漫爱好者',
      avatar: 'https://img.alicdn.com/bao/uploaded/i2/2206410632831/O1CN01ABC987654321_!!2206410632831.jpg',
      rating: 4,
      date: '2026-03-10',
      content: '整体不错，就是物流慢了点，不过手办本身质量很好，值得购买。',
      images: []
    }
  ]
})

// 实际评价数据
const reviewsData = ref({
  records: [],
  total: 0,
  current: 1,
  size: 10,
  pages: 0
})
const reviewsPage = ref(1)

// 加载评价
const loadReviews = async () => {
  if (!product.value) return
  try {
    const res = await request({
      url: `/products/${product.value.id}/reviews`,
      method: 'get',
      params: { page: reviewsPage.value, size: 10 }
    })
    reviewsData.value = res.data || { records: [], total: 0 }
  } catch (e) {
    console.error('加载评价失败:', e)
  }
}

const handleDeleteReview = async (reviewId) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评价吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request({
      url: `/products/reviews/${reviewId}`,
      method: 'delete'
    })
    ElMessage.success('评价已删除')
    loadReviews()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除评价失败:', e)
      ElMessage.error('删除评价失败')
    }
  }
}

const formatDate = (date) => {
  if (!date) return '-'
  return date.replace('T', ' ').substring(0, 16)
}

// 相关推荐商品
const relatedProducts = ref([])

const relatedReason = ref('')

const loadRelatedProducts = async () => {
  if (!product.value) return
  try {
    const res = await aiRelated(product.value.id, 8)
    const data = res.data || {}
    relatedProducts.value = data.items || []
    relatedReason.value = data.reason || ''
  } catch (e) {
    console.error('加载 AI 推荐失败:', e)
    relatedProducts.value = []
    relatedReason.value = ''
  }
}

const aiMatchColor = (match) => {
  if (match >= 80) return '#16a34a'
  if (match >= 50) return '#d97706'
  return '#9ca3af'
}

onMounted(async () => {
  window.scrollTo(0, 0)
  await nextTick()
  window.scrollTo(0, 0)
  try {
    const productId = route.params.id
    console.log('Product ID:', productId)
    console.log('Before API call')
    const res = await getProductDetail(productId)
    console.log('API response:', res)
    product.value = res.data
    console.log('Product data:', product.value)
    currentImageIndex.value = 0
    if (userStore.isLoggedIn()) {
      checkFavoriteStatus()
    }
    loadSellerProducts()
    loadReviews()
    loadRelatedProducts()
    // 记录浏览历史
    if (product.value) {
      addToBrowseHistory(product.value)
    }
  } catch (e) {
    console.error('Error loading product:', e)
    console.error('Error details:', e.message, e.stack)
  }
})

const checkFavoriteStatus = async () => {
  if (!product.value) return
  try {
    const res = await checkFavorite(product.value.id)
    isFavorited.value = res.data
  } catch (e) {
    console.error('Error checking favorite status:', e)
    isFavorited.value = false
  }
}

// 添加浏览历史
const addToBrowseHistory = (product) => {
  if (!product) return
  
  // 从 localStorage 获取现有浏览历史
  let history = []
  try {
    const stored = localStorage.getItem('browseHistory')
    if (stored) {
      history = JSON.parse(stored)
    }
  } catch (e) {
    console.error('Error parsing browse history:', e)
  }
  
  // 移除已存在的相同商品
  const index = history.findIndex(p => p.id === product.id)
  if (index > -1) {
    history.splice(index, 1)
  }
  
  // 添加到开头
  history.unshift({
    id: product.id,
    name: product.name,
    price: product.price,
    mainImage: product.mainImage || product.image,
    browseTime: new Date().toISOString()
  })
  
  // 最多保留20条
  if (history.length > 20) {
    history = history.slice(0, 20)
  }
  
  // 保存到 localStorage
  localStorage.setItem('browseHistory', JSON.stringify(history))
}

const handleFavorite = async () => {
  try {
    if (!userStore.isLoggedIn()) {
      showLoginDialog.value = true
      return
    }
    if (isFavorited.value) {
      await deleteFavorite({ productId: product.value.id })
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite({ productId: product.value.id })
      ElMessage.success('已添加到收藏')
    }
    isFavorited.value = !isFavorited.value
  } catch (e) {
    console.error(e)
    ElMessage.error('操作失败')
  }
}

const handleAddToCart = async () => {
  if (!userStore.isLoggedIn()) {
    showLoginDialog.value = true
    return
  }
  try {
    await addToCart({ productId: product.value.id, quantity: quantity.value })
    ElMessage.success('已加入购物车')
  } catch (e) {
    console.error(e)
  }
}

const handleBuyNow = async () => {
  try {
    if (!userStore.isLoggedIn()) {
      showLoginDialog.value = true
      return
    }
    const buyNowItem = {
      productId: product.value.id,
      quantity: quantity.value,
      product: {
        id: product.value.id,
        name: product.value.name,
        price: product.value.price,
        image: product.value.image,
        brand: product.value.brand
      }
    }
    sessionStorage.setItem('buyNowItem', JSON.stringify(buyNowItem))
    // 标记是从商品详情页立即购买来的，记录商品ID
    sessionStorage.setItem('buyFromProduct', product.value.id.toString())
    router.push('/order')
  } catch (e) {
    console.error(e)
  }
}

const goToLogin = () => {
  showLoginDialog.value = false
  router.push('/login')
}

const goBack = () => {
  showLoginDialog.value = false
}

const handleBack = () => {
  // 检查是否是从订单页回来的
  const isBackFromOrder = sessionStorage.getItem('justBackFromOrder') === 'true'
  if (isBackFromOrder) {
    // 从订单页回来的，清除标记，直接回首页或分类页
    sessionStorage.removeItem('justBackFromOrder')
    const categoryId1 = sessionStorage.getItem('products_categoryId1')
    const categoryId2 = sessionStorage.getItem('products_categoryId2')
    const keyword = sessionStorage.getItem('products_keyword')

    let query = {}
    if (categoryId1) query.categoryId1 = categoryId1
    if (categoryId2) query.categoryId2 = categoryId2
    if (keyword) query.keyword = keyword

    router.replace({ name: 'Products', query })
  } else if (window.history.length > 1) {
    // 正常情况，返回上一页
    router.go(-1)
  } else {
    const categoryId1 = sessionStorage.getItem('products_categoryId1')
    const categoryId2 = sessionStorage.getItem('products_categoryId2')
    const keyword = sessionStorage.getItem('products_keyword')

    let query = {}
    if (categoryId1) query.categoryId1 = categoryId1
    if (categoryId2) query.categoryId2 = categoryId2
    if (keyword) query.keyword = keyword

    router.push({ name: 'Products', query })
  }
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

const goToStore = () => {
  if (product.value && product.value.sellerId) {
    router.push(`/store/${product.value.sellerId}`)
  }
}

const handleChatWithSeller = () => {
  if (!userStore.isLoggedIn()) {
    showLoginDialog.value = true
    return
  }
  if (product.value && product.value.sellerId) {
    showChatDialog.value = true
  } else {
    ElMessage.info('暂不支持与该商家聊天')
  }
}

const getTagClass = (tag) => {
  const tagClasses = {
    '热销': 'tag-hot',
    '新品': 'tag-new',
    '推荐': 'tag-recommend',
    '优惠': 'tag-discount'
  }
  return tagClasses[tag] || ''
}
</script>

<style scoped>
.product-detail-page {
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

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.back-btn:hover {
  color: var(--color-text-primary);
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass);
}

/* Main */
.main {
  padding-top: 120px;
  padding-bottom: 60px;
}

.main-content {
  max-width: 1200px;
  margin: 0 auto;
}

.product-layout {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  margin-bottom: 60px;
}

/* Image Section */
.image-section {
  position: sticky;
  top: 120px;
  height: fit-content;
}

.main-image-wrapper {
  position: relative;
  overflow: hidden;
  border-radius: var(--radius-xl);
  aspect-ratio: 1;
  background: var(--color-bg-glass);
}

/* Thumbnail List */
.thumbnail-list {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  padding: 0 4px;
}

.thumbnail-item {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-md);
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all var(--transition-fast);
  background: var(--color-bg-glass);
}

.thumbnail-item:hover {
  border-color: var(--color-border-hover);
}

.thumbnail-item.active {
  border-color: var(--color-text-primary);
}

.thumbnail-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.main-image {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
  transition: transform var(--transition-slow);
}

.main-image-wrapper:hover .main-image {
  transform: scale(1.05);
}

/* Info Section */
.info-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.info-card {
  padding: 32px;
}

.shipping-card {
  padding: 24px;
  margin-top: 24px;
}

.seller-card {
  padding: 20px;
  margin-top: 20px;
}

.seller-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  cursor: pointer;
  margin-bottom: 16px;
}

.seller-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.seller-avatar {
  background: var(--color-bg-glass);
  border: 2px solid var(--color-border);
}

.seller-details {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.seller-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.seller-meta {
  display: flex;
  gap: 16px;
}

.seller-tag,
.seller-rating {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--color-text-tertiary);
}

.seller-tag .el-icon,
.seller-rating .el-icon {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.btn-customer-service {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  font-size: 13px;
  font-weight: 500;
  color: var(--color-bg-primary);
  background: var(--color-text-primary);
  border: none;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.btn-customer-service:hover {
  background: var(--color-accent-hover);
  transform: translateY(-1px);
}

.btn-customer-service .el-icon {
  font-size: 16px;
}

.seller-products {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
}

.seller-product-item {
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.seller-product-item:hover {
  transform: translateY(-4px);
}

.seller-product-image {
  width: 100%;
  aspect-ratio: 1;
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-bg-glass);
  margin-bottom: 8px;
}

.seller-product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.seller-product-name {
  font-size: 13px;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.seller-product-price {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-accent);
}

.product-name {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 20px 0;
  line-height: 1.3;
}

.product-meta {
  display: flex;
  gap: 24px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--color-text-tertiary);
}

.meta-item .el-icon {
  font-size: 16px;
}

.meta-item.clickable {
  cursor: pointer;
  color: #4ECDC4;
  transition: opacity 0.2s ease;
}

.meta-item.clickable:hover {
  opacity: 0.7;
}

.link-icon {
  font-size: 14px;
  margin-left: 4px;
}

.price-section {
  padding: 24px;
  background: var(--color-bg-glass);
  border-radius: var(--radius-lg);
  margin-bottom: 24px;
  border: 1px solid var(--color-border);
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 16px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.current-price {
  font-size: 36px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.original-price {
  font-size: 16px;
  color: var(--color-text-tertiary);
  text-decoration: line-through;
}

.discount-tag {
  background: rgba(248, 113, 113, 0.1);
  color: #f87171;
  padding: 4px 12px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 600;
}

.stock-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.stock-info .el-icon {
  font-size: 16px;
}

/* Product Tags */
.product-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.tag {
  padding: 6px 12px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
}

.tag-hot {
  background: rgba(248, 113, 113, 0.1);
  color: #f87171;
}

.tag-new {
  background: rgba(74, 222, 128, 0.1);
  color: #4ade80;
}

.tag-recommend {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.tag-discount {
  background: rgba(234, 179, 8, 0.1);
  color: #f59e0b;
}

.description {
  padding: 20px;
  border-radius: var(--radius-lg);
  margin-bottom: 32px;
  font-size: 14px;
  line-height: 1.8;
  color: var(--color-text-secondary);
}

/* Attributes Section */
.attributes-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.attributes-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.attribute-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}

.attribute-label {
  color: var(--color-text-tertiary);
  min-width: 80px;
}

.attribute-value {
  color: var(--color-text-secondary);
  flex: 1;
}

/* Shipping Info */
.shipping-details {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.shipping-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.shipping-item .el-icon {
  font-size: 16px;
  color: var(--color-text-tertiary);
}

/* Action Section */
.action-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.quantity-selector {
  display: flex;
  align-items: center;
  width: fit-content;
  border-radius: var(--radius-md);
  overflow: hidden;
}

.qty-btn {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-glass);
  border: none;
  color: var(--color-text-secondary);
  font-size: 18px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.qty-btn:hover {
  background: var(--color-bg-glass-hover);
  color: var(--color-text-primary);
}

.quantity-selector input {
  width: 60px;
  height: 44px;
  text-align: center;
  background: transparent;
  border: none;
  border-left: 1px solid var(--color-border);
  border-right: 1px solid var(--color-border);
  color: var(--color-text-primary);
  font-size: 16px;
  font-weight: 600;
  outline: none;
}

.action-buttons {
  display: flex;
  gap: 16px;
}

.btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 16px 32px;
  font-size: 16px;
  font-weight: 600;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
  outline: none;
}

.btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.btn-primary:hover {
  background: var(--color-accent-hover);
  box-shadow: 0 4px 20px rgba(255, 255, 255, 0.2);
}

.btn-outline {
  background: transparent;
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
}

.btn-outline:hover {
  color: var(--color-text-primary);
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass);
}

.btn-icon {
  width: 52px;
  height: 52px;
  padding: 0;
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
}

.btn-icon:hover {
  color: var(--color-text-primary);
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass);
}

.btn-icon .el-icon {
  font-size: 20px;
}

/* Product Details Section */
.details-section,
.reviews-section {
  margin-bottom: 40px;
  padding: 28px;
  border-radius: var(--radius-xl);
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f0f0f0;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.section-title .el-icon {
  font-size: 22px;
  color: #666;
}

/* Review Stats */
.review-stats {
  display: flex;
  align-items: center;
  gap: 20px;
}

.total-count {
  font-size: 14px;
  color: #999;
}

.rating-summary {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rating-label {
  font-size: 13px;
  color: #666;
}

/* Details Content */
.detail-content {
  line-height: 1.8;
  color: #555;
  font-size: 14px;
}

/* Review Form */
.review-form {
  margin-bottom: 28px;
  padding: 24px;
  background: linear-gradient(135deg, #f8f9fa 0%, #f0f2f5 100%);
  border-radius: 12px;
  border: 1px solid #eee;
}

.form-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.form-header h4 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.form-hint {
  font-size: 12px;
  color: #999;
}

.form-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-item label {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.form-item-inline {
  display: flex;
  align-items: center;
  gap: 16px;
}

.form-item-inline label {
  font-size: 13px;
  color: #666;
  font-weight: 500;
  min-width: 50px;
}

.rating-text {
  margin-left: 8px;
  font-size: 13px;
}

.submit-review-btn {
  align-self: flex-end;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  padding: 10px 28px;
  font-weight: 500;
}

.submit-review-btn:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}

.detail-content-inner {
  h3 {
    font-size: 18px;
    font-weight: 600;
    color: var(--color-text-primary);
    margin: 24px 0 16px;
  }
  
  p {
    margin-bottom: 16px;
  }
  
  ul {
    margin: 16px 0;
    padding-left: 24px;
  }
  
  li {
    margin-bottom: 8px;
  }
}

/* Reviews List */
.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.review-card {
  padding: 24px;
  border-radius: 12px;
  background: #fafafa;
  border: 1px solid #f0f0f0;
  transition: all 0.3s ease;
}

.review-card:hover {
  background: #fff;
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.08);
  border-color: rgba(102, 126, 234, 0.2);
}

.review-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.reviewer-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.reviewer-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-size: 18px;
  border: 2px solid #fff;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.reviewer-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.reviewer-name-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.reviewer-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.reviewer-name.is-owner {
  color: #667eea;
}

.owner-tag {
  font-size: 10px;
  padding: 0 8px;
  height: 20px;
  line-height: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
}

.review-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.review-rating {
  display: flex;
  align-items: center;
}

.review-rating :deep(.el-rate__icon) {
  font-size: 14px;
}

.review-date {
  font-size: 12px;
  color: #999;
}

.review-actions {
  display: flex;
  gap: 8px;
}

.review-card-body {
  padding-left: 58px;
}

.review-text {
  font-size: 14px;
  line-height: 1.8;
  color: #444;
  margin: 0 0 14px 0;
  word-break: break-word;
}

.review-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(90px, 1fr));
  gap: 10px;
  margin-top: 8px;
}

.review-image {
  width: 90px;
  height: 90px;
  border-radius: 10px;
  object-fit: cover;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.review-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.reviews-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #999;
  gap: 16px;
  background: #fafafa;
  border-radius: 12px;
  border: 2px dashed #e0e0e0;
}

.reviews-empty .el-icon {
  font-size: 48px;
  opacity: 0.4;
  color: #bbb;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 24px 0 0 0;
  margin-top: 20px;
  border-top: 1px solid #f0f0f0;
}

/* Reviews List - duplicate removed above */

/* Related Products */

.review-form {
  padding: 20px;
  background: var(--color-bg-glass);
  border-radius: var(--radius-lg);
  margin-bottom: 24px;
  border: 1px solid var(--color-border);
}

.review-form h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.review-form .form-item {
  margin-bottom: 16px;
}

.review-form .form-item label {
  display: block;
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-bottom: 8px;
}

.review-form .form-item :deep(.el-textarea__inner) {
  border-radius: var(--radius-md);
}

.review-form .form-item :deep(.el-input__wrapper) {
  border-radius: var(--radius-md);
}

.submit-review-btn {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  border: none;
  padding: 10px 24px;
  border-radius: var(--radius-md);
  font-weight: 600;
}

.submit-review-btn:hover {
  background: var(--color-accent-hover);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

/* Specs Content */
.specs-table {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

.spec-label {
  width: 120px;
  padding: 12px 16px;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-tertiary);
  border-bottom: 1px solid var(--color-border);
  background: var(--color-bg-glass);
}

.spec-value {
  padding: 12px 16px;
  font-size: 14px;
  color: var(--color-text-secondary);
  border-bottom: 1px solid var(--color-border);
}

/* Related Section */
.related-section {
  margin-top: 60px;
}

.related-products {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-top: 24px;
}

.related-product {
  cursor: pointer;
  transition: all var(--transition-fast);
  border-radius: var(--radius-lg);
  overflow: hidden;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
}

.related-product:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border-color: var(--color-border-hover);
}

.related-image {
  aspect-ratio: 1;
  overflow: hidden;
  background: var(--color-bg-tertiary);
}

.related-info {
  padding: 16px;
}

.related-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.related-price {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.related-header {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-wrap: wrap;
}

.ai-title-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.ai-title-badge .el-icon {
  color: #6366f1;
  font-size: 22px;
}

.ai-recommend-reason {
  font-size: 12px;
  color: #6366f1;
  background: rgba(99, 102, 241, 0.08);
  padding: 4px 12px;
  border-radius: 20px;
  white-space: nowrap;
}

.related-match {
  position: absolute;
  left: 10px;
  right: 10px;
  bottom: 10px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 5px 8px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.92);
  font-size: 10px;
  font-weight: 600;
  color: #4b5563;
  white-space: nowrap;
}

.related-match :deep(.el-progress) {
  flex: 1;
}

.related-image {
  position: relative;
}

.related-reasons {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin: 0 0 6px 0;
}

.ai-reason-tag {
  font-size: 10px;
  color: #059669;
  background: rgba(16, 185, 129, 0.1);
  padding: 1px 6px;
  border-radius: 6px;
}

.related-empty {
  padding: 40px 0;
  text-align: center;
  color: var(--color-text-tertiary);
  font-size: 14px;
}

/* Responsive */
@media (max-width: 992px) {
  .header {
    left: 16px;
    right: 16px;
  }
  
  .product-layout {
    grid-template-columns: 1fr;
    gap: 32px;
  }
  
  .thumbnail-list {
    justify-content: center;
  }
  
  .image-section {
    position: relative;
    top: 0;
  }
  
  .main-image-wrapper {
    max-width: 500px;
    margin: 0 auto;
  }
  
  .related-products {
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
  
  .logo-subtitle {
    display: none;
  }
  
  .info-card {
    padding: 24px;
  }
  
  .shipping-card {
    padding: 20px;
  }
  
  .product-name {
    font-size: 22px;
  }
  
  .current-price {
    font-size: 28px;
  }
  
  .action-buttons {
    flex-direction: column;
  }
  
  .tab-content {
    padding: 24px;
  }
  
  .review-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .related-products {
    grid-template-columns: 1fr;
  }

  .seller-card {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .seller-header {
    flex-direction: column;
    gap: 16px;
  }

  .seller-info {
    flex-direction: column;
  }

  .seller-meta {
    justify-content: center;
  }

  .seller-products {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
}
/* Login Dialog Styles */
.login-dialog .el-dialog {
  border-radius: var(--radius-xl);
}

.login-dialog-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  text-align: center;
}

.login-dialog-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-glass);
  border-radius: 50%;
  margin-bottom: 20px;
}

.login-dialog-icon .el-icon {
  font-size: 32px;
  color: var(--color-text-secondary);
}

.login-dialog-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.login-dialog-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0 0 28px 0;
}

.login-dialog-actions {
  display: flex;
  gap: 12px;
  width: 100%;
}

.login-dialog-actions .btn {
  flex: 1;
  padding: 12px 24px;
  font-size: 14px;
  font-weight: 600;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
  outline: none;
}

.login-dialog-actions .btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.login-dialog-actions .btn-primary:hover {
  background: var(--color-accent-hover);
}

.login-dialog-actions .btn-secondary {
  background: transparent;
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
}

.login-dialog-actions .btn-secondary:hover {
  color: var(--color-text-primary);
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass);
}

/* Loading State */
.loading-state {
  min-height: 80vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 16px;
  color: var(--color-text-secondary);
}

.loading-state .el-icon {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
