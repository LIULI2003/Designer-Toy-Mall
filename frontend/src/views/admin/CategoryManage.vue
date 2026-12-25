<template>
  <div class="category-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-left">
          <div class="header-icon">
            <el-icon :size="32"><FolderOpened /></el-icon>
          </div>
          <div class="header-text">
            <h1 class="page-title">分类管理</h1>
            <p class="page-subtitle">共 {{ totalCategories }} 个分类</p>
          </div>
        </div>
        <el-button type="primary" class="add-btn" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          添加分类
        </el-button>
      </div>
    </div>

    <div class="categories-container" v-loading="loading">
      <div v-if="categories.length === 0 && !loading" class="empty-state">
        <div class="empty-icon">
          <el-icon :size="64"><Folder /></el-icon>
        </div>
        <h3>暂无分类数据</h3>
        <p>点击上方按钮添加第一个分类</p>
        <el-button type="primary" @click="handleAdd">添加分类</el-button>
      </div>

      <div v-else class="category-grid">
        <div
          v-for="(category, index) in categories"
          :key="category.id"
          class="category-card"
          :class="{ 'has-children': hasChildren(category) }"
          :style="{ animationDelay: `${index * 0.05}s` }"
          @mouseleave="collapseExpand(category.id)"
        >
          <div class="card-main" @mouseenter="toggleExpand(category.id, category)">
            <div class="card-expand" v-if="hasChildren(category)">
              <el-icon
                class="expand-icon"
                :class="{ 'is-expanded': expandedState[category.id] }"
                :size="16"
              >
                <ArrowRight />
              </el-icon>
            </div>
            <div class="card-expand" v-else style="width: 20px;"></div>

            <div class="card-icon" :class="{ 'icon-active': category.status === 1 }">
              <el-icon :size="28">
                <component :is="getCategoryIcon(category.name)" />
              </el-icon>
            </div>

            <div class="card-content">
              <div class="card-title">{{ category.name }}</div>
              <div class="card-meta">
                <span class="meta-sort">排序 {{ category.sort }}</span>
                <el-tag
                  :type="category.status === 1 ? 'success' : 'info'"
                  size="small"
                  class="status-tag"
                >
                  {{ category.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </div>
            </div>

            <div class="card-actions" @click.stop>
              <el-button
                type="primary"
                link
                class="action-btn"
                @click="handleEdit(category)"
              >
                <el-icon :size="16"><Edit /></el-icon>
              </el-button>
              <el-button
                type="danger"
                link
                class="action-btn"
                @click="handleDelete(category)"
              >
                <el-icon :size="16"><Delete /></el-icon>
              </el-button>
              <el-button
                v-if="hasChildren(category)"
                type="warning"
                link
                class="action-btn child-add"
                @click="handleAddChild(category)"
              >
                <el-icon :size="16"><Plus /></el-icon>
              </el-button>
            </div>
          </div>

          <div v-if="hasChildren(category) && expandedState[category.id]" class="children-panel">
              <div class="children-divider"></div>
              <div class="children-list">
                <div
                  v-for="(child, index) in category.children"
                  :key="child.id"
                  class="child-item"
                  :style="{ animationDelay: `${index * 0.08}s` }"
                >
                  <div class="child-icon" :class="{ 'icon-active': child.status === 1 }">
                    <el-icon :size="18"><Folder /></el-icon>
                  </div>
                  <div class="child-content">
                    <span class="child-name">{{ child.name }}</span>
                    <el-tag
                      :type="child.status === 1 ? 'success' : 'info'"
                      size="small"
                    >
                      {{ child.status === 1 ? '启用' : '禁用' }}
                    </el-tag>
                  </div>
                  <div class="child-actions">
                    <el-button type="primary" link size="small" @click="handleEdit(child)">
                      <el-icon :size="14"><Edit /></el-icon>
                    </el-button>
                    <el-button type="danger" link size="small" @click="handleDelete(child)">
                      <el-icon :size="14"><Delete /></el-icon>
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑分类' : '添加分类'"
      width="480px"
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
          <span class="status-label">{{ form.status === 1 ? '启用' : '禁用' }}</span>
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
import { Folder, FolderOpened, Plus, Edit, Delete, ArrowRight, Goods, PriceTag, Grid, Present, Tickets } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const categories = ref([])
const categoryOptions = ref([])
const expandedState = ref({})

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

const toggleExpand = (id, category) => {
  // 鼠标悬停时展开
  if (hasChildren(category)) {
    expandedState.value = {
      ...expandedState.value,
      [id]: true
    }
  }
}

const collapseExpand = (id) => {
  // 鼠标移开时收起
  expandedState.value = {
    ...expandedState.value,
    [id]: false
  }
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
    '手办模型': Goods,
    '盲盒': PriceTag,
    '积木': Grid,
    '玩偶公仔': Present,
    '卡通衍生品': Tickets
  }
  return icons[name] || Folder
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
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.08) 0%, rgba(118, 75, 162, 0.08) 100%);
  border-radius: 20px;
  padding: 24px 28px;
  border: 1px solid rgba(102, 126, 234, 0.15);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  color: #fff;
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
}

