<template>
  <div class="review-management">
    <!-- Page Header -->
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><StarFilled /></el-icon>
        评价管理
      </h1>
      <p class="page-subtitle">共 {{ total }} 条评价</p>
    </div>

    <!-- Stats Grid -->
    <div class="stats-grid">
      <div 
        v-for="stat in statsList" 
        :key="stat.key"
        class="stat-card glass-card"
        :class="stat.key"
        @click="handleStatClick(stat.key)"
      >
        <div class="stat-icon">
          <el-icon><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stat.value }}</span>
          <span class="stat-label">{{ stat.label }}</span>
          <span v-if="stat.percent !== undefined" class="stat-percent">{{ stat.percent }}%</span>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="main-content">
      <!-- Filter Section -->
      <div class="filter-section glass-card">
        <div class="filter-tabs">
          <div 
            v-for="tab in filterTabs" 
            :key="tab.key"
            :class="['filter-tab', { active: activeTab === tab.key }]"
            @click="handleTabChange(tab.key)"
          >
            {{ tab.label }}
            <span v-if="tab.count > 0" class="tab-count">{{ tab.count }}</span>
          </div>
        </div>
        <div class="filter-controls">
          <el-input
            v-model="keyword"
            placeholder="搜索商品名称..."
            clearable
            class="search-input"
            @keyup.enter="loadReviews"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-select v-model="productFilter" placeholder="全部商品" clearable class="filter-select">
            <el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
          <el-button type="primary" class="search-btn" @click="loadReviews">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button text class="reset-btn" @click="resetFilters">
            <el-icon><RefreshRight /></el-icon>
            重置
          </el-button>
        </div>
      </div>

      <!-- Review List -->
      <div class="review-list-container glass-card" v-loading="loading">
        <div v-if="reviews.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><ChatDotRound /></el-icon>
          <p>暂无评价数据</p>
        </div>

        <div v-else class="review-list">
          <div 
            v-for="(review, index) in reviews" 
            :key="review.id" 
            class="review-item"
            :class="{ 'low-rating': review.rating <= 2 }"
            :style="{ animationDelay: `${index * 0.05}s` }"
          >
            <!-- Review Header -->
            <div class="review-header">
              <div class="product-info">
                <img :src="review.productImage || review.product?.image" class="product-thumb" />
                <div class="product-detail">
                  <span class="product-name">{{ review.productName || review.product?.name }}</span>
                  <span class="product-id">ID: {{ review.productId }}</span>
                </div>
              </div>
              <div class="review-meta">
                <span class="review-date">{{ formatDate(review.createdAt) }}</span>
                <span :class="['rating-tag', getRatingClass(review.rating)]">{{ getRatingText(review.rating) }}</span>
              </div>
            </div>

            <!-- Rating Section -->
            <div class="rating-section">
              <el-rate v-model="review.rating" disabled />
              <div class="user-display">
                <el-avatar :size="28" :src="review.userAvatar">
                  {{ (review.username || 'U').charAt(0).toUpperCase() }}
                </el-avatar>
                <span class="username">{{ review.username || '匿名用户' }}</span>
              </div>
            </div>

            <!-- Review Content -->
            <p class="review-content">{{ review.content }}</p>
            
            <!-- Review Images -->
            <div v-if="review.images" class="review-images">
              <el-image
                v-for="(img, idx) in review.images.split(',')"
                :key="idx"
                :src="img"
                class="review-thumb"
                :preview-src-list="review.images.split(',')"
                fit="cover"
                preview-teleported
              />
            </div>

            <!-- Reply Section -->
            <div v-if="review.replyContent" class="reply-section">
              <div class="reply-header">
                <el-icon><ChatLineRound /></el-icon>
                <span>商家回复</span>
                <span class="reply-date">{{ formatDate(review.replyTime) }}</span>
              </div>
              <p class="reply-content">{{ review.replyContent }}</p>
            </div>

            <!-- Footer Actions -->
            <div class="review-footer">
              <div class="show-control">
                <span class="show-label">{{ review.isShow ? '展示中' : '已隐藏' }}</span>
                <el-switch
                  v-model="review.isShow"
                  :active-value="1"
                  :inactive-value="0"
                  @change="(val) => toggleShow(review, val)"
                />
              </div>
              <el-button type="primary" link class="reply-btn" @click="handleReply(review)">
                <el-icon><ChatDotRound /></el-icon>
                {{ review.replyContent ? '修改回复' : '回复' }}
              </el-button>
            </div>
          </div>
        </div>

        <!-- Pagination -->
        <div class="pagination-wrapper" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadReviews"
            @current-change="loadReviews"
          />
        </div>
      </div>
    </div>

    <!-- Reply Dialog -->
    <el-dialog 
      v-model="replyDialogVisible" 
      :title="currentReview?.replyContent ? '修改回复' : '回复评价'" 
      width="550px" 
      destroy-on-close
      class="reply-dialog"
    >
      <div class="reply-preview" v-if="currentReview">
        <div class="preview-header">
          <img :src="currentReview.productImage || currentReview.product?.image" class="preview-img" />
          <div class="preview-info">
            <span class="preview-name">{{ currentReview.productName || currentReview.product?.name }}</span>
            <div class="preview-rating">
              <el-rate v-model="currentReview.rating" disabled size="small" />
              <span class="preview-user">{{ currentReview.username }}</span>
            </div>
          </div>
        </div>
        <div class="preview-content">
          <p>{{ currentReview.content }}</p>
          <div class="preview-images" v-if="currentReview.images">
            <img v-for="(img, idx) in currentReview.images.split(',')" :key="idx" :src="img" />
          </div>
        </div>
      </div>
      
      <el-divider />
      
      <el-form :model="replyForm" ref="replyFormRef" :rules="replyRules">
        <el-form-item prop="content">
          <el-input
            v-model="replyForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入回复内容，建议真诚、专业地回应用户评价..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="replyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitReply" :loading="submitting">
            <el-icon><Check /></el-icon>
            提交回复
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  ChatDotRound, 
  StarFilled,
  CircleCheckFilled,
  WarningFilled,
  Search,
  RefreshRight,
  ChatLineRound,
  Check
} from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const reviews = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const productFilter = ref(null)
const products = ref([])
const activeTab = ref('all')
const stats = ref({
  total: 0,
  avg: 0,
  good: 0,
  bad: 0,
  noReply: 0
})

