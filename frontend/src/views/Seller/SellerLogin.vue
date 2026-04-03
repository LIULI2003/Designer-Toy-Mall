<template>
  <div class="seller-login-page">
    <div class="login-brand-section">
      <div class="brand-content">
        <div class="brand-logo" @click="$router.push('/')">
          <span class="brand-text">DTM</span>
          <span class="brand-subtitle">Designer Toy Mall</span>
        </div>
        <div class="brand-description">
          <h1>商家中心</h1>
          <p>管理您的店铺和商品</p>
        </div>
        <div class="brand-features">
          <div class="feature-item">
            <el-icon><Goods /></el-icon>
            <span>商品管理</span>
          </div>
          <div class="feature-item">
            <el-icon><Document /></el-icon>
            <span>订单处理</span>
          </div>
          <div class="feature-item">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据统计</span>
          </div>
        </div>
      </div>
    </div>

    <div class="login-form-section">
      <div class="form-container">
        <div class="form-header">
          <h2>商家登录</h2>
          <p>请输入您的账号信息</p>
        </div>

        <el-form :model="loginForm" :rules="rules" ref="loginFormRef" class="login-form">
          <el-form-item prop="username">
            <div class="input-wrapper">
              <el-icon class="input-icon"><User /></el-icon>
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名"
                :prefix-icon="User"
                size="large"
              />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Lock /></el-icon>
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                :prefix-icon="Lock"
                size="large"
                show-password
                @keyup.enter="handleLogin"
              />
            </div>
            <div v-if="loginError" class="error-message">{{ loginError }}</div>
          </el-form-item>

          <el-form-item>
            <button
              type="button"
              class="btn btn-primary login-btn"
              :disabled="loading"
              @click="handleLogin"
            >
              <el-icon v-if="loading" class="loading-icon"><Loading /></el-icon>
              <span>{{ loading ? '登录中...' : '登录' }}</span>
            </button>
          </el-form-item>
        </el-form>

        <div class="form-footer">
          <a class="link" @click="$router.push('/login')">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回前台</span>
          </a>
          <span class="divider">|</span>
          <a class="link apply-link" @click="openApplicationDialog">
            <el-icon><Plus /></el-icon>
            <span>申请成为商家</span>
          </a>
        </div>
      </div>
    </div>

    <SellerApplicationDialog ref="applicationDialogRef" @success="handleApplicationSuccess" />

    <div class="bg-gradient"></div>
    <div class="bg-glow bg-glow-1"></div>
    <div class="bg-glow bg-glow-2"></div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Loading, Goods, Document, DataAnalysis, ArrowLeft, Plus } from '@element-plus/icons-vue'
import request from '@/utils/request'
import SellerApplicationDialog from '@/components/SellerApplicationDialog.vue'

const router = useRouter()
const loginFormRef = ref(null)
const applicationDialogRef = ref(null)
const loading = ref(false)
const loginError = ref('')

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  loginError.value = ''

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await request({
          url: '/seller/auth/login',
          method: 'post',
          data: loginForm
        })
        localStorage.setItem('sellerToken', res.data.token)
        localStorage.setItem('sellerInfo', JSON.stringify(res.data.sellerUser))
        router.push('/seller')
      } catch (e) {
        console.error('登录错误:', e)
        if (e.response) {
          loginError.value = e.response.data?.message || '登录失败'
        } else if (e.message) {
          loginError.value = e.message
        } else {
          loginError.value = '登录失败，请检查网络'
        }
      } finally {
        loading.value = false
      }
    }
  })
}

const openApplicationDialog = () => {
  applicationDialogRef.value?.open()
}

const handleApplicationSuccess = () => {
  console.log('申请提交成功')
}
</script>

<style scoped>
.seller-login-page {
  min-height: 100vh;
  display: flex;
  background: var(--color-bg-primary);
  position: relative;
  overflow: hidden;
}

.bg-gradient {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(ellipse at 20% 20%, rgba(255, 255, 255, 0.03) 0%, transparent 50%),
    radial-gradient(ellipse at 80% 80%, rgba(255, 255, 255, 0.02) 0%, transparent 50%);
  pointer-events: none;
}

.bg-glow {
  position: fixed;
  border-radius: 50%;
  filter: blur(100px);
  pointer-events: none;
}