.header-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  line-height: 1.2;
}

.page-subtitle {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0;
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: #fff;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

.add-btn:active {
  transform: translateY(0);
}

.categories-container {
  min-height: 400px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  text-align: center;
}

.empty-icon {
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-radius: 50%;
  color: var(--color-text-tertiary);
  margin-bottom: 24px;
}

.empty-state h3 {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.empty-state p {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0 0 24px 0;
}

.category-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}

.category-card {
  background: var(--color-bg-secondary);
  border-radius: 16px;
  border: 1px solid var(--color-border);
  overflow: hidden;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  animation: fadeInUp 0.4s ease-out both;
}

.category-card:hover {
  border-color: rgba(102, 126, 234, 0.4);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.12);
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.card-main {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  cursor: pointer;
}

.card-expand {
  flex-shrink: 0;
  width: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.expand-icon {
  color: var(--color-text-tertiary);
  transition: transform 0.45s cubic-bezier(0.32, 0.72, 0, 1);
}

.expand-icon.is-expanded {
  transform: rotate(90deg);
}

.card-icon {
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-primary);
  border-radius: 12px;
  color: var(--color-text-tertiary);
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}

.card-icon.icon-active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.15) 0%, rgba(118, 75, 162, 0.15) 100%);
  color: #667eea;
}

.card-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}

.meta-sort {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.status-tag {
  transform: scale(0.85);
  transform-origin: left;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.action-btn {
  width: 32px;
  height: 32px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  transition: all 0.15s ease;
}

.action-btn:hover {
  background: var(--color-bg-primary);
}

.action-btn.child-add {
  color: #e6a23c;
}

.children-panel {
  overflow: hidden;
}

.children-divider {
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--color-border), transparent);
  margin: 0 20px;
}

.children-list {
  padding: 12px 20px 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.child-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 14px;
  background: var(--color-bg-primary);
  border-radius: 10px;
  transition: all 0.2s ease;
  animation: fadeInUpItem 0.5s cubic-bezier(0.32, 0.72, 0, 1) forwards;
  opacity: 0;
  animation-fill-mode: both;
}

@keyframes fadeInUpItem {
  from {
    opacity: 0;
    transform: translateX(-8px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.child-item:hover {
  background: var(--color-bg-glass);
}

.child-icon {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-secondary);
  border-radius: 8px;
  color: var(--color-text-tertiary);
  transition: all 0.15s ease;
}

.child-icon.icon-active {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  color: #667eea;
}

.child-content {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.child-name {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.child-actions {
  display: flex;
  align-items: center;
  gap: 2px;
}

.children-panel {
  overflow: hidden;
  animation: slideDown 0.6s cubic-bezier(0.32, 0.72, 0, 1) forwards;
  transform-origin: top;
}

@keyframes slideDown {
  from {
    opacity: 0;
    max-height: 0;
    padding-top: 0;
    padding-bottom: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    max-height: 500px;
    transform: translateY(0);
  }
}

.category-dialog :deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
  background: var(--color-bg-primary);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.2);
}

.category-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, var(--color-bg-secondary) 0%, var(--color-bg-primary) 100%);
  padding: 20px 24px;
  margin: 0;
  border-bottom: 1px solid var(--color-border);
}

.category-dialog :deep(.el-dialog__title) {
  color: var(--color-text-primary);
  font-weight: 600;
  font-size: 17px;
}

.category-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: var(--color-text-tertiary);
  transition: all 0.2s ease;
}

.category-dialog :deep(.el-dialog__headerbtn:hover .el-dialog__close) {
  color: #667eea;
  transform: rotate(90deg);
}

.category-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.category-dialog :deep(.el-fade-enter-active),
.category-dialog :deep(.el-fade-leave-active) {
  transition: opacity 0.2s, transform 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.category-dialog :deep(.el-fade-enter-from) {
  opacity: 0;
  transform: scale(0.95) translateY(-10px);
}

.category-dialog :deep(.el-fade-leave-to) {
  opacity: 0;
  transform: scale(0.98);
}

.category-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--color-text-primary);
}

.status-label {
  margin-left: 12px;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
