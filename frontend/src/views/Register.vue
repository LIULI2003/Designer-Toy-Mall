<template>
  <div class="register-page">
    <div class="register-container glass-card">
      <!-- Left Side - Logo -->
      <div class="register-logo-section">
        <div class="project-logo">
          <div class="logo-large" @click="$router.push('/')">
            <span class="logo-text-large">DTM</span>
            <span class="logo-subtitle-large">Designer Toy Mall</span>
          </div>
          <div class="logo-description">
            <p>欢迎来到设计师玩具商城</p>
            <p>开始您的设计玩具之旅</p>
          </div>
        </div>
      </div>

      <!-- Right Side - Register Form -->
      <div class="register-form-section">
        <div class="card-header">
          <h2>创建账户</h2>
          <p>开始您的设计玩具之旅</p>
        </div>

        <el-form :model="registerForm" :rules="rules" ref="registerFormRef" class="register-form">
          <el-form-item prop="username">
            <div class="input-wrapper">
              <el-icon class="input-icon"><User /></el-icon>
              <el-input 
                v-model="registerForm.username" 
                placeholder="请输入用户名"
                size="large"
              />
            </div>
          </el-form-item>

          <el-form-item prop="password">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Lock /></el-icon>
              <el-input 
                v-model="registerForm.password" 
                type="password" 
                placeholder="请输入密码"
                size="large"
                show-password
              />
            </div>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Lock /></el-icon>
              <el-input 
                v-model="registerForm.confirmPassword" 
                type="password" 
                placeholder="请确认密码"
                size="large"
                show-password
              />
            </div>
          </el-form-item>

          <el-form-item prop="nickname">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Avatar /></el-icon>
              <el-input 
                v-model="registerForm.nickname" 
                placeholder="请输入昵称"
                size="large"
              />
            </div>
          </el-form-item>

          <el-form-item prop="email">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Message /></el-icon>
              <el-input 
                v-model="registerForm.email" 
                placeholder="请输入邮箱"
                size="large"
              />
            </div>
          </el-form-item>

          <el-form-item prop="phone">
            <div class="input-wrapper">
              <el-icon class="input-icon"><Phone /></el-icon>
              <el-input 
                v-model="registerForm.phone" 
                placeholder="请输入手机号"
                size="large"
              />
            </div>
          </el-form-item>

          <el-form-item>
            <button 
              type="button" 
              class="btn btn-primary register-btn" 
              :disabled="loading"
              @click="handleRegister"
            >
              <el-icon v-if="loading" class="loading-icon"><Loading /></el-icon>
              <span>{{ loading ? '注册中...' : '注册' }}</span>
            </button>
          </el-form-item>
        </el-form>

        <div class="extra-links">
          <span>已有账号？</span>
          <a class="link" @click="$router.push('/login')">立即登录</a>
        </div>

        <!-- Footer -->
        <div class="footer">
          <p>&copy; 2024 Designer Toy Mall. All rights reserved.</p>
        </div>
      </div>
    </div>

    <!-- Background Elements -->
    <div class="bg-gradient"></div>
    <div class="bg-glow bg-glow-1"></div>
    <div class="bg-glow bg-glow-2"></div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Avatar, Message, Phone, Loading } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { register } from '@/api/auth'
import { encryptPassword } from '@/utils/md5'

const router = useRouter()
const userStore = useUserStore()
const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: '',
  phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!registerFormRef.value) return

  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const { confirmPassword, ...registerData } = registerForm
        // 移除MD5加密，直接传递明文密码
        // registerData.password = encryptPassword(registerData.password)
        const res = await register(registerData)
        userStore.setUserInfo(res.data.userInfo)
        userStore.setToken(res.data.token)
        ElMessage.success('注册成功')
        router.push('/')
      } catch (e) {
        console.error(e)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-primary);
  position: relative;
  overflow: hidden;
  padding: 40px 20px;
}

/* Background Effects */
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
  background: rgba(255, 255, 255, 0.03);
  top: -200px;
  right: -200px;
}

.bg-glow-2 {
  width: 400px;
  height: 400px;
  background: rgba(255, 255, 255, 0.02);
  bottom: -100px;
  left: -100px;
}

/* Container */
.register-container {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 900px;
  display: flex;
  overflow: hidden;
}

/* Left Side - Logo */
.register-logo-section {
  flex: 1;
  min-width: 380px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1) 0%, rgba(255, 255, 255, 0.05) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  border-right: 1px solid var(--color-border);
}

/* Right Side - Register Form */
.register-form-section {
  flex: 1;
  min-width: 380px;
  padding: 40px;
  display: flex;
  flex-direction: column;
}

/* Project Logo */
.project-logo {
  text-align: center;
}

.logo-large {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: transform var(--transition-fast);
  margin-bottom: 32px;
}

.logo-large:hover {
  transform: scale(1.05);
}

.logo-text-large {
  font-size: 64px;
  font-weight: 800;
  letter-spacing: -3px;
  color: var(--color-text-primary);
  line-height: 1;
}

.logo-subtitle-large {
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 4px;
  text-transform: uppercase;
  color: var(--color-text-tertiary);
}

.logo-description {
  margin-top: 24px;
}

.logo-description p {
  font-size: 16px;
  color: var(--color-text-secondary);
  margin: 8px 0;
  line-height: 1.4;
}

.card-header {
  text-align: center;
  margin-bottom: 24px;
}

.card-header h2 {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.card-header p {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0;
}

/* Form */
.register-form {
  margin-bottom: 20px;
}

:deep(.el-form-item) {
  margin-bottom: 16px;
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
  height: 44px;
}

:deep(.el-input__inner::placeholder) {
  color: var(--color-text-tertiary);
}

/* Register Button */
.register-btn {
  width: 100%;
  height: 48px;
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

.register-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* Extra Links */
.extra-links {
  text-align: center;
  font-size: 14px;
  color: var(--color-text-tertiary);
}

.link {
  color: var(--color-text-primary);
  font-weight: 500;
  margin-left: 4px;
  text-decoration: none;
  transition: color var(--transition-fast);
}

.link:hover {
  color: var(--color-accent-hover);
}

/* Footer */
.footer {
  text-align: center;
  margin-top: 32px;
}

.footer p {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin: 0;
}

/* Buttons */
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
  box-shadow: 0 4px 20px rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

/* Responsive */
@media (max-width: 992px) {
  .register-container {
    flex-direction: column;
    max-width: 420px;
  }
  
  .register-logo-section,
  .register-form-section {
    min-width: 100%;
  }
  
  .register-logo-section {
    border-right: none;
    border-bottom: 1px solid var(--color-border);
    height: 300px;
  }
  
  .logo-text-large {
    font-size: 48px;
  }
  
  .logo-subtitle-large {
    font-size: 14px;
  }
}

@media (max-width: 576px) {
  .register-page {
    padding: 20px 16px;
  }
  
  .register-logo-section,
  .register-form-section {
    padding: 32px 24px;
  }
  
  .logo-text-large {
    font-size: 42px;
  }
  
  .card-header h2 {
    font-size: 24px;
  }
  
  .logo-description p {
    font-size: 14px;
  }
}
</style>
