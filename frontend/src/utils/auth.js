import { ElMessageBox } from 'element-plus'
import router from '@/router'

// 静默请求的URL模式 - 这些请求失败时不弹登录提示
const silentPatterns = [
  '/cart',
  '/messages/unread-count'
]

let loginDialogVisible = false

// 检查是否需要静默处理
export const isSilentRequest = (url) => {
  if (!url) return false
  return silentPatterns.some(pattern => url.includes(pattern))
}

// 检查登录状态，未登录则弹提示框
export const checkLoginAndPrompt = async () => {
  const token = localStorage.getItem('token')
  if (token) return true

  if (loginDialogVisible) return false

  loginDialogVisible = true
  try {
    const currentPath = window.location.hash.replace('#', '')
    await ElMessageBox.confirm('您需要登录才能继续操作', '登录提示', {
      confirmButtonText: '去登录',
      cancelButtonText: '返回首页',
      type: 'warning'
    })
    loginDialogVisible = false
    router.push({ path: '/login', query: { redirect: currentPath } })
    return false
  } catch {
    loginDialogVisible = false
    return false
  }
}

// 重置登录弹窗状态（用于登录成功后）
export const resetLoginDialogState = () => {
  loginDialogVisible = false
}