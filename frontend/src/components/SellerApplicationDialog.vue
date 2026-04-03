<template>
  <el-dialog
    v-model="dialogVisible"
    title="申请成为商家"
    width="550px"
    :close-on-click-modal="false"
  >
    <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="application-form">
      <el-form-item label="商家名称" prop="sellerName">
        <el-input v-model="form.sellerName" placeholder="请输入商家名称" />
      </el-form-item>
      <el-form-item label="品牌名称" prop="brandName">
        <el-input v-model="form.brandName" placeholder="请输入品牌名称" />
      </el-form-item>
      <el-form-item label="Logo" prop="logo">
        <el-input v-model="form.logo" placeholder="请输入Logo图片URL" />
      </el-form-item>
      <el-form-item label="联系电话" prop="phone">
        <el-input v-model="form.phone" placeholder="请输入联系电话" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入商家登录用户名" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="loading">提交申请</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { submitSellerApplication, getMySellerApplication } from '@/api/sellerApplication'

const dialogVisible = ref(false)
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  sellerName: '',
  brandName: '',
  logo: '',
  phone: '',
  email: '',
  username: ''
})

const rules = {
  sellerName: [
    { required: true, message: '请输入商家名称', trigger: 'blur' }
  ],
  brandName: [
    { required: true, message: '请输入品牌名称', trigger: 'blur' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ]
}

const emit = defineEmits(['success'])

watch(dialogVisible, async (val) => {
  if (val) {
    await loadMyApplication()
  }
})

const loadMyApplication = async () => {
  try {
    const res = await getMySellerApplication()
    if (res.code === 200 && res.data) {
      Object.assign(form, res.data)
    }
  } catch (e) {
    console.error('获取申请状态失败:', e)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await submitSellerApplication(form)
        if (res.code === 200) {
          ElMessage.success('申请提交成功，请等待管理员审核')
          dialogVisible.value = false
          emit('success')
        } else {
          ElMessage.error(res.message || '提交失败')
        }
      } catch (e) {
        console.error('提交申请失败:', e)
        ElMessage.error(e.response?.data?.message || '提交失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const open = () => {
  dialogVisible.value = true
}

defineExpose({ open })
</script>

<style scoped>
.application-form {
  padding: 16px 0;
}
</style>
