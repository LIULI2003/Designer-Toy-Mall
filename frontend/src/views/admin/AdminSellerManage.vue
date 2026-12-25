<template>
  <div class="seller-management">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><Shop /></el-icon>
        商家管理
      </h1>
      <p class="page-subtitle">
        <span v-if="activeTab === 'sellers'">共 {{ total }} 家商家</span>
        <span v-else>共 {{ applicationTotal }} 条申请</span>
      </p>
    </div>

    <div class="tab-section glass-card">
      <div class="tab-container">
        <button
          :class="['tab-btn', { active: activeTab === 'sellers' }]"
          @click="activeTab = 'sellers'; loadSellers()"
        >
          <div class="tab-icon">
            <el-icon><Shop /></el-icon>
          </div>
          <div class="tab-content">
            <span class="tab-title">商家管理</span>
            <span class="tab-desc">管理所有商家信息</span>
          </div>
          <div class="tab-arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </button>
        <button
          :class="['tab-btn', { active: activeTab === 'applications' }]"
          @click="activeTab = 'applications'; loadApplications()"
        >
          <div class="tab-icon applications">
            <el-icon><Tickets /></el-icon>
          </div>
          <div class="tab-content">
            <span class="tab-title">商家申请</span>
            <span class="tab-desc">审核商家入驻申请</span>
          </div>
          <div class="tab-badge" v-if="applicationCounts.pending > 0">
            {{ applicationCounts.pending }}
          </div>
          <div class="tab-arrow" v-else>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </button>
      </div>
    </div>

    <div v-if="activeTab === 'sellers'" class="main-content">
      <div class="stats-grid">
        <div class="stat-card glass-card">
          <div class="stat-icon active"><el-icon><CircleCheck /></el-icon></div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.active || 0 }}</span>
            <span class="stat-label">营业中</span>
          </div>
        </div>
        <div class="stat-card glass-card">
          <div class="stat-icon inactive"><el-icon><CircleClose /></el-icon></div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.inactive || 0 }}</span>
            <span class="stat-label">已下线</span>
          </div>
        </div>
        <div class="stat-card glass-card">
          <div class="stat-icon total"><el-icon><Shop /></el-icon></div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.total || 0 }}</span>
            <span class="stat-label">商家总数</span>
          </div>
        </div>
      </div>

      <div class="filter-section glass-card">
        <div class="search-bar-wrapper">
          <el-input
            v-model="keyword"
            placeholder="搜索商家名称/品牌..."
            :prefix-icon="Search"
            clearable
            @keyup.enter="handleSearch"
            class="search-input"
          />
          <el-select v-model="statusFilter" placeholder="状态筛选" clearable @change="handleSearch" class="status-select">
            <el-option label="营业中" :value="1" />
            <el-option label="已下线" :value="0" />
          </el-select>
          <el-button type="primary" @click="handleSearch" class="search-btn">搜索</el-button>
          <el-button @click="handleReset" class="reset-btn">重置</el-button>
        </div>
      </div>

      <div class="sellers-container glass-card" v-loading="loading">
        <div v-if="sellers.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><Document /></el-icon>
          <p>暂无商家数据</p>
        </div>

        <div v-else class="seller-list">
          <div
            v-for="(seller, index) in sellers"
            :key="seller.id"
            class="seller-item"
            :style="{ animationDelay: `${index * 0.05}s` }"
          >
            <div class="seller-logo">
              <el-image
                v-if="seller.logo"
                :src="seller.logo"
                style="width: 64px; height: 64px; border-radius: var(--radius-md);"
                fit="cover"
              />
              <div v-else class="logo-placeholder">
                <el-icon :size="28"><Shop /></el-icon>
              </div>
            </div>
            <div class="seller-info">
              <div class="seller-name">{{ seller.sellerName || '商家' + seller.id }}</div>
              <div class="seller-brand" v-if="seller.brandName">
                <el-tag size="small" type="info">{{ seller.brandName }}</el-tag>
              </div>
              <div class="seller-contact">
                <span class="contact-item" v-if="seller.contactPhone">
                  <el-icon><Phone /></el-icon>
                  {{ seller.contactPhone }}
                </span>
                <span class="contact-item" v-if="seller.contactEmail">
                  <el-icon><Message /></el-icon>
                  {{ seller.contactEmail }}
                </span>
              </div>
            </div>
            <div class="seller-side">
              <div class="seller-date">
                <span class="date-label">入驻时间</span>
                <span class="date-value">{{ formatTime(seller.createdAt) }}</span>
              </div>
              <div class="status-badge" :class="seller.status === 1 ? 'active' : 'inactive'">
                {{ seller.status === 1 ? '营业中' : '已下线' }}
              </div>
              <div class="seller-actions">
                <el-button type="primary" link @click="handleEdit(seller)">
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-button
                  :type="seller.status === 1 ? 'warning' : 'success'"
                  link
                  @click="handleToggleStatus(seller)"
                >
                  {{ seller.status === 1 ? '下线' : '上线' }}
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="pagination-wrapper" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="loadSellers"
          />
        </div>
      </div>
    </div>

    <div v-else class="main-content">
      <div class="stats-grid application-stats">
        <div class="stat-card glass-card">
          <div class="stat-icon pending"><el-icon><Clock /></el-icon></div>
          <div class="stat-info">
            <span class="stat-value">{{ applicationCounts.pending || 0 }}</span>
            <span class="stat-label">待审核</span>
          </div>
        </div>
        <div class="stat-card glass-card">
          <div class="stat-icon approved"><el-icon><CircleCheck /></el-icon></div>
          <div class="stat-info">
            <span class="stat-value">{{ applicationCounts.approved || 0 }}</span>
            <span class="stat-label">已通过</span>
          </div>
        </div>
        <div class="stat-card glass-card">
          <div class="stat-icon rejected"><el-icon><CircleClose /></el-icon></div>
          <div class="stat-info">
            <span class="stat-value">{{ applicationCounts.rejected || 0 }}</span>
            <span class="stat-label">已拒绝</span>
          </div>
        </div>
      </div>

      <div class="filter-section glass-card">
        <div class="search-bar-wrapper">
          <el-select v-model="applicationStatus" placeholder="状态筛选" clearable @change="loadApplications" class="status-select">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
          <el-button @click="loadApplications" class="search-btn">刷新</el-button>
        </div>
      </div>

      <div class="sellers-container glass-card" v-loading="applicationLoading">
        <div v-if="applications.length === 0 && !applicationLoading" class="empty-state">
          <el-icon class="empty-icon"><Document /></el-icon>
          <p>暂无申请记录</p>
        </div>

        <div v-else class="seller-list">
          <div
            v-for="(app, index) in applications"
            :key="app.id"
            class="seller-item application-item"
            :style="{ animationDelay: `${index * 0.05}s` }"
          >
            <div class="seller-logo">
              <el-image
                v-if="app.logo"
                :src="app.logo"
                style="width: 64px; height: 64px; border-radius: var(--radius-md);"
                fit="cover"
              />
              <div v-else class="logo-placeholder">
                <el-icon :size="28"><Shop /></el-icon>
              </div>
            </div>
            <div class="seller-info">
              <div class="seller-name">{{ app.sellerName }}</div>
              <div class="seller-brand" v-if="app.brandName">
                <el-tag size="small" type="info">{{ app.brandName }}</el-tag>
              </div>
              <div class="seller-contact">
                <span class="contact-item">
                  <el-icon><User /></el-icon>
                  {{ app.username }}
                </span>
                <span class="contact-item" v-if="app.phone">
                  <el-icon><Phone /></el-icon>
                  {{ app.phone }}
                </span>
                <span class="contact-item" v-if="app.email">
                  <el-icon><Message /></el-icon>
                  {{ app.email }}
                </span>
              </div>
            </div>
            <div class="seller-side">
              <div class="seller-date">
                <span class="date-label">申请时间</span>
                <span class="date-value">{{ formatTime(app.createdAt) }}</span>
              </div>
              <div :class="['status-badge', app.status?.toLowerCase()]">
                {{ getApplicationStatusText(app.status) }}
              </div>
              <div class="seller-actions" v-if="app.status === 'PENDING'">
                <el-button type="success" link @click="handleApprove(app)">
                  <el-icon><CircleCheck /></el-icon>
                  通过
                </el-button>
                <el-button type="danger" link @click="handleReject(app)">
                  <el-icon><CircleClose /></el-icon>
                  拒绝
                </el-button>
              </div>
              <div class="reject-reason" v-else-if="app.status === 'REJECTED' && app.rejectReason">
                <span class="reason-label">拒绝原因：</span>
                <span class="reason-text">{{ app.rejectReason }}</span>
              </div>
              <div class="password-info" v-else-if="app.status === 'APPROVED'">
                <div class="password-row" v-if="app.password">
                  <span class="password-label">用户名：</span>
                  <span class="password-value">{{ app.username }}</span>
                </div>
                <div class="password-row" v-if="app.password">
                  <span class="password-label">密码：</span>
                  <span class="password-value">{{ app.password }}</span>
                </div>
                <el-button v-else type="primary" size="small" @click="handleGeneratePassword(app)">
                  生成密码
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="pagination-wrapper" v-if="applicationTotal > 0">
          <el-pagination
            v-model:current-page="applicationPage"
            :page-size="applicationPageSize"
            :total="applicationTotal"
            layout="total, prev, pager, next"
            @current-change="loadApplications"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="100px" class="seller-form">
        <el-form-item label="商家名称">
          <el-input v-model="form.sellerName" placeholder="请输入商家名称" />
        </el-form-item>
        <el-form-item label="品牌名称">
          <el-input v-model="form.brandName" placeholder="请输入品牌名称" />
        </el-form-item>
        <el-form-item label="Logo">
          <el-input v-model="form.logo" placeholder="请输入Logo URL" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="联系邮箱">
          <el-input v-model="form.contactEmail" placeholder="请输入联系邮箱" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入商家简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rejectDialogVisible" title="拒绝申请" width="400px">
      <div class="reject-form">
        <p class="reject-info">
          拒绝 <strong>{{ currentApp?.sellerName }}</strong> 的商家申请
        </p>
        <el-input
          v-model="rejectReason"
          type="textarea"
          :rows="3"
          placeholder="请输入拒绝原因"
        />
      </div>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>

    <!-- Custom Confirm Dialog -->
    <el-dialog
      v-model="confirmDialogVisible"
      width="400px"
      :show-close="false"
      class="confirm-dialog"
    >
      <div class="confirm-dialog-content">
        <div class="confirm-dialog-icon">
          <el-icon><Warning /></el-icon>
        </div>
        <h3 class="confirm-dialog-title">{{ confirmDialogTitle }}</h3>
        <p class="confirm-dialog-desc">{{ confirmDialogMessage }}</p>
        <div class="confirm-dialog-actions">
          <button class="btn btn-secondary" @click="handleConfirmCancel">取消</button>
          <button class="btn btn-primary" @click="handleConfirmOk">确定</button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Edit, Phone, Message, Shop, CircleCheck, CircleClose, Document, Clock, Tickets, User, ArrowRight, Warning } from '@element-plus/icons-vue'
