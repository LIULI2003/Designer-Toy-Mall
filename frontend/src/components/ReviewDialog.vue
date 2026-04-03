<template>
  <el-dialog
    v-model="dialogVisible"
    :title="`评价 ${productName}`"
    width="500px"
    :close-on-click-modal="false"
    class="review-dialog"
    destroy-on-close
  >
    <div class="review-form">
      <div class="product-info">
        <img :src="productImage" :alt="productName" class="product-thumb" />
        <div class="product-detail">
          <h4>{{ productName }}</h4>
          <p>¥{{ productPrice }} x {{ productQuantity }}</p>
        </div>
      </div>

      <div class="form-item-inline">
        <label>评分</label>
        <el-rate v-model="form.rating" allow-half show-text>
          <template #text>
            <span class="rating-text">
              {{ ['', '极差', '失望', '一般', '满意', '非常满意'][Math.round(form.rating)] || '' }}
            </span>
          </template>
        </el-rate>
      </div>

      <div class="form-item">
        <label>评价内容</label>
        <el-input
          v-model="form.content"
          type="textarea"
          :rows="4"
          placeholder="请分享您的购买体验...（至少10个字）"
          maxlength="500"
          show-word-limit
        />
      </div>

      <div class="form-item">
        <label>图片（可选）</label>
        <el-input
          v-model="form.images"
          placeholder="图片URL，多个用逗号分隔"
        />
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ submitting ? '提交中...' : '提交评价' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  productId: {
    type: [Number, String],
    required: true
  },
  productName: {
    type: String,
    default: ''
  },
  productImage: {
    type: String,
    default: ''
  },
  productPrice: {
    type: [Number, String],
    default: 0
  },
  productQuantity: {
    type: [Number, String],
    default: 1
  },
  orderId: {
    type: [Number, String],
    required: true
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const form = ref({
  rating: 5,
  content: '',
  images: ''
})

const submitting = ref(false)

const handleSubmit = async () => {
  if (!form.value.content.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  if (!form.value.rating) {
    ElMessage.warning('请选择评分')
    return
  }

  submitting.value = true
  try {
    await request({
      url: `/products/${props.productId}/reviews`,
      method: 'post',
      data: {
        rating: form.value.rating,
        content: form.value.content,
        images: form.value.images,
        orderId: props.orderId
      }
    })
    ElMessage.success('评价提交成功')
    form.value = { rating: 5, content: '', images: '' }
    dialogVisible.value = false
    emit('success')
  } catch (e) {
    console.error('提交评价失败:', e)
    ElMessage.error('提交评价失败')
  } finally {
    submitting.value = false
  }
}

watch(() => props.modelValue, (val) => {
  if (val) {
    form.value = { rating: 5, content: '', images: '' }
  }
})
</script>

<style scoped>
.review-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.product-info {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: var(--color-bg-glass);
  border-radius: var(--radius-md);
}

.product-thumb {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-md);
  object-fit: cover;
  background: var(--color-bg-tertiary);
}

.product-detail {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.product-detail h4 {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.product-detail p {
  margin: 0;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.form-item-inline {
  display: flex;
  align-items: center;
  gap: 16px;
}

.form-item-inline label {
  font-size: 14px;
  color: var(--color-text-secondary);
  font-weight: 500;
  min-width: 50px;
}

.rating-text {
  margin-left: 8px;
  font-size: 13px;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-item label {
  font-size: 14px;
  color: var(--color-text-secondary);
  font-weight: 500;
}

.dialog-footer {
  display: flex;
  justify-content: center;
  gap: 16px;
}

.review-dialog :deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

.review-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  padding: 16px 20px;
  margin: 0;
}

.review-dialog :deep(.el-dialog__title) {
  color: #fff;
  font-weight: 600;
}

.review-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: #fff;
}

.review-dialog :deep(.el-dialog__body) {
  padding: 24px;
}
</style>
