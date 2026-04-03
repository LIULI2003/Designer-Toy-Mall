<template>
  <div class="category-management">
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><Folder /></el-icon>
        分类管理
      </h1>
      <p class="page-subtitle">共 {{ totalCategories }} 个分类</p>
    </div>

    <div class="main-content">
      <div class="filter-section glass-card">
        <div class="search-bar-wrapper">
          <el-button type="primary" class="add-btn" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加分类
          </el-button>
        </div>
      </div>

      <div class="categories-container glass-card" v-loading="loading">
        <div v-if="categories.length === 0 && !loading" class="empty-state">
          <el-icon class="empty-icon"><Folder /></el-icon>
          <p>暂无分类数据</p>
          <el-button type="primary" @click="handleAdd">添加第一个分类</el-button>
        </div>

        <div v-else class="category-list">
          <div
            v-for="(category, index) in categories"
            :key="category.id"
            class="category-card"
            :style="{ animationDelay: `${index * 0.05}s` }"
            @mouseenter="hoveredCategoryId = category.id"
            @mouseleave="hoveredCategoryId = null"
          >
            <div class="category-main">
              <div class="category-left">
                <div class="category-icon">{{ getCategoryIcon(category.name) }}</div>
                <div class="category-info">
                  <div class="category-name">{{ category.name }}</div>
                  <div class="category-meta">
                    <span class="meta-item">排序: {{ category.sort }}</span>
                    <el-tag :type="category.status === 1 ? 'success' : 'info'" size="small">
                      {{ category.status === 1 ? '启用' : '禁用' }}
                    </el-tag>
                  </div>
                </div>
              </div>
              <div class="category-right">
                <el-button type="primary" link @click="handleEdit(category)">
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-button type="danger" link @click="handleDelete(category)">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </div>
            </div>
            
            <transition name="slide">
              <div v-if="hasChildren(category) && hoveredCategoryId === category.id" class="children-section">
                <div class="children-header">
                  <span>子分类</span>
                  <el-button type="primary" link size="small" @click="handleAddChild(category)">
                    <el-icon><Plus /></el-icon>
                    添加
                  </el-button>
                </div>
                <div class="children-list">
                  <div
                    v-for="child in category.children"
                    :key="child.id"
                    class="child-card"
                  >
                    <div class="child-icon">📁</div>
                    <div class="child-info">
                      <div class="child-name">{{ child.name }}</div>
                      <div class="child-meta">
                        <span>排序: {{ child.sort }}</span>
                        <el-tag :type="child.status === 1 ? 'success' : 'info'" size="small">
                          {{ child.status === 1 ? '启用' : '禁用' }}
                        </el-tag>
                      </div>
                    </div>
                    <div class="child-actions">
                      <el-button type="primary" link size="small" @click="handleEdit(child)">
                        <el-icon><Edit /></el-icon>
                      </el-button>
                      <el-button type="danger" link size="small" @click="handleDelete(child)">
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
            </transition>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : '添加分类'"
      width="500px"
      destroy-on-close
      class="category-dialog"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="category-form">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>

        <el-form-item label="父分类" prop="parentId">
          <el-cascader
            v-model="form.parentId"
            :options="categoryOptions"
            :props="{ value: 'id', label: 'name', checkStrictly: true, emitPath: false }"
            placeholder="选择父分类（不选则为顶级分类）"
            clearable
            style="width: 100%"
          />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Folder, Plus, Edit, Delete } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const categories = ref([])
const categoryOptions = ref([])
const hoveredCategoryId = ref(null)

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  parentId: 0,
  sort: 0,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const hasChildren = (category) => {
  return category.children && category.children.length > 0
}

const totalCategories = computed(() => {
  const countCategories = (items) => {
    let count = items.length
    items.forEach(item => {
      if (item.children && item.children.length > 0) {
        count += countCategories(item.children)
      }
    })
    return count
  }
  return countCategories(categories.value)
})

const getCategoryIcon = (name) => {
  const icons = {
    '手办模型': '🎭',
    '盲盒': '🎁',
    '积木': '🧱',
    '玩偶公仔': '🧸',
    '卡通衍生品': '🎨'
  }
  return icons[name] || '📂'
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', parentId: 0, sort: 0, status: 1 })
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', parentId: row.id, sort: 0, status: 1 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    parentId: row.parentId,
    sort: row.sort,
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
          await request({ url: '/admin/categories', method: 'put', data: form })
          ElMessage.success('修改成功')
        } else {
          await request({ url: '/admin/categories', method: 'post', data: form })
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadCategories()
      } catch (e) {
        console.error(e)
        ElMessage.error('操作失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该分类吗？', '提示', { type: 'warning' })
    await request({ url: `/admin/categories/${row.id}`, method: 'delete' })
    ElMessage.success('删除成功')
    loadCategories()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
}

const buildTree = (data) => {
  const map = new Map()
  const roots = []

  data.forEach(item => {
    map.set(item.id, { ...item, children: [] })
  })

  data.forEach(item => {
    if (item.parentId === 0) {
      roots.push(map.get(item.id))
    } else {
      const parent = map.get(item.parentId)
      if (parent) {
        parent.children.push(map.get(item.id))
      }
    }
  })

  return roots
}

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await request({ url: '/admin/categories', method: 'get' })
    const allCategories = res.data || []
    categories.value = buildTree(allCategories)
    categoryOptions.value = allCategories
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.category-management {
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

.categories-container {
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

.category-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.category-card {
  display: flex;
  flex-direction: column;
  background: var(--color-bg-secondary);
  border-radius: 12px;
  padding: 20px;
  transition: all var(--transition-fast);
  border: 1px solid var(--color-border);
  animation: fadeInUp 0.4s ease-out both;
  gap: 16px;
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

.category-card:hover {
  border-color: var(--color-text-tertiary);
  transform: translateY(-2px);
  background: var(--color-bg-glass);
}

.category-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.category-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.category-icon {
  font-size: 32px;
  flex-shrink: 0;
}

.category-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.category-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.category-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.category-meta .meta-item {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.category-right {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.category-right .el-button {
  font-size: 13px;
}

.children-section {
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
}

.children-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-secondary);
}

.children-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.child-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  background: var(--color-bg-primary);
  border-radius: 10px;
  transition: all 0.2s ease;
}

.child-card:hover {
  background: var(--color-bg-glass);
}

.child-icon {
  font-size: 20px;
  flex-shrink: 0;
}

.child-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.child-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.child-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.child-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.category-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
  background: var(--color-bg-primary);
}

.category-dialog :deep(.el-dialog__header) {
  background: var(--color-bg-secondary);
  padding: 18px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.category-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 600;
  font-size: 16px;
}

.category-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
}

.category-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: var(--color-text-primary);
}

.category-dialog :deep(.el-dialog__body) {
  padding: 20px;
}

.category-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--color-text-primary);
}

/* 过渡动画 */
.slide-enter-active,
.slide-leave-active {
  transition: all 0.3s ease;
  overflow: hidden;
}

.slide-enter-from,
.slide-leave-to {
  opacity: 0;
  max-height: 0;
  margin-top: 0;
  padding-top: 0;
}

.slide-enter-to,
.slide-leave-from {
  opacity: 1;
  max-height: 1000px;
}
</style>