import { getAdminSellers, updateAdminSeller, updateAdminSellerStatus, getAdminSellerStats, getAdminSellerById } from '@/api/adminSeller'
import { getAdminSellerApplications, approveSellerApplication, rejectSellerApplication, getAdminSellerApplicationCounts, generateSellerApplicationPassword } from '@/api/sellerApplication'

const loading = ref(false)
const sellers = ref([])
const keyword = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const stats = reactive({
  total: 0,
  active: 0,
  inactive: 0
})

const activeTab = ref('sellers')
const applications = ref([])
const applicationStatus = ref('')
const applicationPage = ref(1)
const applicationPageSize = ref(10)
const applicationTotal = ref(0)
const applicationLoading = ref(false)
const applicationCounts = reactive({
  pending: 0,
  approved: 0,
  rejected: 0
})

const dialogVisible = ref(false)
const dialogTitle = ref('编辑商家')
const form = reactive({
  id: null,
  sellerName: '',
  brandName: '',
  logo: '',
  contactPhone: '',
  contactEmail: '',
  address: '',
  description: ''
})

const rejectDialogVisible = ref(false)
const currentApp = ref(null)
const rejectReason = ref('')
const confirmDialogVisible = ref(false)
const confirmDialogTitle = ref('')
const confirmDialogMessage = ref('')
let confirmCallback = null

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

