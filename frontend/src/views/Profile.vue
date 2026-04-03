<template>
  <div class="profile-page">
    <header class="header glass">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">Designer Toy Mall</span>
        </div>
        <button class="back-btn" @click="$router.go(-1)">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </button>
      </div>
    </header>

    <main class="main">
      <div class="container">
        <div class="profile-layout">
          <div class="profile-header glass-card">
            <div class="user-section">
              <div class="avatar-wrapper" @click="openEditProfileDialog">
                <div class="avatar-large">
                  <img v-if="avatarPreview" :src="avatarPreview" alt="avatar" />
                  <span v-else class="avatar-placeholder">{{ avatarText }}</span>
                </div>
                <div class="avatar-edit-overlay">
                  <el-icon><Edit /></el-icon>
                </div>
              </div>
              <div class="user-details">
                <h2 class="username">{{ profileForm.nickname || userStore.userInfo.username }}</h2>
                <p class="user-username">&#64;{{ userStore.userInfo.username }}</p>
                <div class="user-badges">
                  <span class="badge badge-vip" v-if="memberLevel">
                    <el-icon><Medal /></el-icon>
                    {{ memberLevel }}
                  </span>
                  <span class="badge badge-bound" v-if="profileForm.email">
                    <el-icon><Message /></el-icon>
                    邮箱已绑定
                  </span>
                  <span class="badge badge-bound" v-if="profileForm.phone">
                    <el-icon><Phone /></el-icon>
                    手机已绑定
                  </span>
                </div>
              </div>
            </div>
            <div class="user-stats-section">
              <div class="stat-block" @click="$router.push('/orders')">
                <span class="stat-num">{{ stats.orderCount }}</span>
                <span class="stat-lbl">全部订单</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-block" @click="$router.push('/favorite')">
                <span class="stat-num">{{ stats.favoriteCount }}</span>
                <span class="stat-lbl">我的收藏</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-block" @click="$router.push('/cart')">
                <span class="stat-num">{{ stats.cartCount }}</span>
                <span class="stat-lbl">购物车</span>
              </div>
            </div>
          </div>

          <div class="content-grid">
            <div class="left-column">
              <div class="orders-card glass-card">
                <div class="card-head">
                  <h3 class="card-tit">我的订单</h3>
                  <a class="card-more" @click="$router.push('/orders')">
                    全部订单 <el-icon><ArrowRight /></el-icon>
                  </a>
                </div>
                <div class="order-icons-grid">
                  <div class="order-icon-item" @click="$router.push('/orders?status=PENDING')">
                    <div class="order-icon icon-wallet">
                      <el-icon><Wallet /></el-icon>
                    </div>
                    <span class="order-lbl">待支付</span>
                  </div>
                  <div class="order-icon-item" @click="$router.push('/orders?status=CONFIRMED')">
                    <div class="order-icon icon-box">
                      <el-icon><Box /></el-icon>
                    </div>
                    <span class="order-lbl">待发货</span>
                  </div>
                  <div class="order-icon-item" @click="$router.push('/orders?status=DELIVERED')">
                    <div class="order-icon icon-van">
                      <el-icon><Van /></el-icon>
                    </div>
                    <span class="order-lbl">待收货</span>
                  </div>
                  <div class="order-icon-item" @click="$router.push('/after-sales')">
                    <div class="order-icon icon-refund">
                      <el-icon><RefreshRight /></el-icon>
                    </div>
                    <span class="order-lbl">退款/售后</span>
                  </div>
                </div>
              </div>

              <div class="actions-card glass-card">
                <div class="card-head">
                  <h3 class="card-tit">常用功能</h3>
                </div>
                <div class="actions-grid">
                  <div class="action-item" @click="$router.push('/favorite')">
                    <div class="action-ico">
                      <el-icon><Star /></el-icon>
                    </div>
                    <span class="action-lbl">我的收藏</span>
                  </div>
                  <div class="action-item" @click="$router.push('/cart')">
                    <div class="action-ico">
                      <el-icon><ShoppingCart /></el-icon>
                    </div>
                    <span class="action-lbl">购物车</span>
                  </div>
                  <div class="action-item" @click="$router.push('/address')">
                    <div class="action-ico">
                      <el-icon><Location /></el-icon>
                    </div>
                    <span class="action-lbl">收货地址</span>
                  </div>
                  <div class="action-item" @click="openSecurityDialog">
                    <div class="action-ico">
                      <el-icon><Lock /></el-icon>
                    </div>
                    <span class="action-lbl">账号安全</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="right-column">
              <div class="settings-card glass-card">
                <div class="card-head">
                  <h3 class="card-tit">账号设置</h3>
                </div>
                <div class="settings-list">
                  <div class="setting-row" @click="openEditProfileDialog">
                    <div class="setting-l">
                      <div class="setting-ico">
                        <el-icon><User /></el-icon>
                      </div>
                      <div class="setting-info">
                        <span class="setting-tit">编辑资料</span>
                        <span class="setting-sub">修改昵称、头像等信息</span>
                      </div>
                    </div>
                    <el-icon class="setting-arrow"><ArrowRight /></el-icon>
                  </div>
                  <div class="setting-row" @click="openSecurityDialog">
                    <div class="setting-l">
                      <div class="setting-ico">
                        <el-icon><Key /></el-icon>
                      </div>
                      <div class="setting-info">
                        <span class="setting-tit">账号安全</span>
                        <span class="setting-sub">密码、邮箱、手机号管理</span>
                      </div>
                    </div>
                    <el-icon class="setting-arrow"><ArrowRight /></el-icon>
                  </div>
                  <div class="setting-row setting-row-danger" @click="handleLogout">
                    <div class="setting-l">
                      <div class="setting-ico">
                        <el-icon><SwitchButton /></el-icon>
                      </div>
                      <div class="setting-info">
                        <span class="setting-tit setting-tit-danger">退出登录</span>
                        <span class="setting-sub">切换到其他账号</span>
                      </div>
                    </div>
                    <el-icon class="setting-arrow"><ArrowRight /></el-icon>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <el-dialog
      v-model="showEditProfileDialog"
      title="编辑资料"
      width="450px"
      :close-on-click-modal="false"
      class="edit-profile-dialog"
    >
      <div class="avatar-upload-section">
        <div class="avatar-preview-large" @click="triggerAvatarUpload">
          <img v-if="avatarPreview" :src="avatarPreview" alt="avatar" />
          <span v-else class="avatar-placeholder">{{ avatarText }}</span>
          <div class="avatar-overlay">
            <el-icon><Camera /></el-icon>
            <span>点击更换</span>
          </div>
        </div>
        <input
          type="file"
          ref="avatarInput"
          accept="image/*"
          style="display: none"
          @change="handleAvatarChange"
        />
      </div>
      <el-form :model="editForm" label-position="top">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="editForm.gender" class="gender-group">
            <el-radio :label="0">未知</el-radio>
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn btn-outline" @click="showEditProfileDialog = false">取消</button>
          <button class="btn btn-primary" @click="handleSaveProfile">保存</button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showSecurityDialog"
      title="账号安全"
      width="500px"
      :close-on-click-modal="false"
      class="security-dialog"
    >
      <div class="security-dialog-content">
        <div class="security-dialog-item" @click="openEmailDialog">
          <div class="security-dialog-icon">
            <el-icon><Message /></el-icon>
          </div>
          <div class="security-dialog-info">
            <span class="security-dialog-title">邮箱</span>
            <span class="security-dialog-desc">{{ profileForm.email || '未绑定' }}</span>
          </div>
          <span class="security-dialog-action">{{ profileForm.email ? '更换' : '绑定' }}</span>
        </div>
        <div class="security-dialog-item" @click="openPhoneDialog">
          <div class="security-dialog-icon">
            <el-icon><Phone /></el-icon>
          </div>
          <div class="security-dialog-info">
            <span class="security-dialog-title">手机号</span>
            <span class="security-dialog-desc">{{ profileForm.phone || '未绑定' }}</span>
          </div>
          <span class="security-dialog-action">{{ profileForm.phone ? '更换' : '绑定' }}</span>
        </div>
        <div class="security-dialog-item" @click="showPasswordDialog = true">
          <div class="security-dialog-icon">
            <el-icon><Lock /></el-icon>
          </div>
          <div class="security-dialog-info">
            <span class="security-dialog-title">登录密码</span>
            <span class="security-dialog-desc">已设置密码保护</span>
          </div>
          <span class="security-dialog-action">修改</span>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="showPasswordDialog"
      title="修改密码"
      width="450px"
      :close-on-click-modal="false"
      class="password-dialog"
    >
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-position="top">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn btn-outline" @click="showPasswordDialog = false">取消</button>
          <button class="btn btn-primary" @click="handleChangePassword">确认修改</button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showEmailDialog"
      title="更换邮箱"
      width="400px"
      :close-on-click-modal="false"
      class="email-dialog"
    >
      <el-form :model="emailForm" :rules="emailRules" ref="emailFormRef" label-position="top">
        <el-form-item label="新邮箱">
          <el-input v-model="emailForm.email" placeholder="请输入新邮箱地址" />
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <div class="code-input-wrapper">
            <el-input v-model="emailForm.code" placeholder="请输入验证码" />
            <button
              type="button"
              class="btn btn-outline btn-sm"
              :disabled="emailCountdown > 0"
              @click="sendEmailCode"
            >
              {{ emailCountdown > 0 ? `${emailCountdown}s` : '获取验证码' }}
            </button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn btn-outline" @click="showEmailDialog = false">取消</button>
          <button class="btn btn-primary" @click="handleChangeEmail">确认更换</button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showPhoneDialog"
      title="更换手机号"
      width="400px"
      :close-on-click-modal="false"
      class="phone-dialog"
    >
      <el-form :model="phoneForm" :rules="phoneRules" ref="phoneFormRef" label-position="top">
        <el-form-item label="新手机号">
          <el-input v-model="phoneForm.phone" placeholder="请输入新手机号" />
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <div class="code-input-wrapper">
            <el-input v-model="phoneForm.code" placeholder="请输入验证码" />
            <button
              type="button"
              class="btn btn-outline btn-sm"
              :disabled="phoneCountdown > 0"
              @click="sendPhoneCode"
            >
              {{ phoneCountdown > 0 ? `${phoneCountdown}s` : '获取验证码' }}
            </button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <button class="btn btn-outline" @click="showPhoneDialog = false">取消</button>
          <button class="btn btn-primary" @click="handleChangePhone">确认更换</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { ArrowLeft, User, Lock, Star, ShoppingBag, ShoppingCart, Location, View, Message, Phone, Edit, Camera, ArrowRight, Wallet, Box, Van, RefreshRight, Key, SwitchButton, Medal } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getUserInfo, updateUserInfo, updateAvatar, changePassword, sendVerifyCode } from '@/api/auth'
