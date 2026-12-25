<template>
  <div class="cart-page">
    <div class="bg-decor">
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
    </div>

    <header class="header glass">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-text">DTM</span>
          <span class="logo-subtitle">Designer Toy Mall</span>
        </div>
        <button class="back-btn" @click="handleGoBack">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </button>
      </div>
    </header>

    <main class="main">
      <div class="container">
        <div class="page-header glass-card">
          <div class="page-title-group">
            <div class="title-icon">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="title-text">
              <h1 class="page-title">购物车</h1>
              <span class="cart-count" v-if="cartList.length > 0">共 {{ cartList.length }} 件商品</span>
            </div>
          </div>
          <div class="header-actions">
            <button v-if="cartList.length > 0" class="btn btn-manage" @click="toggleManageMode">
              {{ isManageMode ? '完成' : '管理' }}
            </button>
          </div>
        </div>

        <div class="cart-container" v-loading="loading">
          <div v-if="cartList.length === 0" class="empty-cart glass-card">
            <div class="empty-illustration">
              <svg viewBox="0 0 120 120" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="60" cy="60" r="50" stroke="currentColor" stroke-width="1.5" opacity="0.2"/>
                <path d="M40 45h40l-5 40H45l-5-40z" stroke="currentColor" stroke-width="1.5" fill="none" opacity="0.3"/>
                <circle cx="50" cy="90" r="5" fill="currentColor" opacity="0.25"/>
                <circle cx="70" cy="90" r="5" fill="currentColor" opacity="0.25"/>
                <path d="M50 55h20" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" opacity="0.25"/>
              </svg>
            </div>
            <h3 class="empty-title">购物车是空的</h3>
            <p class="empty-desc">快去挑选心仪的潮玩吧</p>
            <button class="btn btn-primary" @click="$router.push('/products')">
              <el-icon><ShoppingBag /></el-icon>
              去购物
            </button>
          </div>

          <template v-else>
            <div class="cart-items">
              <div
                v-for="(item, index) in cartList"
                :key="item.id"
                class="cart-item glass-card"
                :class="{ 'selected': item.checked, 'out-of-stock': item.product.stock === 0 }"
                :style="{ animationDelay: (index * 0.06) + 's' }"
              >
                <div class="item-select">
                  <el-checkbox v-model="item.checked" @change="handleUpdateChecked(item)" :disabled="item.product.stock === 0" />
                </div>

                <div class="item-image" @click="goToDetail(item.productId)">
                  <ProductImage :src="item.product.mainImage || item.product.image" :alt="item.product.name" />
                  <div v-if="item.product.stock === 0" class="stock-overlay">
                    <span>已售罄</span>
                  </div>
                  <div v-else-if="item.product.stock < 10" class="stock-badge">
                    仅剩 {{ item.product.stock }}
                  </div>
                </div>

                <div class="item-content">
                  <div class="item-brand" v-if="item.product.brand">{{ item.product.brand }}</div>
                  <h3 class="item-name" @click="goToDetail(item.productId)">{{ item.product.name }}</h3>
                  <div class="item-price-info">
                    <span class="current-price">&yen;{{ item.product.price }}</span>
                    <span v-if="item.product.originalPrice && item.product.originalPrice > item.product.price" class="original-price">
                      &yen;{{ item.product.originalPrice }}
                    </span>
                  </div>
                </div>

                <div class="item-quantity">
                  <div class="quantity-selector" :class="{ disabled: item.product.stock === 0 }">
                    <button class="qty-btn" @click="decreaseQuantity(item)" :disabled="item.quantity <= 1 || item.product.stock === 0">-</button>
                    <span class="qty-value">{{ item.quantity }}</span>
                    <button class="qty-btn" @click="increaseQuantity(item)" :disabled="item.quantity >= item.product.stock">+</button>
                  </div>
                </div>

                <div class="item-subtotal">
                  <span class="subtotal-label">小计</span>
                  <span class="subtotal-price" :class="{ disabled: item.product.stock === 0 }">
                    &yen;{{ (item.product.price * item.quantity).toFixed(2) }}
                  </span>
                </div>

                <button class="delete-btn" @click="handleDelete(item.productId)" title="删除">
                  <el-icon><Delete /></el-icon>
                </button>
              </div>
            </div>
          </template>
        </div>
      </div>

      <div class="cart-footer glass" v-if="cartList.length > 0">
        <div class="footer-inner">
          <div class="footer-left">
            <el-checkbox v-model="selectAll" @change="handleSelectAll" size="large">
              全选
            </el-checkbox>
            <span class="selected-info" v-if="!isManageMode && selectedCount > 0">
              已选 <strong>{{ selectedCount }}</strong> 件
            </span>
          </div>

          <div class="footer-right" v-if="!isManageMode">
            <div class="total-info">
              <span class="total-label">合计</span>
              <span class="total-price">&yen;{{ totalPrice.toFixed(2) }}</span>
            </div>
            <button class="btn btn-primary checkout-btn" @click="handleCheckout" :disabled="selectedCount === 0">
              去结算
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>

          <div class="footer-right manage-mode" v-else>
            <button class="btn btn-secondary" @click="handleBatchMoveToFavorite" :disabled="selectedCount === 0">
              <el-icon><Star /></el-icon>
              移入收藏
            </button>
            <button class="btn btn-danger" @click="handleBatchDelete" :disabled="selectedCount === 0">
              <el-icon><Delete /></el-icon>
              删除
            </button>
          </div>
        </div>
      </div>
    </main>

    <el-dialog
      v-model="showFavoriteDialog"
      width="420px"
      :show-close="false"
      class="favorite-dialog"
    >
      <div class="favorite-dialog-content">
        <div class="favorite-dialog-icon">
          <el-icon><Star /></el-icon>
        </div>
        <h3 class="favorite-dialog-title">移入收藏</h3>
        <p class="favorite-dialog-desc">确定要将选中的 {{ selectedCount }} 件商品移入收藏吗？</p>
        <div class="favorite-dialog-actions">
          <button class="btn btn-primary" @click="confirmMoveToFavorite">确定</button>
          <button class="btn btn-secondary" @click="showFavoriteDialog = false">取消</button>
        </div>
      </div>
    </el-dialog>

    <!-- Custom Confirm Dialog -->
    <el-dialog
      v-model="confirmDialogVisible"
      width="400px"
      :show-close="false"
      class="confirm-dialog"
    >
      <div class="confirm-dialog-content">
        <div class="confirm-dialog-icon">
          <el-icon><Warning /></el-icon>
        </div>
        <h3 class="confirm-dialog-title">{{ confirmDialogTitle }}</h3>
        <p class="confirm-dialog-desc">{{ confirmDialogMessage }}</p>
        <div class="confirm-dialog-actions">
          <button class="btn btn-secondary" @click="handleConfirmCancel">取消</button>
          <button class="btn btn-primary" @click="handleConfirmOk">确定</button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, ArrowRight, ShoppingCart, Delete, ShoppingBag, Star, Warning } from '@element-plus/icons-vue'