const filterTabs = ref([
  { key: 'all', label: '全部评价', count: 0 },
  { key: 'good', label: '好评', count: 0 },
  { key: 'medium', label: '中评', count: 0 },
  { key: 'bad', label: '差评', count: 0 },
  { key: 'noreply', label: '待回复', count: 0 }
])

const statsList = computed(() => [
  { 
    key: 'total', 
    icon: 'ChatDotRound', 
    value: total.value, 
    label: '总评价数'
  },
  { 
    key: 'rating', 
    icon: 'StarFilled', 
    value: avgRating.value, 
    label: '平均评分'
  },
  { 
    key: 'good', 
    icon: 'CircleCheckFilled', 
    value: stats.value.good, 
    label: '好评', 
    percent: total.value > 0 ? Math.round((stats.value.good / total.value) * 100) : 0
  },
  { 
    key: 'bad', 
    icon: 'WarningFilled', 
    value: stats.value.bad, 
    label: '差评', 
    percent: total.value > 0 ? Math.round((stats.value.bad / total.value) * 100) : 0
  }
])

const replyDialogVisible = ref(false)
const currentReview = ref(null)
const replyFormRef = ref(null)
const replyForm = ref({ content: '' })
const replyRules = {
  content: [{ required: true, message: '请输入回复内容', trigger: 'blur' }]
}