const getApplicationStatusText = (status) => {
  const map = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝'
  }
  return map[status] || status
}

const loadStats = async () => {
  try {
    const res = await getAdminSellerStats()
    if (res.code === 200 && res.data) {
      stats.total = res.data.total || 0
      stats.active = res.data.active || 0
      stats.inactive = res.data.inactive || 0
    }
  } catch (e) {
    console.error('加载统计失败:', e)
  }
}

const loadApplicationCounts = async () => {
  try {
    const res = await getAdminSellerApplicationCounts()
    if (res.code === 200 && res.data) {
      applicationCounts.pending = res.data.pending || 0
      applicationCounts.approved = res.data.approved || 0
      applicationCounts.rejected = res.data.rejected || 0
    }
  } catch (e) {
    console.error('加载申请统计失败:', e)
  }
}

const loadSellers = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (keyword.value) {
      params.keyword = keyword.value
    }
    if (statusFilter.value !== '') {
      params.status = statusFilter.value
    }
    const res = await getAdminSellers(params)
    if (res.code === 200) {
      sellers.value = res.data?.records || res.data || []
      total.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载商家列表失败:', e)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const loadApplications = async () => {
  applicationLoading.value = true
  try {
    const params = {
      page: applicationPage.value,
      size: applicationPageSize.value
    }
    if (applicationStatus.value) {
      params.status = applicationStatus.value
    }
    const res = await getAdminSellerApplications(params)
    if (res.code === 200) {
      applications.value = res.data?.records || res.data || []
      applicationTotal.value = res.data?.total || 0
    }
  } catch (e) {
    console.error('加载申请列表失败:', e)
    ElMessage.error('加载失败')
  } finally {
    applicationLoading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadSellers()
}

const handleReset = () => {
  keyword.value = ''
  statusFilter.value = ''
  currentPage.value = 1
  loadSellers()
}

const handleEdit = async (seller) => {
  dialogTitle.value = '编辑商家'
  try {
    const res = await getAdminSellerById(seller.id)
    if (res.code === 200) {
      Object.assign(form, res.data || seller)
      dialogVisible.value = true
    }
  } catch (e) {
    Object.assign(form, seller)
    dialogVisible.value = true
  }
}

const handleSave = async () => {
  try {
    const res = await updateAdminSeller(form)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadSellers()
      loadStats()
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (e) {
    console.error('保存失败:', e)
    ElMessage.error('保存失败')
  }
}

const handleToggleStatus = async (seller) => {
  const action = seller.status === 1 ? '下线' : '上线'
  confirmDialogTitle.value = action === '下线' ? '下线确认' : '上线确认'
  confirmDialogMessage.value = `确定要${action}商家"${seller.sellerName || seller.brandName || seller.id}"吗？`
  
  confirmCallback = async () => {
    const newStatus = seller.status === 1 ? 0 : 1
    const res = await updateAdminSellerStatus(seller.id, newStatus)
    if (res.code === 200) {
      ElMessage.success(`${action}成功`)
      loadSellers()
      loadStats()
    } else {
      ElMessage.error(res.message || `${action}失败`)
    }
  }
  
  confirmDialogVisible.value = true
}

const handleApprove = async (app) => {
  confirmDialogTitle.value = '确认通过'
  confirmDialogMessage.value = `确定要通过"${app.sellerName}"的商家申请吗？`
  
  confirmCallback = async () => {
    const res = await approveSellerApplication(app.id)
    if (res.code === 200) {
      ElMessage.success('已通过申请')
      loadApplications()
      loadApplicationCounts()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  }
  
  confirmDialogVisible.value = true
}

const handleConfirmOk = async () => {
  if (confirmCallback) {
    try {
      await confirmCallback()
    } catch (e) {
      console.error('操作失败:', e)
      ElMessage.error('操作失败')
    }
  }
  confirmDialogVisible.value = false
  confirmCallback = null
}

const handleConfirmCancel = () => {
  confirmDialogVisible.value = false
  confirmCallback = null
}

const handleReject = (app) => {
  currentApp.value = app
  rejectReason.value = ''
  rejectDialogVisible.value = true
}

const confirmReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  try {
    const res = await rejectSellerApplication(currentApp.value.id, rejectReason.value)
    if (res.code === 200) {
      ElMessage.success('已拒绝申请')
      rejectDialogVisible.value = false
      loadApplications()
      loadApplicationCounts()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (e) {
    console.error('操作失败:', e)
    ElMessage.error('操作失败')
  }
}

const handleGeneratePassword = async (app) => {
  confirmDialogTitle.value = '生成密码'
  confirmDialogMessage.value = `确定要为"${app.sellerName}"生成新的6位随机密码吗？`

  confirmCallback = async () => {
    const res = await generateSellerApplicationPassword(app.id)
    if (res.code === 200) {
      ElMessage.success('密码生成成功')
      loadApplications()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  }

  confirmDialogVisible.value = true
}

onMounted(() => {
  loadStats()
  loadSellers()
  loadApplicationCounts()
  loadApplications()
})
</script>

<style scoped>
.seller-management {
  padding: 24px;
  min-height: 100%;
}

.page-header {
  margin-bottom: 24px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px;
}

.page-subtitle {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0;
}

.tab-section {
  margin-bottom: 20px;
  padding: 20px 24px;
}

.tab-container {
  display: flex;
  gap: 16px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.active {
  background: var(--color-success-light);
  color: var(--color-success);
}

.stat-icon.inactive {
  background: var(--color-danger-light);
  color: var(--color-danger);
}

.stat-icon.total {
  background: var(--color-primary-light);
  color: var(--color-primary);
}

.stat-icon.pending {
  background: #fff3e0;
  color: #f57c00;
}

.stat-icon.approved {
  background: var(--color-success-light);
  color: var(--color-success);
}

.stat-icon.rejected {
  background: var(--color-danger-light);
  color: var(--color-danger);
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.main-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.filter-section {
  padding: 16px 20px;
}

.search-bar-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  width: 280px;
}

.status-select {
  width: 140px;
}

.search-btn {
  flex-shrink: 0;
}

.reset-btn {
  flex-shrink: 0;
}

.sellers-container {
  padding: 20px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: var(--color-text-secondary);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  color: var(--color-text-placeholder);
}

.seller-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.seller-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 16px 12px;
  background: var(--color-bg-primary);
  border-radius: var(--radius-md);
  border: 1px solid var(--color-border);
  transition: all var(--transition-fast);
  animation: fadeInUp 0.3s ease forwards;
  opacity: 0;
}

.seller-item:hover {
  border-color: var(--color-primary);
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  background: linear-gradient(135deg, var(--color-bg-primary), var(--color-bg-secondary));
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

.seller-logo {
  flex-shrink: 0;
}

.logo-placeholder {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  background: linear-gradient(135deg, var(--color-bg-secondary), var(--color-bg-glass));
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-placeholder);
}

.seller-info {
  flex: 1;
  min-width: 0;
  text-align: center;
  width: 100%;
}

.seller-name {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 3px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}

.seller-brand {
  margin-bottom: 6px;
}

.seller-contact {
  display: flex;
  flex-direction: column;
  gap: 3px;
  align-items: center;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 3px;
  font-size: 11px;
  color: var(--color-text-secondary);
}

.seller-side {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  width: 100%;
}

.seller-date {
  text-align: center;
}

.date-label {
  font-size: 10px;
  color: var(--color-text-tertiary);
  display: block;
}

.date-value {
  font-size: 11px;
  color: var(--color-text-secondary);
}

.status-badge {
  padding: 2px 8px;
  border-radius: 8px;
  font-size: 10px;
}

.status-badge.active {
  background: var(--color-success-light);
  color: var(--color-success);
}

.status-badge.inactive {
  background: var(--color-danger-light);
  color: var(--color-danger);
}

.status-badge.pending {
  background: #fff3e0;
  color: #f57c00;
}

.status-badge.approved {
  background: var(--color-success-light);
  color: var(--color-success);
}

.status-badge.rejected {
  background: var(--color-danger-light);
  color: var(--color-danger);
}

.seller-actions {
  display: flex;
  gap: 5px;
  justify-content: center;
  width: 100%;
  flex-wrap: wrap;
}

.seller-actions .el-button {
  padding: 6px 10px;
  font-size: 11px;
}

.reject-reason {
  font-size: 12px;
  color: var(--color-text-secondary);
  max-width: 150px;
  text-align: right;
}

.reject-reason .reason-label {
  color: var(--color-text-tertiary);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border-light);
}

.seller-form {
  padding: 16px 0;
}

.reject-form {
  padding: 16px 0;
}

.reject-info {
  margin: 0 0 16px;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.reject-info strong {
  color: var(--color-text-primary);
}

.tab-section {
  margin-bottom: 20px;
  padding: 0;
  background: transparent;
}

.tab-container {
  display: flex;
  gap: 24px;
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px 28px;
  border: 2px solid transparent;
  border-radius: 20px;
  background: #ffffff;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  flex: 1;
  position: relative;
  overflow: visible;
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.06);
}

.tab-btn:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.12);
}

.tab-btn.active {
  background: #ffffff;
  box-shadow: 0 8px 32px rgba(99, 102, 241, 0.15);
}

.tab-icon {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-light));
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.3);
}