import { getCartList, updateQuantity, deleteCartItem, updateChecked, clearCart, batchDeleteCartItems } from '@/api/cart'
import { batchAddToFavorite } from '@/api/favorite'
import ProductImage from '@/components/ProductImage.vue'

const router = useRouter()

const handleGoBack = () => {
  router.push('/')
}

const cartList = ref([])
const loading = ref(false)
const selectAll = ref(false)
const isManageMode = ref(false)
const showFavoriteDialog = ref(false)
const confirmDialogVisible = ref(false)
const confirmDialogTitle = ref('')
const confirmDialogMessage = ref('')
let confirmCallback = null

onMounted(async () => {
  await loadCartList()
})

const loadCartList = async () => {
  loading.value = true
  try {
    const res = await getCartList()
    cartList.value = res.data
    updateSelectAllState()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const selectedCount = computed(() => {
  return cartList.value.filter(item => item.checked && item.product.stock > 0).length
})

const totalPrice = computed(() => {
  return cartList.value
    .filter(item => item.checked && item.product.stock > 0)
    .reduce((sum, item) => sum + item.product.price * item.quantity, 0)
})

const updateSelectAllState = () => {
  const validItems = cartList.value.filter(item => item.product.stock > 0)
  selectAll.value = validItems.length > 0 && validItems.every(item => item.checked)
}

const handleSelectAll = (val) => {
  cartList.value.forEach(item => {
    if (item.product.stock > 0) {
      item.checked = val
      handleUpdateChecked(item)
    }
  })
}

const handleUpdateChecked = async (item) => {
  try {
    await updateChecked({ productId: item.productId, checked: item.checked })
    updateSelectAllState()
  } catch (e) {
    console.error(e)
  }
}

const decreaseQuantity = async (item) => {
  if (item.quantity > 1 && item.product.stock > 0) {
    item.quantity--
    await handleUpdateQuantity(item)
  }
}

const increaseQuantity = async (item) => {
  if (item.quantity < item.product.stock && item.product.stock > 0) {
    item.quantity++
    await handleUpdateQuantity(item)
  }
}

const handleUpdateQuantity = async (item) => {
  try {
    await updateQuantity({ productId: item.productId, quantity: item.quantity })
  } catch (e) {
    console.error(e)
  }
}

const handleDelete = async (productId) => {
  confirmDialogTitle.value = '删除商品'
  confirmDialogMessage.value = '确定要删除该商品吗？'
  confirmCallback = async () => {
    await deleteCartItem(productId)
    ElMessage.success('删除成功')
    await loadCartList()
  }
  confirmDialogVisible.value = true
}

const handleConfirmOk = async () => {
  if (confirmCallback) {
    try {
      await confirmCallback()
    } catch (e) {
      console.error(e)
    }
  }
  confirmDialogVisible.value = false
  confirmCallback = null
}

const handleConfirmCancel = () => {
  confirmDialogVisible.value = false
  confirmCallback = null
}

const goToDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const handleCheckout = () => {
  if (selectedCount.value === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }
  router.push('/order')
}

const toggleManageMode = () => {
  isManageMode.value = !isManageMode.value
}

const handleBatchMoveToFavorite = async () => {
  const selectedItems = cartList.value.filter(item => item.checked && item.product.stock > 0)
  if (selectedItems.length === 0) {
    ElMessage.warning('请选择要移入收藏的商品')
    return
  }
  showFavoriteDialog.value = true
}

const confirmMoveToFavorite = async () => {
  try {
    const selectedItems = cartList.value.filter(item => item.checked && item.product.stock > 0)
    const productIds = selectedItems.map(item => item.productId)
    await batchAddToFavorite(productIds)
    await batchDeleteCartItems(productIds)
    ElMessage.success('已成功移入收藏')
    showFavoriteDialog.value = false
    isManageMode.value = false
    await loadCartList()
  } catch (e) {
    console.error(e)
    ElMessage.error('移入收藏失败')
  }
}

const handleBatchDelete = async () => {
  const selectedItems = cartList.value.filter(item => item.checked)
  if (selectedItems.length === 0) {
    ElMessage.warning('请选择要删除的商品')
    return
  }
  confirmDialogTitle.value = '删除商品'
  confirmDialogMessage.value = `确定要删除选中的 ${selectedItems.length} 件商品吗？`
  confirmCallback = async () => {
    const productIds = selectedItems.map(item => item.productId)
    await batchDeleteCartItems(productIds)
    ElMessage.success('删除成功')
    isManageMode.value = false
    await loadCartList()
  }
  confirmDialogVisible.value = true
}
</script>

<style scoped>
.cart-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f0f2f5 0%, #e8ecf1 30%, #f5f3f0 60%, #eef1f5 100%);
  position: relative;
  overflow: hidden;
}

.bg-decor {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

.bg-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(180, 200, 220, 0.4), transparent);
  top: -100px;
  right: -100px;
  animation: orbFloat1 20s ease-in-out infinite;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(200, 180, 200, 0.35), transparent);
  bottom: -50px;
  left: -80px;
  animation: orbFloat2 25s ease-in-out infinite;
}

