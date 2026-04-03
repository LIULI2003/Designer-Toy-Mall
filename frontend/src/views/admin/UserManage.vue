<template>
  <div class="user-management">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><User /></el-icon>
        用户管理
      </h1>
      <p class="page-subtitle">共 {{ total }} 位用户</p>
    </div>

    <div class="stats-grid">
      <div class="stat-card glass-card">
        <div class="stat-icon active"><el-icon><CircleCheck /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ activeCount }}</span>
          <span class="stat-label">活跃用户</span>
        </div>
      </div>
      <div class="stat-card glass-card">
        <div class="stat-icon disabled"><el-icon><CircleClose /></el-icon></div>
        <div class="stat-info">
          <span class="stat-value">{{ disabledCount }}</span>
          <span class="stat-label">已禁用</span>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="filter-section glass-card">
        <div class="search-bar-wrapper">
          <el-input
            v-model="keyword"
            placeholder="搜索用户名/昵称..."
            :prefix-icon="Search"
            clearable
            @keyup.enter="handleSearch"
            class="search-input"
          />
          <el-button type="primary" @click="handleSearch" class="search-btn">搜索</el-button>
        </div>
      </div>

      <div class="users-container glass-card" v-loading="loading">
        <div v-if="users.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><Document /></el-icon>
          <p>暂无用户数据</p>
        </div>

        <div v-else class="user-list">
          <div
            v-for="(user, index) in users"
            :key="user.id"
            class="user-item"
            :style="{ animationDelay: `${index * 0.05}s` }"
          >
            <div class="user-avatar">
              <el-image
                v-if="user.avatar"
                :src="user.avatar"
                style="width: 56px; height: 56px; border-radius: 50%;"
                fit="cover"
              />
              <div v-else class="avatar-placeholder">
                <el-icon :size="24"><User /></el-icon>
              </div>
            </div>
            <div class="user-info">
              <div class="user-name">{{ user.username }}</div>
              <div class="user-nickname" v-if="user.nickname">{{ user.nickname }}</div>
              <div class="user-contact">
                <span class="contact-item" v-if="user.email">
                  <el-icon><Message /></el-icon>
                  {{ user.email }}
                </span>
                <span class="contact-item" v-if="user.phone">
                  <el-icon><Phone /></el-icon>
                  {{ user.phone }}
                </span>
              </div>
            </div>
            <div class="user-side">
              <div class="user-date">
                <span class="date-label">注册时间</span>
                <span class="date-value">{{ formatTime(user.createdAt) }}</span>
              </div>
              <div class="status-badge" :class="user.status === 1 || user.status === true ? 'active' : 'inactive'">
                {{ user.status === 1 || user.status === true ? '正常' : '禁用' }}
              </div>
              <div class="user-actions">
                <el-button type="primary" link @click="handleEdit(user)">
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-button
                  :type="user.status === 1 || user.status === true ? 'warning' : 'success'"
                  link
                  @click="handleToggleStatus(user, !(user.status === 1 || user.status === true))"
                >
                  {{ user.status === 1 || user.status === true ? '禁用' : '启用' }}
                </el-button>
              </div>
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
            @size-change="loadUsers"
            @current-change="loadUsers"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="编辑用户" width="500px" destroy-on-close class="user-dialog">
      <el-form :model="form" ref="formRef" label-width="80px" class="user-form">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="头像">
          <el-input v-model="form.avatar" placeholder="请输入头像URL" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, User, Loading, Message, Phone, CircleCheck, CircleClose, Document, Edit } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const users = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const totalActive = ref(0)
const totalDisabled = ref(0)

const activeCount = computed(() => totalActive.value)
const disabledCount = computed(() => totalDisabled.value)

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null,
  nickname: '',
  email: '',
  phone: '',
  avatar: '',
  status: 1
})

const formatTime = (time) => {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 10)
}

const loadUserStats = async () => {
  try {
    const res = await request({
      url: '/admin/users/stats',
      method: 'get'
    })
    totalActive.value = res.data.active || 0
    totalDisabled.value = res.data.disabled || 0
  } catch (e) {
    console.error(e)
  }
}

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await request({
      url: '/admin/users',
      method: 'get',
      params: {
        page: pageNum.value,
        size: pageSize.value,
        keyword: keyword.value
      }
    })
    users.value = res.data.records || []
    total.value = res.data.total || 0
    loadUserStats()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadUsers()
}

const handleEdit = (row) => {
  Object.assign(form, {
    id: row.id,
    nickname: row.nickname,
    email: row.email,
    phone: row.phone,
    avatar: row.avatar,
    status: row.status
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    await request({ url: '/admin/users', method: 'put', data: form })
    ElMessage.success('修改成功')
    dialogVisible.value = false
    loadUsers()
  } catch (e) {
    console.error(e)
    ElMessage.error('修改失败')
  } finally {
    submitting.value = false
  }
}

const handleToggleStatus = async (row, targetStatus) => {
  try {
    await request({
      url: '/admin/users/status',
      method: 'put',
      data: { userId: row.id, status: targetStatus ? 1 : 0 }
    })
    ElMessage.success(targetStatus ? '用户已启用' : '用户已禁用')
    loadUsers()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadUsers()
  loadUserStats()
})
</script>

<style scoped>
.user-management {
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
  grid-template-columns: repeat(2, 1fr);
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

.stat-icon.disabled {
  background: linear-gradient(135deg, #999, #666);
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

.users-container {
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

.user-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.user-item {
  display: flex;
  gap: 16px;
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

.user-item:hover {
  border-color: var(--color-text-tertiary);
  transform: translateY(-2px);
  background: var(--color-bg-glass);
}

.user-avatar {
  flex-shrink: 0;
}

.avatar-placeholder {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: var(--color-bg-glass);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-tertiary);
}

.user-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.user-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.user-nickname {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.user-contact {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 8px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.contact-item .el-icon {
  font-size: 14px;
}

.user-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
  flex-shrink: 0;
}

.user-date {
  text-align: right;
}

.date-label {
  display: block;
  font-size: 11px;
  color: var(--color-text-tertiary);
  margin-bottom: 2px;
}

.date-value {
  font-size: 13px;
  color: var(--color-text-secondary);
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

.user-actions {
  display: flex;
  gap: 8px;
}

.user-actions .el-button {
  padding: 6px 12px;
  border-radius: 8px;
  font-size: 13px;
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

.user-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  background: var(--color-bg-primary);
}

.user-dialog :deep(.el-dialog__header) {
  background: var(--color-bg-secondary);
  padding: 18px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.user-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 600;
  font-size: 16px;
}

.user-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
}

.user-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--color-text-primary);
}

.user-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.user-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--color-text-secondary);
}

@media (max-width: 1200px) {
  .user-list {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
