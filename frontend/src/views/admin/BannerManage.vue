<template>
  <div class="banner-management">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><Picture /></el-icon>
        轮播图管理
      </h1>
      <p class="page-subtitle">共 {{ banners.length }} 张轮播图</p>
    </div>

    <div class="main-content">
      <div class="filter-section glass-card">
        <div class="search-bar-wrapper">
          <el-button type="primary" class="add-btn" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加轮播图
          </el-button>
        </div>
      </div>

      <div class="banners-container glass-card" v-loading="loading">
        <div v-if="banners.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><Picture /></el-icon>
          <p>暂无轮播图数据</p>
          <el-button type="primary" @click="handleAdd">添加第一张轮播图</el-button>
        </div>

        <div v-else class="banner-list">
          <div
            v-for="banner in banners"
            :key="banner.id"
            class="banner-card"
          >
            <div class="banner-main">
              <div class="banner-left">
                <div class="banner-image">
                  <img :src="banner.image" :alt="banner.title || '轮播图'" />
                </div>
                <div class="banner-info">
                  <div class="banner-title">{{ banner.title || '无标题' }}</div>
                  <div class="banner-meta">
                    <span class="meta-item">排序: {{ banner.sort }}</span>
                    <span class="meta-item">
                      <span :class="['status-badge', (banner.status === 1 || banner.status === true) ? 'active' : 'inactive']">
                        {{ banner.status === 1 || banner.status === true ? '启用' : '禁用' }}
                      </span>
                    </span>
                  </div>
                  <div class="banner-link" v-if="banner.link">
                    <span class="link-icon">🔗</span>
                    跳转: {{ banner.link }}
                  </div>
                </div>
              </div>
              <div class="banner-right">
                <el-button type="primary" link @click="handleEdit(banner)">
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-button
                  :type="banner.status === 1 || banner.status === true ? 'warning' : 'success'"
                  link
                  @click="handleToggleStatus(banner, !(banner.status === 1 || banner.status === true))"
                >
                  <el-icon><Switch /></el-icon>
                  {{ banner.status === 1 || banner.status === true ? '禁用' : '启用' }}
                </el-button>
                <el-button type="danger" link @click="handleDelete(banner)">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑轮播图' : '添加轮播图'"
      width="500px"
      destroy-on-close
      class="banner-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px" class="banner-form">
        <el-form-item label="图片" prop="image" required>
          <el-upload
            class="image-uploader"
            :show-file-list="false"
            :on-success="handleImageSuccess"
            :before-upload="beforeImageUpload"
            :headers="uploadHeaders"
            action="/api/upload"
            accept="image/*"
          >
            <img v-if="form.image" :src="form.image" class="image-preview" />
            <el-icon v-else class="image-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="image-url-input-wrapper">
            <el-input v-model="form.image" placeholder="或输入图片URL" />
          </div>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="跳转链接" prop="link">
          <el-input v-model="form.link" placeholder="例如: /product/1 或 /products" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
          <span style="margin-left: 10px; font-size: 14px; color: #666;">
            {{ form.status === 1 ? '启用' : '禁用' }}
          </span>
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Switch, Picture } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const banners = ref([])

const uploadHeaders = computed(() => {
  const token = localStorage.getItem('adminToken')
  return {
    Authorization: token ? `Bearer ${token}` : ''
  }
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  image: '',
  title: '',
  link: '',
  sort: 0,
  status: 1
})

const rules = {
  image: [{ required: true, message: '请上传或输入图片URL', trigger: 'blur' }]
}

const loadBanners = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/admin/banners', method: 'get' })
    banners.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, image: '', title: '', link: '', sort: 0, status: 1 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleImageSuccess = (response) => {
  if (response.code === 200) {
    if (typeof response.data === 'string') {
      form.image = response.data
    } else if (response.data && response.data.url) {
      form.image = response.data.url
    }
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (isEdit.value) {
          await request({ url: `/admin/banners/${form.id}`, method: 'put', data: form })
          ElMessage.success('修改成功')
        } else {
          await request({ url: '/admin/banners', method: 'post', data: form })
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadBanners()
      } catch (e) {
        console.error(e)
        ElMessage.error('操作失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleToggleStatus = async (row, targetStatus) => {
  try {
    await request({
      url: '/admin/banners/status',
      method: 'put',
      data: { id: row.id, status: targetStatus ? 1 : 0 }
    })
    ElMessage.success(targetStatus ? '轮播图已启用' : '轮播图已禁用')
    loadBanners()
  } catch (e) {
    console.error(e)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该轮播图吗？', '提示', { type: 'warning' })
    await request({ url: `/admin/banners/${row.id}`, method: 'delete' })
    ElMessage.success('删除成功')
    loadBanners()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

onMounted(() => {
  loadBanners()
})
</script>

<style scoped>
.banner-management {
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

.add-btn {
  background: var(--color-text-primary);
  border-color: var(--color-text-primary);
}

.banners-container {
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

.banner-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.banner-card {
  display: flex;
  flex-direction: column;
  background: var(--color-bg-secondary);
  border-radius: 12px;
  padding: 20px;
  transition: all var(--transition-fast);
  border: 1px solid var(--color-border);
  gap: 16px;
}

.banner-card:hover {
  border-color: var(--color-text-tertiary);
  transform: translateY(-2px);
  background: var(--color-bg-glass);
}

.banner-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.banner-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.banner-image {
  width: 120px;
  height: 60px;
  border-radius: 12px;
  overflow: hidden;
  background: var(--color-bg-primary);
  flex-shrink: 0;
  border: 1px solid var(--color-border);
}

.banner-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.banner-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.banner-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.banner-meta .meta-item {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.banner-link {
  font-size: 12px;
  color: var(--color-text-tertiary);
  display: flex;
  align-items: center;
  gap: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.link-icon {
  font-size: 12px;
  flex-shrink: 0;
}

.banner-right {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.banner-right .el-button {
  font-size: 13px;
}

.status-badge {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 10px;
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

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.banner-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  background: var(--color-bg-primary);
}

.banner-dialog :deep(.el-dialog__header) {
  background: var(--color-bg-secondary);
  padding: 18px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.banner-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 600;
  font-size: 16px;
}

.banner-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
}

.banner-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--color-text-primary);
}

.banner-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.banner-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--color-text-primary);
}

.image-uploader {
  width: 100%;
  margin-bottom: 12px;
}

.image-uploader :deep(.el-upload) {
  border: 1px dashed var(--color-border);
  border-radius: 12px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all var(--transition-fast);
  width: 100%;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-primary);
}

.image-uploader :deep(.el-upload:hover) {
  border-color: var(--color-primary);
}

.image-uploader-icon {
  font-size: 32px;
  color: var(--color-text-tertiary);
}

.image-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.image-url-input-wrapper {
  margin-top: 8px;
}

@media (max-width: 1024px) {
  .banner-list {
    grid-template-columns: 1fr;
  }
}
</style>