.orb-3 {
  width: 250px;
  height: 250px;
  background: radial-gradient(circle, rgba(180, 190, 210, 0.3), transparent);
  top: 50%;
  left: 60%;
  animation: orbFloat3 22s ease-in-out infinite;
}

@keyframes orbFloat1 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(-30px, 40px) scale(1.1); }
  66% { transform: translate(20px, -20px) scale(0.9); }
}

@keyframes orbFloat2 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(40px, -30px) scale(1.15); }
}

@keyframes orbFloat3 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(-20px, -40px) scale(1.05); }
  75% { transform: translate(30px, 20px) scale(0.95); }
}

.header {
  position: fixed;
  top: 16px;
  left: 24px;
  right: 24px;
  z-index: 1000;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(24px) saturate(160%);
  -webkit-backdrop-filter: blur(24px) saturate(160%);
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow:
    0 4px 24px rgba(0, 0, 0, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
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
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 12px;
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.back-btn:hover {
  color: var(--color-text-primary);
  background: rgba(255, 255, 255, 0.7);
  border-color: rgba(0, 0, 0, 0.12);
  transform: translateX(-2px);
}

.main {
  position: relative;
  z-index: 1;
  padding-top: 120px;
  padding-bottom: 120px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 28px;
  padding: 20px 28px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(20px) saturate(160%);
  -webkit-backdrop-filter: blur(20px) saturate(160%);
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow:
    0 4px 20px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.7);
  animation: slideDownIn 0.4s cubic-bezier(0.22, 0.61, 0.36, 1);
}

@keyframes slideDownIn {
  from {
    opacity: 0;
    transform: translateY(-12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-title-group {
  display: flex;
  align-items: center;
  gap: 16px;
}

.title-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.04);
  border-radius: 14px;
}

.title-icon .el-icon {
  font-size: 26px;
  color: var(--color-text-secondary);
}

.title-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  line-height: 1.2;
}

.cart-count {
  font-size: 13px;
  color: var(--color-text-tertiary);
  font-weight: 500;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.empty-cart {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 40px;
  text-align: center;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(24px) saturate(160%);
  -webkit-backdrop-filter: blur(24px) saturate(160%);
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.7);
}

.empty-illustration {
  width: 120px;
  height: 120px;
  margin-bottom: 28px;
  color: var(--color-text-tertiary);
  opacity: 0.6;
}

.empty-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.empty-desc {
  font-size: 15px;
  color: var(--color-text-tertiary);
  margin: 0 0 36px 0;
}

.cart-items {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-bottom: 24px;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 18px 22px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.68);
  backdrop-filter: blur(20px) saturate(160%);
  -webkit-backdrop-filter: blur(20px) saturate(160%);
  border: 1.5px solid rgba(255, 255, 255, 0.55);
  box-shadow:
    0 2px 12px rgba(0, 0, 0, 0.03),
    inset 0 1px 0 rgba(255, 255, 255, 0.7);
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  animation: itemFadeIn 0.4s cubic-bezier(0.22, 0.61, 0.36, 1) both;
  position: relative;
}