const avgRating = computed(() => {
  if (reviews.value.length === 0) return '0.0'
  const sum = reviews.value.reduce((acc, r) => acc + r.rating, 0)
  return (sum / reviews.value.length).toFixed(1)
})

const getRatingClass = (rating) => {
  if (rating >= 4) return 'good'
  if (rating >= 3) return 'medium'
  return 'bad'
}

const getRatingText = (rating) => {
  if (rating >= 4) return '好评'
  if (rating >= 3) return '中评'
  return '差评'
}

const loadProducts = async () => {
  try {
    const res = await request({
      url: '/seller/products',
      method: 'get',
      params: { page: 1, size: 100 }
    })
    products.value = res.data.records || []
  } catch (e) {
    console.error(e)
  }
}

const loadReviews = async () => {
  loading.value = true
  try {
    const params = {
      page: pageNum.value,
      size: pageSize.value,
      keyword: keyword.value
    }
    if (productFilter.value) {
      params.productId = productFilter.value
    }
    
    if (activeTab.value === 'good') {
      params.minRating = 4
    } else if (activeTab.value === 'medium') {
      params.rating = 3
    } else if (activeTab.value === 'bad') {
      params.maxRating = 2
    } else if (activeTab.value === 'noreply') {
      params.noReply = true
    }
    
    const res = await request({
      url: '/seller/reviews',
      method: 'get',
      params
    })
    reviews.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const loadStats = async () => {
  try {
    const res = await request({
      url: '/seller/reviews/stats',
      method: 'get'
    })
    if (res.data) {
      stats.value = res.data
      filterTabs.value = [
        { key: 'all', label: '全部评价', count: res.data.total || 0 },
        { key: 'good', label: '好评', count: res.data.good || 0 },
        { key: 'medium', label: '中评', count: res.data.medium || 0 },
        { key: 'bad', label: '差评', count: res.data.bad || 0 },
        { key: 'noreply', label: '待回复', count: res.data.noReply || 0 }
      ]
    }
  } catch (e) {
    console.error(e)
  }
}

const handleStatClick = (key) => {
  if (key === 'good') {
    activeTab.value = 'good'
  } else if (key === 'bad') {
    activeTab.value = 'bad'
  } else if (key === 'total' || key === 'rating') {
    activeTab.value = 'all'
  }
  pageNum.value = 1
  loadReviews()
}

const handleTabChange = (tab) => {
  activeTab.value = tab
  pageNum.value = 1
  loadReviews()
}

const resetFilters = () => {
  keyword.value = ''
  productFilter.value = null
  activeTab.value = 'all'
  pageNum.value = 1
  loadReviews()
}

const toggleShow = async (review, val) => {
  try {
    await request({
      url: `/seller/reviews/${review.id}/show`,
      method: 'put',
      data: { isShow: val }
    })
    ElMessage.success(val ? '评价已展示' : '评价已隐藏')
  } catch (e) {
    console.error(e)
    review.isShow = val === 1 ? 0 : 1
  }
}

const handleReply = (review) => {
  currentReview.value = review
  replyForm.value.content = review.replyContent || ''
  replyDialogVisible.value = true
}

const submitReply = async () => {
  if (!replyFormRef.value) return
  await replyFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await request({
          url: `/seller/reviews/${currentReview.value.id}/reply`,
          method: 'post',
          data: { content: replyForm.value.content }
        })
        ElMessage.success('回复成功')
        replyDialogVisible.value = false
        loadReviews()
        loadStats()
      } catch (e) {
        console.error(e)
        ElMessage.error('回复失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

const formatDate = (date) => {
  if (!date) return '-'
  return date.replace('T', ' ').substring(0, 16)
}

onMounted(() => {
  loadProducts()
  loadReviews()
  loadStats()
})
</script>

<style scoped>
.review-management {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 20px 0;
}

/* Page Header */
.page-header {
  margin-bottom: 8px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.page-title .el-icon {
  font-size: 32px;
  color: var(--color-text-secondary);
}

.page-subtitle {
  margin: 0;
  font-size: 14px;
  color: var(--color-text-tertiary);
}

/* Stats Grid */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  padding: 24px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  gap: 20px;
  cursor: pointer;
  transition: all var(--transition-fast);
  border: 1px solid var(--color-border);
}

.stat-card:hover {
  transform: translateY(-2px);
  border-color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #666 100%);
}

.stat-card.total .stat-icon {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
}

.stat-card.good .stat-icon {
  background: linear-gradient(135deg, #22c55e, #16a34a);
}

.stat-card.bad .stat-icon {
  background: linear-gradient(135deg, #ef4444, #dc2626);
}

.stat-card.rating .stat-icon {
  background: linear-gradient(135deg, #f59e0b, #d97706);
}

.stat-icon .el-icon {
  font-size: 26px;
  color: #fff;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 32px;
  font-weight: 800;
  color: var(--color-text-primary);
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-tertiary);
  font-weight: 500;
}

.stat-percent {
  font-size: 12px;
  color: var(--color-text-secondary);
  background: var(--color-bg-glass);
  padding: 2px 8px;
  border-radius: 10px;
  width: fit-content;
}

/* Main Content */
.main-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* Filter Section */
.filter-section {
  padding: 20px;
  border-radius: 16px;
  border: 1px solid var(--color-border);
}

.filter-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.filter-tab {
  padding: 10px 18px;
  border-radius: 12px;
  font-size: 14px;
  color: var(--color-text-tertiary);
  cursor: pointer;
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.filter-tab:hover {
  background: var(--color-bg-glass);
  color: var(--color-text-secondary);
}

.filter-tab.active {
  background: var(--color-bg-glass-hover);
  color: var(--color-text-primary);
  font-weight: 600;
}

.tab-count {
  background: var(--color-bg-glass);
  color: var(--color-text-secondary);
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 18px;
  text-align: center;
  font-weight: 600;
}

.filter-tab.active .tab-count {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.filter-controls {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.search-input {
  width: 240px;
}

.search-input :deep(.el-input__wrapper) {
  background: var(--color-bg-secondary);
  border-radius: 20px;
  border: 1px solid var(--color-border);
  box-shadow: none;
}

.search-input :deep(.el-input__wrapper:hover),
.search-input :deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-text-primary);
}

.filter-select {
  width: 180px;
}

.filter-select :deep(.el-input__wrapper) {
  background: var(--color-bg-secondary);
  border-radius: 20px;
  border: 1px solid var(--color-border);
  box-shadow: none;
}

.filter-select :deep(.el-input__wrapper:hover),
.filter-select :deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-text-primary);
}

.search-btn {
  background: var(--color-text-primary);
  border: none;
  color: var(--color-bg-primary);
  padding: 10px 20px;
  border-radius: 20px;
  font-weight: 500;
  transition: all var(--transition-fast);
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.reset-btn {
  color: var(--color-text-tertiary);
}

/* Review List Container */
.review-list-container {
  padding: 20px;
  border-radius: 16px;
  border: 1px solid var(--color-border);
}

/* Empty State */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px;
  color: var(--color-text-tertiary);
  gap: 16px;
}

.empty-icon {
  font-size: 48px;
  opacity: 0.5;
}

.empty-state p {
  margin: 0;
  font-size: 15px;
}

/* Review List */
.review-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* Review Item */
.review-item {
  background: var(--color-bg-secondary);
  border-radius: 12px;
  padding: 20px;
  transition: all var(--transition-fast);
  border: 1px solid var(--color-border);
  animation: fadeInUp 0.4s ease-out both;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.review-item:hover {
  border-color: var(--color-text-tertiary);
  transform: translateY(-2px);
  background: var(--color-bg-glass);
}

.review-item.low-rating {
  border-left: 3px solid #ef4444;
  background: linear-gradient(to right, rgba(239, 68, 68, 0.05), var(--color-bg-secondary));
}

/* Review Header */
.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.product-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-thumb {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  object-fit: cover;
  background: var(--color-bg-primary);
}

.product-detail {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.product-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  max-width: 240px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-id {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.review-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.review-date {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.rating-tag {
  font-size: 12px;
  padding: 3px 10px;
  border-radius: 10px;
  font-weight: 600;
}

.rating-tag.good {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.rating-tag.medium {
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
}

.rating-tag.bad {
  background: rgba(239, 68, 68, 0.1);
  color: #ef4444;
}

/* Rating Section */
.rating-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.user-display {
  display: flex;
  align-items: center;
  gap: 10px;
}

.username {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-secondary);
}

/* Review Content */
.review-content {
  font-size: 15px;
  color: var(--color-text-primary);
  line-height: 1.7;
  margin: 0 0 14px 0;
}

.review-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.review-thumb {
  width: 72px;
  height: 72px;
  border-radius: 10px;
  object-fit: cover;
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.review-thumb:hover {
  transform: scale(1.05);
}

/* Reply Section */
.reply-section {
  background: var(--color-bg-glass);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 14px;
  border-left: 3px solid var(--color-text-primary);
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  color: var(--color-text-primary);
  font-size: 13px;
  font-weight: 600;
}

.reply-date {
  color: var(--color-text-tertiary);
  font-weight: normal;
  margin-left: auto;
}

.reply-content {
  font-size: 14px;
  color: var(--color-text-primary);
  line-height: 1.6;
  margin: 0;
}

/* Review Footer */
.review-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 14px;
  border-top: 1px solid var(--color-border);
}

.show-control {
  display: flex;
  align-items: center;
  gap: 10px;
}

.show-label {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.reply-btn {
  background: var(--color-bg-glass);
  border: none;
  color: var(--color-text-primary);
  padding: 8px 16px;
  border-radius: 12px;
  font-weight: 500;
  transition: all var(--transition-fast);
}

.reply-btn:hover {
  background: var(--color-bg-glass-hover);
  transform: translateY(-2px);
}

/* Pagination */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 20px;
  margin-top: 20px;
  border-top: 1px solid var(--color-border);
}

.pagination-wrapper :deep(.el-pagination) {
  --el-pagination-button-color: var(--color-text-secondary);
  --el-pagination-button-bg-color: var(--color-bg-secondary);
  --el-pagination-button-border-color: var(--color-border);
}

.pagination-wrapper :deep(.el-pagination.is-background .el-pager li:not(.is-active):hover) {
  color: var(--color-text-primary);
}

.pagination-wrapper :deep(.el-pagination.is-background .el-pager li.is-active) {
  background: var(--color-text-primary);
}

/* Reply Dialog */
.reply-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  background: var(--color-bg-primary);
}

.reply-dialog :deep(.el-dialog__header) {
  background: var(--color-bg-secondary);
  padding: 18px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.reply-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 600;
  font-size: 16px;
}

.reply-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
}

.reply-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--color-text-primary);
}

.reply-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.reply-preview {
  background: var(--color-bg-secondary);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.preview-header {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.preview-img {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  object-fit: cover;
}

.preview-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.preview-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.preview-rating {
  display: flex;
  align-items: center;
  gap: 8px;
}

.preview-user {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.preview-content {
  background: var(--color-bg-primary);
  border-radius: 10px;
  padding: 14px;
  border: 1px solid var(--color-border);
}

.preview-content p {
  font-size: 14px;
  color: var(--color-text-primary);
  line-height: 1.6;
  margin: 0 0 10px 0;
}

.preview-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.preview-images img {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  object-fit: cover;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* Responsive */
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .filter-tabs {
    flex-wrap: wrap;
  }

  .filter-controls {
    flex-direction: column;
    width: 100%;
  }

  .search-input,
  .filter-select {
    width: 100%;
  }
}
</style>