import { getFavoriteList } from '@/api/favorite'
import { getCartList } from '@/api/cart'
import { getOrderCount } from '@/api/order'

const userStore = useUserStore()
const passwordFormRef = ref(null)
const emailFormRef = ref(null)
const phoneFormRef = ref(null)
const showPasswordDialog = ref(false)
const showEmailDialog = ref(false)
const showPhoneDialog = ref(false)
const showEditProfileDialog = ref(false)
const showSecurityDialog = ref(false)
const avatarInput = ref(null)
const avatarFile = ref(null)
const avatarPreview = ref('')
const emailCountdown = ref(0)
const phoneCountdown = ref(0)

const profileForm = reactive({
  nickname: '',
  gender: 0,
  email: '',
  phone: '',
  avatar: ''
})

const editForm = reactive({
  nickname: '',
  gender: 0
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const emailForm = reactive({
  email: '',
  code: ''
})

const phoneForm = reactive({
  phone: '',
  code: ''
})

const emailRules = {
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const phoneRules = {
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }]
}

const stats = reactive({
  orderCount: 0,
  favoriteCount: 0,
  cartCount: 0,
  browsingHistory: 0
})

const memberLevel = computed(() => {
  const level = userStore.userInfo.memberLevel
  if (level === 'VIP') return 'VIP会员'
  if (level === 'SVIP') return '超级VIP'
  return '正式会员'
})

const avatarText = computed(() => {
  const username = userStore.userInfo.username || 'U'
  return username.charAt(0).toUpperCase()
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

onMounted(async () => {
  await loadProfile()
  await loadStats()
})

const loadProfile = async () => {
  try {
    const res = await getUserInfo()
    const info = res.data
    profileForm.nickname = info.nickname || ''
    profileForm.gender = info.gender || 0
    profileForm.email = info.email || ''
    profileForm.phone = info.phone || ''
    profileForm.avatar = info.avatar || ''
    avatarPreview.value = profileForm.avatar || ''
  } catch (e) {
    console.error(e)
  }
}

const loadStats = async () => {
  try {
    const [favorites, cart, orderCountResult] = await Promise.all([
      getFavoriteList().catch(() => ({ data: [] })),
      getCartList().catch(() => ({ data: [] })),
      getOrderCount().catch(() => ({ data: 0 }))
    ])
    stats.favoriteCount = favorites.data?.length || 0
    stats.cartCount = cart.data?.length || 0
    stats.orderCount = orderCountResult.data || 0
  } catch (e) {
    console.error(e)
  }
}

const triggerAvatarUpload = () => {
  avatarInput.value.click()
}

const handleAvatarChange = (event) => {
  const file = event.target.files[0]
  if (!file) return

  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }

  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 2MB')
    return
  }

  avatarFile.value = file
  avatarPreview.value = URL.createObjectURL(file)
}

const openEditProfileDialog = () => {
  editForm.nickname = profileForm.nickname
  editForm.gender = profileForm.gender
  avatarPreview.value = profileForm.avatar || ''
  avatarFile.value = null
  showEditProfileDialog.value = true
}

const handleSaveProfile = async () => {
  try {
    if (avatarFile.value) {
      const formData = new FormData()
      formData.append('avatar', avatarFile.value)
      formData.append('nickname', editForm.nickname)
      formData.append('gender', editForm.gender)
      const res = await updateAvatar(formData)
      const newAvatarUrl = res.data?.avatar || avatarPreview.value
      profileForm.avatar = newAvatarUrl
      avatarPreview.value = newAvatarUrl
      userStore.setUserInfo({
        ...userStore.userInfo,
        avatar: newAvatarUrl,
        nickname: editForm.nickname,
        gender: editForm.gender
      })
    } else {
      await updateUserInfo({
        nickname: editForm.nickname,
        gender: editForm.gender
      })
      profileForm.nickname = editForm.nickname
      profileForm.gender = editForm.gender
      userStore.setUserInfo({
        ...userStore.userInfo,
        nickname: editForm.nickname,
        gender: editForm.gender
      })
    }
    ElMessage.success('保存成功')
    showEditProfileDialog.value = false
  } catch (e) {
    console.error(e)
    ElMessage.error('保存失败')
  }
}

const openSecurityDialog = () => {
  showSecurityDialog.value = true
}

const openEmailDialog = () => {
  emailForm.email = profileForm.email || ''
  emailForm.code = ''
  showEmailDialog.value = true
  showSecurityDialog.value = false
}

const openPhoneDialog = () => {
  phoneForm.phone = profileForm.phone || ''
  phoneForm.code = ''
  showPhoneDialog.value = true
  showSecurityDialog.value = false
}

const sendEmailCode = async () => {
  if (!emailForm.email) {
    ElMessage.warning('请输入邮箱地址')
    return
  }
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(emailForm.email)) {
    ElMessage.warning('请输入有效的邮箱地址')
    return
  }
  try {
    await sendVerifyCode({ type: 'email', value: emailForm.email })
    ElMessage.success('验证码已发送')
    emailCountdown.value = 60
    const timer = setInterval(() => {
      emailCountdown.value--
      if (emailCountdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (e) {
    console.error(e)
    ElMessage.error('验证码发送失败')
  }
}

const sendPhoneCode = async () => {
  if (!phoneForm.phone) {
    ElMessage.warning('请输入手机号')
    return
  }
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(phoneForm.phone)) {
    ElMessage.warning('请输入有效的手机号')
    return
  }
  try {
    await sendVerifyCode({ type: 'sms', value: phoneForm.phone })
    ElMessage.success('验证码已发送')
    phoneCountdown.value = 60
    const timer = setInterval(() => {
      phoneCountdown.value--
      if (phoneCountdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (e) {
    console.error(e)
    ElMessage.error('验证码发送失败')
  }
}

const handleChangeEmail = async () => {
  if (!emailFormRef.value) return

  await emailFormRef.value.validate(async (valid) => {
    if (valid) {
      if (!emailForm.code) {
        ElMessage.warning('请输入验证码')
        return
      }
      try {
        await updateUserInfo({
          email: emailForm.email,
          verifyCode: emailForm.code,
          verifyType: 'email'
        })
        ElMessage.success('邮箱更新成功')
        profileForm.email = emailForm.email
        userStore.setUserInfo({ ...userStore.userInfo, email: emailForm.email })
        showEmailDialog.value = false
      } catch (e) {
        console.error(e)
        ElMessage.error('邮箱更新失败，验证码错误或已过期')
      }
    }
  })
}

const handleChangePhone = async () => {
  if (!phoneFormRef.value) return

  await phoneFormRef.value.validate(async (valid) => {
    if (valid) {
      if (!phoneForm.code) {
        ElMessage.warning('请输入验证码')
        return
      }
      try {
        await updateUserInfo({
          phone: phoneForm.phone,
          verifyCode: phoneForm.code,
          verifyType: 'sms'
        })
        ElMessage.success('手机号更新成功')
        profileForm.phone = phoneForm.phone
        userStore.setUserInfo({ ...userStore.userInfo, phone: phoneForm.phone })
        showPhoneDialog.value = false
      } catch (e) {
        console.error(e)
        ElMessage.error('手机号更新失败，验证码错误或已过期')
      }
    }
  })
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return

  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await changePassword({
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        ElMessage.success('密码修改成功，请重新登录')
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
        showPasswordDialog.value = false
        userStore.logout()
        setTimeout(() => {
          window.location.href = '/login'
        }, 1000)
      } catch (e) {
        console.error(e)
      }
    }
  })
}

const handleLogout = () => {
  userStore.logout()
  window.location.href = '/'
}
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: var(--color-bg-primary);
}

.header {
  position: fixed;
  top: 16px;
  left: 24px;
  right: 24px;
  z-index: 1000;
  border-radius: var(--radius-xl);
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 8px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 0 16px;
}

.logo-text {
  font-size: 26px;
  font-weight: 800;
  letter-spacing: -1px;
  color: var(--color-text-primary);
}

.logo-subtitle {
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 2px;
  text-transform: uppercase;
  color: var(--color-text-tertiary);
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.back-btn:hover {
  color: var(--color-text-primary);
  border-color: var(--border-hover);
  background: var(--color-bg-glass);
}

.main {
  padding-top: 120px;
  padding-bottom: 60px;
}

.profile-layout {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.profile-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28px 32px;
  border-radius: var(--radius-xl);
}

.user-section {
  display: flex;
  align-items: center;
  gap: 24px;
}

.avatar-wrapper {
  position: relative;
  cursor: pointer;
}

.avatar-large {
  width: 88px;
  height: 88px;
  border-radius: 50%;
  background: var(--color-bg-glass);
  border: 3px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  transition: all var(--transition-base);
}

.avatar-large:hover {
  border-color: var(--color-text-primary);
}

.avatar-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-large .avatar-placeholder {
  font-size: 32px;
  font-weight: 700;
  color: var(--color-text-secondary);
}

.avatar-edit-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.avatar-edit-overlay .el-icon {
  font-size: 24px;
  color: #fff;
}

.avatar-wrapper:hover .avatar-edit-overlay {
  opacity: 1;
}

.user-details {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.username {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.user-username {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0;
}

.user-badges {
  display: flex;
  gap: 10px;
  margin-top: 4px;
}

.badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  font-size: 12px;
  border-radius: var(--radius-sm);
}

.badge .el-icon {
  font-size: 12px;
}

.badge-vip {
  color: #f5a623;
  background: rgba(245, 166, 35, 0.12);
  border: 1px solid rgba(245, 166, 35, 0.3);
}

.badge-bound {
  color: var(--color-text-secondary);
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
}

.user-stats-section {
  display: flex;
  align-items: center;
  gap: 0;
}

.stat-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 12px 32px;
  cursor: pointer;
  transition: transform var(--transition-fast);
}

.stat-block:hover {
  transform: translateY(-2px);
}

.stat-num {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1;
}

.stat-lbl {
  font-size: 13px;
  color: var(--color-text-tertiary);
  white-space: nowrap;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background: var(--color-border);
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 20px;
}

.left-column,
.right-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.glass-card {
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  padding: 24px;
  transition: all var(--transition-base);
}

.glass-card:hover {
  box-shadow: var(--shadow-glass);
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.card-tit {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.card-more {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--color-text-tertiary);
  cursor: pointer;
  transition: color var(--transition-fast);
}

.card-more:hover {
  color: var(--color-text-primary);
}

.order-icons-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.order-icon-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 20px 12px;
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-base);
}

.order-icon-item:hover {
  border-color: var(--color-text-primary);
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.order-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-glass);
  border-radius: var(--radius-md);
}

.order-icon .el-icon {
  font-size: 24px;
}

.icon-wallet .el-icon { color: #4a90d9; }
.icon-box .el-icon { color: #f5a623; }
.icon-van .el-icon { color: #7ed321; }
.icon-refund .el-icon { color: #e74c3c; }

.order-lbl {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-base);
}

.action-item:hover {
  border-color: var(--color-text-primary);
  transform: translateX(4px);
}

.action-ico {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-glass);
  border-radius: var(--radius-md);
}

.action-ico .el-icon {
  font-size: 18px;
  color: var(--color-text-secondary);
}

.action-item:hover .action-ico .el-icon {
  color: var(--color-text-primary);
}

.action-lbl {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.settings-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.setting-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: var(--color-bg-primary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-base);
}

.setting-row:hover {
  border-color: var(--color-text-primary);
  transform: translateX(4px);
}

.setting-row-danger:hover {
  border-color: #e74c3c;
}

.setting-l {
  display: flex;
  align-items: center;
  gap: 14px;
}

.setting-ico {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-glass);
  border-radius: var(--radius-md);
}

.setting-ico .el-icon {
  font-size: 18px;
  color: var(--color-text-secondary);
}

.setting-row-danger .setting-ico .el-icon {
  color: #e74c3c;
}

.setting-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.setting-tit {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.setting-tit-danger {
  color: #e74c3c;
}

.setting-sub {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.setting-arrow {
  font-size: 16px;
  color: var(--color-text-tertiary);
  transition: transform var(--transition-fast);
}

.setting-row:hover .setting-arrow {
  transform: translateX(4px);
}

.btn {
  padding: 10px 20px;
  font-size: 14px;
  font-weight: 600;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
  outline: none;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.btn-primary:hover {
  background: var(--color-accent-hover);
  transform: translateY(-2px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.btn-outline {
  background: transparent;
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
}

.btn-outline:hover {
  border-color: var(--color-text-primary);
  color: var(--color-text-primary);
}

.btn-sm {
  padding: 8px 16px;
  font-size: 12px;
}

.edit-profile-dialog :deep(.el-dialog__header) {
  background: var(--color-text-primary);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.edit-profile-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.edit-profile-dialog :deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

.avatar-upload-section {
  display: flex;
  justify-content: center;
  margin-bottom: 24px;
}

.avatar-preview-large {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: var(--color-bg-glass);
  border: 3px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
  position: relative;
}

.avatar-preview-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-preview-large .avatar-placeholder {
  font-size: 36px;
  font-weight: 700;
  color: var(--color-text-secondary);
}

.avatar-preview-large .avatar-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
  border-radius: 50%;
  color: #fff;
  font-size: 12px;
}

.avatar-preview-large .avatar-overlay .el-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.avatar-preview-large:hover .avatar-overlay {
  opacity: 1;
}

.gender-group {
  display: flex;
  gap: 20px;
}

.security-dialog :deep(.el-dialog__header) {
  background: var(--color-text-primary);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.security-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.security-dialog-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.security-dialog-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: var(--color-bg-glass);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.security-dialog-item:hover {
  background: var(--color-bg-primary);
  border-color: var(--color-text-primary);
  transform: translateX(4px);
}

.security-dialog-icon {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-primary);
  border-radius: var(--radius-md);
  flex-shrink: 0;
}

.security-dialog-icon .el-icon {
  font-size: 20px;
  color: var(--color-text-secondary);
}

.security-dialog-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.security-dialog-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.security-dialog-desc {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.security-dialog-action {
  font-size: 13px;
  color: var(--color-accent);
  font-weight: 500;
}

.password-dialog :deep(.el-dialog__header) {
  background: var(--color-text-primary);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.password-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.password-dialog :deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

.dialog-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.code-input-wrapper {
  display: flex;
  gap: 10px;
}

.code-input-wrapper :deep(.el-input) {
  flex: 1;
}

.email-dialog :deep(.el-dialog__header),
.phone-dialog :deep(.el-dialog__header) {
  background: var(--color-text-primary);
  color: #fff;
  padding: 20px 24px;
  margin: 0;
}

.email-dialog :deep(.el-dialog__body),
.phone-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.email-dialog :deep(.el-dialog__footer),
.phone-dialog :deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

@media (max-width: 1100px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .right-column {
    order: -1;
  }
}

@media (max-width: 768px) {
  .header {
    left: 12px;
    right: 12px;
  }

  .profile-header {
    flex-direction: column;
    gap: 24px;
    padding: 24px 20px;
    text-align: center;
  }

  .user-section {
    flex-direction: column;
    gap: 16px;
  }

  .user-badges {
    justify-content: center;
    flex-wrap: wrap;
  }

  .user-stats-section {
    width: 100%;
    justify-content: center;
  }

  .stat-block {
    padding: 12px 20px;
  }

  .order-icons-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .actions-grid {
    grid-template-columns: 1fr;
  }

  .glass-card {
    padding: 20px;
  }
}

@media (max-width: 480px) {
  .header-content {
    height: 56px;
  }

  .logo-subtitle {
    display: none;
  }

  .main {
    padding-top: 100px;
  }

  .stat-num {
    font-size: 24px;
  }

  .stat-lbl {
    font-size: 12px;
  }

  .avatar-large {
    width: 72px;
    height: 72px;
  }

  .username {
    font-size: 20px;
  }
}
</style>