@keyframes itemFadeIn {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.cart-item:hover {
  background: rgba(255, 255, 255, 0.82);
  border-color: rgba(255, 255, 255, 0.7);
  box-shadow:
    0 8px 28px rgba(0, 0, 0, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
}

.cart-item.selected {
  background: rgba(255, 255, 255, 0.8);
  border-color: rgba(0, 0, 0, 0.12);
  box-shadow:
    0 4px 20px rgba(0, 0, 0, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.cart-item.out-of-stock {
  opacity: 0.55;
}

.item-select {
  flex-shrink: 0;
}

.item-image {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 14px;
  overflow: hidden;
  cursor: pointer;
  flex-shrink: 0;
  background: rgba(0, 0, 0, 0.03);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: transform 0.2s ease;
}

.item-image:hover {
  transform: scale(1.04);
}

.stock-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.55);
  backdrop-filter: blur(2px);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 1px;
}

.stock-badge {
  position: absolute;
  bottom: 6px;
  left: 6px;
  padding: 3px 10px;
  background: rgba(255, 107, 53, 0.92);
  backdrop-filter: blur(4px);
  color: white;
  font-size: 11px;
  font-weight: 600;
  border-radius: 8px;
}

.item-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.item-brand {
  font-size: 11px;
  color: var(--color-text-tertiary);
  text-transform: uppercase;
  letter-spacing: 1px;
  font-weight: 500;
}

.item-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
  cursor: pointer;
  transition: color 0.2s ease;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
}

.item-name:hover {
  opacity: 0.7;
}

.item-price-info {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.current-price {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.original-price {
  font-size: 12px;
  color: var(--color-text-tertiary);
  text-decoration: line-through;
}

.item-quantity {
  flex-shrink: 0;
}

.quantity-selector {
  display: flex;
  align-items: center;
  gap: 0;
  border: 1px solid rgba(0, 0, 0, 0.08);
  border-radius: 12px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.quantity-selector.disabled {
  opacity: 0.5;
  pointer-events: none;
}

.qty-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  color: var(--color-text-secondary);
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s ease;
}

.qty-btn:hover:not(:disabled) {
  background: rgba(0, 0, 0, 0.04);
  color: var(--color-text-primary);
}

.qty-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.qty-value {
  width: 44px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 15px;
  font-weight: 700;
  color: var(--color-text-primary);
  border-left: 1px solid rgba(0, 0, 0, 0.06);
  border-right: 1px solid rgba(0, 0, 0, 0.06);
  user-select: none;
}

.item-subtotal {
  text-align: right;
  flex-shrink: 0;
  min-width: 100px;
}

.subtotal-label {
  display: block;
  font-size: 11px;
  color: var(--color-text-tertiary);
  margin-bottom: 4px;
  font-weight: 500;
}

.subtotal-price {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.subtotal-price.disabled {
  color: var(--color-text-tertiary);
  text-decoration: line-through;
}

.delete-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 10px;
  color: var(--color-text-tertiary);
  cursor: pointer;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.delete-btn:hover {
  color: #e5484d;
  border-color: rgba(229, 72, 77, 0.3);
  background: rgba(229, 72, 77, 0.06);
}

.cart-footer {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: calc(100% - 48px);
  max-width: 1200px;
  z-index: 100;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(28px) saturate(180%);
  -webkit-backdrop-filter: blur(28px) saturate(180%);
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 20px;
  box-shadow:
    0 8px 40px rgba(0, 0, 0, 0.08),
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  animation: footerSlideUp 0.4s cubic-bezier(0.22, 0.61, 0.36, 1);
}

@keyframes footerSlideUp {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

.footer-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.selected-info {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.selected-info strong {
  font-weight: 700;
  color: var(--color-text-primary);
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 28px;
}

.total-info {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

.total-label {
  font-size: 15px;
  font-weight: 500;
  color: var(--color-text-secondary);
}

.total-price {
  font-size: 28px;
  font-weight: 800;
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
}

.checkout-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 40px;
  font-size: 16px;
  font-weight: 700;
  border-radius: 14px;
  background: #1a1a1a;
  color: white;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
}

.checkout-btn:hover:not(:disabled) {
  background: #333;
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.15);
  transform: translateY(-1px);
}

.checkout-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.footer-right.manage-mode {
  gap: 12px;
}

/* Buttons */
.btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px 20px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  border: none;
  outline: none;
}

.btn-primary {
  background: #1a1a1a;
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: #333;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(0, 0, 0, 0.08);
  color: var(--color-text-secondary);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.btn-secondary:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.7);
  border-color: rgba(0, 0, 0, 0.12);
  color: var(--color-text-primary);
}

.btn-secondary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-danger {
  background: transparent;
  border: 1px solid rgba(229, 72, 77, 0.3);
  color: #e5484d;
}

.btn-danger:hover:not(:disabled) {
  background: rgba(229, 72, 77, 0.06);
  border-color: #e5484d;
}

.btn-danger:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-manage {
  padding: 10px 18px;
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid rgba(0, 0, 0, 0.08);
  color: var(--color-text-secondary);
  font-size: 13px;
  font-weight: 600;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.btn-manage:hover {
  background: rgba(255, 255, 255, 0.7);
  border-color: rgba(0, 0, 0, 0.12);
  color: var(--color-text-primary);
}

/* Favorite Dialog */
.favorite-dialog-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  text-align: center;
}

.favorite-dialog-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(245, 158, 11, 0.08);
  border-radius: 50%;
  margin-bottom: 20px;
}

.favorite-dialog-icon .el-icon {
  font-size: 32px;
  color: #f59e0b;
}

.favorite-dialog-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.favorite-dialog-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0 0 28px 0;
}

.favorite-dialog-actions {
  display: flex;
  gap: 12px;
  width: 100%;
}

.favorite-dialog-actions .btn {
  flex: 1;
  padding: 12px 24px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

@media (max-width: 992px) {
  .header {
    left: 16px;
    right: 16px;
  }

  .cart-footer {
    left: 16px;
    right: 16px;
    transform: none;
    width: auto;
    max-width: none;
  }

  .cart-item {
    flex-wrap: wrap;
    gap: 16px;
  }

  .item-content {
    flex: 1;
    min-width: calc(100% - 160px);
  }

  .item-subtotal {
    margin-left: auto;
  }
}

@media (max-width: 576px) {
  .header {
    left: 12px;
    right: 12px;
  }

  .header-content {
    height: 56px;
  }

  .logo-subtitle {
    display: none;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
    padding: 16px 20px;
  }

  .page-title {
    font-size: 20px;
  }

  .title-icon {
    width: 40px;
    height: 40px;
  }

  .title-icon .el-icon {
    font-size: 22px;
  }

  .cart-footer {
    bottom: 12px;
    left: 12px;
    right: 12px;
    width: auto;
    border-radius: 16px;
  }

  .footer-inner {
    flex-direction: column;
    gap: 14px;
    padding: 14px 18px;
  }

  .footer-left,
  .footer-right {
    width: 100%;
    justify-content: space-between;
  }

  .checkout-btn {
    width: 100%;
    justify-content: center;
  }

  .item-image {
    width: 80px;
    height: 80px;
    border-radius: 10px;
  }

  .item-content {
    min-width: calc(100% - 120px);
  }

  .item-quantity,
  .item-subtotal {
    min-width: auto;
  }

  .delete-btn {
    display: none;
  }

  .cart-item {
    padding: 14px 16px;
    border-radius: 14px;
    gap: 12px;
  }

  .total-price {
    font-size: 22px;
  }
}
</style>

<style>
/* Confirm Dialog Styles - 放在非 scoped 的 style 标签中，因为 el-dialog 挂载在 body 上 */
.confirm-dialog .el-dialog {
  border-radius: var(--radius-xl);
}

.confirm-dialog-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  text-align: center;
}

.confirm-dialog-icon {
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-glass);
  border-radius: 50%;
  margin-bottom: 20px;
}

.confirm-dialog-icon .el-icon {
  font-size: 32px;
  color: var(--color-text-secondary);
}

.confirm-dialog-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.confirm-dialog-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0 0 28px 0;
}

.confirm-dialog-actions {
  display: flex;
  gap: 12px;
  width: 100%;
}

.confirm-dialog-actions .btn {
  flex: 1;
  padding: 12px 24px;
  font-size: 14px;
  font-weight: 600;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
  outline: none;
}

.confirm-dialog-actions .btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.confirm-dialog-actions .btn-primary:hover {
  background: #475569;
}

.confirm-dialog-actions .btn-secondary {
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
}

.confirm-dialog-actions .btn-secondary:hover {
  background: rgba(255, 255, 255, 0.7);
  border-color: var(--color-border-hover);
  color: var(--color-text-primary);
}
</style>