.bg-glow-1 {
  width: 600px;
  height: 600px;
  background: rgba(255, 193, 7, 0.1);
  top: -200px;
  right: -200px;
}

.bg-glow-2 {
  width: 400px;
  height: 400px;
  background: rgba(255, 87, 34, 0.08);
  bottom: -100px;
  left: -100px;
}

.login-brand-section {
  flex: 1;
  min-width: 420px;
  max-width: 520px;
  background: linear-gradient(135deg, rgba(255, 193, 7, 0.06) 0%, rgba(255, 87, 34, 0.04) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  border-right: 1px solid var(--color-border);
  position: relative;
  z-index: 1;
}

.brand-content {
  text-align: center;
  max-width: 360px;
}

.brand-logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: transform var(--transition-fast);
  margin-bottom: 48px;
}

.brand-logo:hover {
  transform: scale(1.05);
}

.brand-text {
  font-size: 72px;
  font-weight: 800;
  letter-spacing: -3px;
  color: var(--color-text-primary);
  line-height: 1;
  background: linear-gradient(135deg, var(--color-text-primary) 0%, #ffc107 50%, #ff5722 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.brand-subtitle {
  font-size: 14px;
  font-weight: 500;
  letter-spacing: 4px;
  text-transform: uppercase;
  color: var(--color-text-tertiary);
}

.brand-description {
  margin-bottom: 48px;
}

.brand-description h1 {
  font-size: 32px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 12px 0;
  letter-spacing: -0.5px;
}

.brand-description p {
  font-size: 16px;
  color: var(--color-text-tertiary);
  margin: 0;
}

.brand-features {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.feature-item:hover {
  background: var(--color-bg-glass-hover);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.feature-item .el-icon {
  font-size: 20px;
  color: #ffc107;
}

.feature-item span {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-secondary);
}

.login-form-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  z-index: 1;
}

.form-container {
  width: 100%;
  max-width: 420px;
}

.form-header {
  text-align: center;
  margin-bottom: 40px;
}

.form-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.form-header p {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0;
}

.login-form {
  margin-bottom: 24px;
}

.input-wrapper {
  position: relative;
}

.input-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: var(--color-text-tertiary);
  font-size: 18px;
  z-index: 1;
}

:deep(.el-input__wrapper) {
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  padding-left: 44px;
  box-shadow: none;
  transition: all var(--transition-fast);
}

:deep(.el-input__wrapper:hover) {
  border-color: var(--color-border-hover);
}

:deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-text-secondary);
  background: var(--color-bg-glass-hover);
}

:deep(.el-input__inner) {
  color: var(--color-text-primary);
  height: 48px;
}

:deep(.el-input__inner::placeholder) {
  color: var(--color-text-tertiary);
}

.error-message {
  font-size: 12px;
  color: #f56c6c;
  margin-top: 4px;
  text-align: left;
}

.login-btn {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 600;
  margin-top: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.loading-icon {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn {
  padding: 12px 32px;
  font-size: 14px;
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

.btn-primary:hover:not(:disabled) {
  background: var(--color-accent-hover);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.form-footer {
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--color-text-tertiary);
  font-size: 14px;
  text-decoration: none;
  transition: color var(--transition-fast);
  cursor: pointer;
}

.link:hover {
  color: var(--color-text-primary);
}

.link .el-icon {
  font-size: 14px;
}

.divider {
  color: var(--color-border);
}

.apply-link {
  color: var(--color-primary);
}

.apply-link:hover {
  color: var(--color-primary-hover);
}

@media (max-width: 992px) {
  .seller-login-page {
    flex-direction: column;
  }

  .login-brand-section {
    min-width: 100%;
    max-width: 100%;
    padding: 32px 24px;
    border-right: none;
    border-bottom: 1px solid var(--color-border);
  }

  .brand-text {
    font-size: 56px;
  }

  .brand-features {
    display: none;
  }

  .login-form-section {
    min-width: 100%;
    padding: 32px 24px;
  }
}

@media (max-width: 576px) {
  .brand-text {
    font-size: 48px;
  }

  .brand-description h1 {
    font-size: 26px;
  }

  .form-header h2 {
    font-size: 24px;
  }
}
</style>