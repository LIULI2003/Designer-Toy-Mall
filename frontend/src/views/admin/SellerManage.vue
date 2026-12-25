<template>
  <div class="seller-management">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><Shop /></el-icon>
        商家管理
      </h1>
      <p class="page-subtitle">共 {{ total }} 位商家</p>
    </div>

    <div class="stats-grid">
      <div class="stat-card glass-card">
        <div class="stat-icon active"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ activeCount }}</span>
          <span class="stat-label">营业中</span>
        </div>
      </div>
      <div class="stat-card glass-card">
        <div class="stat-icon inactive"><el-icon><CircleClose /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ inactiveCount }}</span>
          <span class="stat-label">已禁用</span>
        </div>
      </div>
      <div class="stat-card glass-card" v-if="unreadCount > 0">
        <div class="stat-icon message"><el-icon><ChatDotRound /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ unreadCount }}</span>
          <span class="stat-label">未读消息</span>
        </div>
      </div>
    </div>

    <div class="main-content">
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
          <el-button type="primary" @click="handleSearch" class="search-btn">搜索</el-button>
          <el-button type="primary" @click="handleAdd" class="add-btn">
            <el-icon><Plus /></el-icon>
            添加商家
          </el-button>
        </div>
      </div>

      <div class="sellers-container glass-card" v-loading="loading">
        <div v-if="sellers.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><Document /></el-icon>
          <p>暂无商家数据</p>
          <el-button type="primary" @click="handleAdd">添加第一个商家</el-button>
        </div>

        <div v-else class="seller-list">
          <div
            v-for="(seller, index) in sellers"
            :key="seller.id"
            class="seller-item"
            :style="{ animationDelay: `${index * 0.05}s` }"
            @click="handleViewDetail(seller)"
          >
          <div class="seller-logo">
            <img v-if="seller.logo" :src="seller.logo" :alt="seller.sellerName" />
            <span v-else class="logo-placeholder">🏪</span>
          </div>
          <div class="seller-info">
            <div class="seller-name">{{ seller.sellerName }}</div>
            <div class="seller-brand">
              <span class="brand-tag">{{ seller.brandName }}</span>
            </div>
            <div class="seller-contact">
              <span v-if="seller.contactPerson" class="contact-item">
                <span class="contact-icon">👤</span>
                {{ seller.contactPerson }}
              </span>
              <span v-if="seller.contactPhone" class="contact-item">
                <span class="contact-icon">📱</span>
                {{ seller.contactPhone }}
              </span>
            </div>
          </div>
          <div class="seller-status">
            <span :class="['status-badge', seller.status === 1 ? 'active' : 'inactive']">
              {{ seller.status === 1 ? '营业中' : '已禁用' }}
            </span>
          </div>
          <div class="seller-actions" @click.stop>
            <el-button type="primary" text size="small" @click="handleEdit(seller)">编辑</el-button>
            <el-button type="warning" text size="small" @click="handleMessage(seller)">
              <el-icon><ChatDotRound /></el-icon>
              沟通
            </el-button>
            <el-button
              :type="seller.status === 1 ? 'danger' : 'success'"
              text
              size="small"
              @click="handleToggleStatus(seller)"
            >
              {{ seller.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </div>
        </div>

        </div>

        <div class="pagination-wrapper" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadSellers"
            @current-change="loadSellers"
          />
        </div>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑商家' : '添加商家'"
      width="600px"
      destroy-on-close
      class="seller-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="seller-form">
        <el-form-item label="商家名称" prop="sellerName">
          <el-input v-model="form.sellerName" placeholder="请输入商家名称" />
        </el-form-item>
        <el-form-item label="品牌名称" prop="brandName">
          <el-input v-model="form.brandName" placeholder="请输入品牌名称" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="form.contactPerson" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="邮箱" prop="contactEmail">
          <el-input v-model="form.contactEmail" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="商家Logo" prop="logo">
          <el-input v-model="form.logo" placeholder="请输入Logo URL" />
        </el-form-item>
        <el-form-item label="商家描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入商家描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">营业中</el-radio>
            <el-radio :label="0">已禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting" class="confirm-btn">确定</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="messageDialogVisible"
      :title="'与 ' + currentSellerName + ' 沟通'"
      width="700px"
      destroy-on-close
      class="message-dialog"
    >
      <div class="message-container">
        <div class="message-list" ref="messageListRef">
          <div
            v-for="msg in messageList"
            :key="msg.id"
            :class="['message-item', msg.senderType === 'ADMIN' ? 'admin' : 'seller']"
          >
            <div class="message-content">{{ msg.content }}</div>
            <div class="message-time">{{ formatTime(msg.createdAt) }}</div>
          </div>
          <div v-if="messageList.length === 0" class="no-messages">
            暂无消息，开始对话吧
          </div>
        </div>
        <div class="message-input">
          <el-input
            v-model="messageContent"
            type="textarea"
            :rows="2"
            placeholder="输入消息..."
            @keyup.enter.ctrl="handleSendMessage"
          />
          <el-button type="primary" @click="handleSendMessage" class="send-btn">
            <el-icon><Promotion /></el-icon>
            发送
          </el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="detailDialogVisible"
      title="商家详情"
      width="600px"
      destroy-on-close
      class="detail-dialog"
    >
      <div v-if="currentSeller" class="seller-detail">
        <div class="detail-header">
          <div class="detail-logo">
            <img v-if="currentSeller.logo" :src="currentSeller.logo" :alt="currentSeller.sellerName" />
            <span v-else class="logo-placeholder">🏪</span>
          </div>
          <div class="detail-title">
            <h3>{{ currentSeller.sellerName }}</h3>
            <span :class="['status-badge', currentSeller.status === 1 ? 'active' : 'inactive']">
              {{ currentSeller.status === 1 ? '营业中' : '已禁用' }}
            </span>
          </div>
        </div>
        <div class="detail-section">
          <h4>基本信息</h4>
          <div class="detail-row">
            <span class="label">品牌名称</span>
            <span class="value">{{ currentSeller.brandName || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">联系人</span>
            <span class="value">{{ currentSeller.contactPerson || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">联系电话</span>
            <span class="value">{{ currentSeller.contactPhone || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">邮箱</span>
            <span class="value">{{ currentSeller.contactEmail || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">创建时间</span>
            <span class="value">{{ formatTime(currentSeller.createdAt) }}</span>
          </div>
        </div>
        <div class="detail-section" v-if="currentSeller.description">
          <h4>商家描述</h4>
          <div class="description-text">{{ currentSeller.description }}</div>
        </div>
      </div>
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
import { Search, Loading, ChatDotRound, Promotion, Shop, CircleCheck, CircleClose, Plus, Document, Warning } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const sellers = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const activeCount = ref(0)
const inactiveCount = ref(0)
const unreadCount = ref(0)

const dialogVisible = ref(false)
const messageDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const confirmDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const currentSeller = ref(null)
const currentSellerName = ref('')
const messageList = ref([])
const messageContent = ref('')
const messageListRef = ref(null)
const confirmDialogTitle = ref('')
const confirmDialogMessage = ref('')
let confirmCallback = null

const form = reactive({
  id: null,
  sellerName: '',
  brandName: '',
  contactPerson: '',
  contactPhone: '',
  contactEmail: '',
  logo: '',
  description: '',
  status: 1
})

const rules = {
  sellerName: [{ required: true, message: '请输入商家名称', trigger: 'blur' }],
  brandName: [{ required: true, message: '请输入品牌名称', trigger: 'blur' }]
}

const loadSellers = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/admin/sellers',
      method: 'get',
      params: {
        page: pageNum.value,
        size: pageSize.value,
        keyword: keyword.value
      }
    })
    sellers.value = res.data.records || []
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
      url: '/admin/sellers/stats',
      method: 'get'
    })
    activeCount.value = res.data.active || 0
    inactiveCount.value = res.data.inactive || 0
    unreadCount.value = res.data.unreadMessages || 0
  } catch (e) {
    console.error(e)
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadSellers()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    sellerName: '',
    brandName: '',
    contactPerson: '',
    contactPhone: '',
    contactEmail: '',
    logo: '',
    description: '',
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    sellerName: row.sellerName,
    brandName: row.brandName,
    contactPerson: row.contactPerson,
    contactPhone: row.contactPhone,
    contactEmail: row.contactEmail,
    logo: row.logo,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (isEdit.value) {
          await request({ url: '/admin/sellers', method: 'put', data: form })
          ElMessage.success('修改成功')
        } else {
          await request({ url: '/admin/sellers', method: 'post', data: form })
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadSellers()
        loadStats()
      } catch (e) {
        console.error(e)
        ElMessage.error('操作失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleToggleStatus = async (row) => {
  const targetStatus = row.status === 1 ? 0 : 1
  const action = row.status === 1 ? '下线' : '启用'
  
  confirmDialogTitle.value = action === '下线' ? '下线确认' : '启用确认'
  confirmDialogMessage.value = `确定要${action}商家"${row.sellerName}"吗?`
  
  confirmCallback = async () => {
    await request({
      url: '/admin/sellers/status',
      method: 'put',
      data: { id: row.id, status: targetStatus }
    })
    
    ElMessage.success(targetStatus === 1 ? '商家已启用' : '商家已禁用')
    loadSellers()
    loadStats()
  }
  
  confirmDialogVisible.value = true
}

const handleConfirmOk = async () => {
  if (confirmCallback) {
    try {
      await confirmCallback()
    } catch (e) {
      console.error(e)
    }
  }
  confirmDialogVisible.value = false
  confirmCallback = null
}

const handleConfirmCancel = () => {
  confirmDialogVisible.value = false
  confirmCallback = null
}

const handleViewDetail = (row) => {
  currentSeller.value = row
  detailDialogVisible.value = true
}

const handleMessage = async (row) => {
  currentSeller.value = row
  currentSellerName.value = row.sellerName
  messageDialogVisible.value = true
  await loadMessages(row.id)
}

const loadMessages = async (sellerId) => {
  try {
    const res = await request({
      url: '/admin/sellers/messages',
      method: 'get',
      params: { sellerId }
    })
    messageList.value = res.data.records || []

    const unreadIds = messageList.value
      .filter(m => m.senderType === 'SELLER' && m.isRead === 0)
      .map(m => m.id)
    if (unreadIds.length > 0) {
      await request({
        url: '/admin/sellers/messages/read',
        method: 'put',
        data: { ids: unreadIds }
      })
    }

    setTimeout(() => {
      if (messageListRef.value) {
        messageListRef.value.scrollTop = messageListRef.value.scrollHeight
      }
    }, 100)
  } catch (e) {
    console.error(e)
  }
}

const handleSendMessage = async () => {
  if (!messageContent.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }
  try {
    await request({
      url: '/admin/sellers/messages',
      method: 'post',
      data: {
        sellerId: currentSeller.value.id,
        content: messageContent.value.trim(),
        senderType: 'ADMIN'
      }
    })
    messageContent.value = ''
    await loadMessages(currentSeller.value.id)
  } catch (e) {
    console.error(e)
    ElMessage.error('发送失败')
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

onMounted(() => {
  loadSellers()
  loadStats()
})
</script>

<style scoped>
.seller-management {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 20px 0;
}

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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.stat-card {
  padding: 24px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all var(--transition-fast);
  border: 1px solid var(--color-border);
  cursor: pointer;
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
}

.stat-icon.active {
  background: linear-gradient(135deg, #22c55e, #16a34a);
}

.stat-icon.inactive {
  background: linear-gradient(135deg, #999, #666);
}

.stat-icon.message {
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

.main-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.filter-section {
  padding: 20px;
  border-radius: 16px;
  border: 1px solid var(--color-border);
}

.search-bar-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input {
  flex: 1;
  max-width: 400px;
}

.add-btn {
  background: var(--color-text-primary);
  border-color: var(--color-text-primary);
}

.sellers-container {
  padding: 20px;
  border-radius: 16px;
  border: 1px solid var(--color-border);
}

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

.seller-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.seller-item {
  display: flex;
  gap: 16px;
  background: var(--color-bg-secondary);
  border-radius: 12px;
  padding: 20px;
  transition: all var(--transition-fast);
  border: 1px solid var(--color-border);
  animation: fadeInUp 0.4s ease-out both;
  cursor: pointer;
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

.seller-item:hover {
  border-color: var(--color-text-tertiary);
  transform: translateY(-2px);
  background: var(--color-bg-glass);
}

.seller-logo {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  overflow: hidden;
  flex-shrink: 0;
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
}

.seller-logo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.logo-placeholder {
  font-size: 28px;
}

.seller-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.seller-name {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 4px;
}

.seller-brand {
  margin-bottom: 6px;
}

.brand-tag {
  display: inline-block;
  padding: 2px 8px;
  background: rgba(78, 205, 196, 0.1);
  color: #4ECDC4;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 500;
}

.seller-contact {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.contact-icon {
  font-size: 12px;
}

.seller-side {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  align-items: flex-end;
  flex-shrink: 0;
  gap: 12px;
}

.seller-status {
  flex-shrink: 0;
}

.status-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.status-badge.active {
  background: rgba(34, 197, 94, 0.1);
  color: #22c55e;
}

.status-badge.inactive {
  background: rgba(153, 153, 153, 0.1);
  color: #999;
}

.seller-actions {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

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

.seller-dialog :deep(.el-dialog),
.message-dialog :deep(.el-dialog),
.detail-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  background: var(--color-bg-primary);
}

.seller-dialog :deep(.el-dialog__header),
.message-dialog :deep(.el-dialog__header),
.detail-dialog :deep(.el-dialog__header) {
  background: var(--color-bg-secondary);
  padding: 18px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.seller-dialog :deep(.el-dialog__title),
.message-dialog :deep(.el-dialog__title),
.detail-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 600;
  font-size: 16px;
}

.seller-dialog :deep(.el-dialog__headerbtn .el-dialog__close),
.message-dialog :deep(.el-dialog__headerbtn .el-dialog__close),
.detail-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
}

.seller-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close),
.message-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close),
.detail-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--color-text-primary);
}

.seller-dialog :deep(.el-dialog__body),
.message-dialog :deep(.el-dialog__body),
.detail-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.seller-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--color-text-secondary);
}

.seller-form :deep(.el-input__wrapper),
.seller-form :deep(.el-textarea__inner) {
  border-radius: 8px;
}

.message-container {
  display: flex;
  flex-direction: column;
  height: 400px;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: var(--color-bg-secondary);
  border-radius: 12px;
  margin-bottom: 12px;
}

.message-item {
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
}

.message-item.admin {
  align-items: flex-end;
}

.message-item.seller {
  align-items: flex-start;
}

.message-content {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
}

.message-item.admin .message-content {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.message-item.seller .message-content {
  background: var(--color-bg-primary);
  color: var(--color-text-primary);
  border: 1px solid var(--color-border);
}

.message-time {
  font-size: 11px;
  color: var(--color-text-tertiary);
  margin-top: 4px;
}

.no-messages {
  text-align: center;
  color: var(--color-text-tertiary);
  padding: 40px;
}

.message-input {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.message-input :deep(.el-textarea__inner) {
  border-radius: 8px;
}

.send-btn {
  background: var(--color-text-primary);
  border: none;
  color: var(--color-bg-primary);
  padding: 10px 20px;
  border-radius: 8px;
  font-weight: 600;
}

.send-btn:hover {
  opacity: 0.9;
}

.seller-detail {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: var(--color-bg-secondary);
  border-radius: 12px;
}

.detail-logo {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  overflow: hidden;
  background: var(--color-bg-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid var(--color-border);
}

.detail-logo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.detail-title {
  flex: 1;
}

.detail-title h3 {
  margin: 0 0 8px;
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.detail-section {
  padding: 16px;
  background: var(--color-bg-secondary);
  border-radius: 12px;
}

.detail-section h4 {
  margin: 0 0 12px;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  padding-bottom: 8px;
  border-bottom: 1px solid var(--color-border);
}

.detail-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
  font-size: 14px;
}

.detail-row:last-child {
  margin-bottom: 0;
}

.detail-row .label {
  color: var(--color-text-tertiary);
  min-width: 80px;
}

.detail-row .value {
  color: var(--color-text-primary);
}

.description-text {
  font-size: 14px;
  color: var(--color-text-secondary);
  line-height: 1.6;
}

@media (max-width: 1200px) {
  .seller-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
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