.tab-icon.applications {
  background: linear-gradient(135deg, #f59e0b, #fbbf24);
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
}

.tab-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
  text-align: left;
  flex: 1;
}

.tab-title {
  font-size: 17px;
  font-weight: 700;
  color: #1f2937;
}

.tab-desc {
  font-size: 13px;
  color: #6b7280;
}

.tab-arrow {
  color: #9ca3af;
  font-size: 20px;
  transition: transform 0.3s ease, color 0.3s ease;
}

.tab-btn:hover .tab-arrow {
  transform: translateX(6px);
  color: var(--color-primary);
}

.tab-badge {
  background: #ef4444;
  color: white;
  padding: 5px 14px;
  border-radius: 14px;
  font-size: 14px;
  font-weight: 700;
  animation: pulse 2s infinite;
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.08);
  }
}
</style>

<style>
/* Confirm Dialog Styles - 放在非 scoped 的 style 标签中，因为 el-dialog 挂载在 body 上 */
.confirm-dialog .el-dialog {
  border-radius: var(--radius-xl);
}

.confirm-dialog-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  text-align: center;
}

.confirm-dialog-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-glass);
  border-radius: 50%;
  margin-bottom: 20px;
}

.confirm-dialog-icon .el-icon {
  font-size: 32px;
  color: var(--color-text-secondary);
}

.confirm-dialog-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.confirm-dialog-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0 0 28px 0;
}

.confirm-dialog-actions {
  display: flex;
  gap: 12px;
  width: 100%;
}

.confirm-dialog-actions .btn {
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

.confirm-dialog-actions .btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.confirm-dialog-actions .btn-primary:hover {
  background: var(--color-accent-hover);
}

.confirm-dialog-actions .btn-secondary {
  background: transparent;
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
}

.confirm-dialog-actions .btn-secondary:hover {
  color: var(--color-text-primary);
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass);
}
</style>
