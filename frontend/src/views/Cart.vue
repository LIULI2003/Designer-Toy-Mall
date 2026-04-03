<template>
  <div class="cart-page">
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
      <div class="container main-content">
        <div class="page-header">
          <h1 class="page-title">
            <el-icon><ShoppingCart /></el-icon>
            购物车
          </h1>
          <div class="header-actions">
            <span class="cart-count" v-if="cartList.length > 0">共 {{ cartList.length }} 件商品</span>
            <button v-if="cartList.length > 0" class="btn btn-manage" @click="toggleManageMode">
              {{ isManageMode ? '完成' : '管理' }}
            </button>
          </div>
        </div>

        <div class="cart-container" v-loading="loading">
          <div v-if="cartList.length === 0" class="empty-cart glass-card">
            <div class="empty-illustration">
              <svg viewBox="0 0 120 120" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="60" cy="60" r="50" fill="var(--color-bg-glass)" stroke="var(--color-border)" stroke-width="2"/>
                <path d="M40 45h40l-5 40H45l-5-40z" stroke="var(--color-border)" stroke-width="2" fill="var(--color-bg-tertiary)"/>
                <circle cx="50" cy="90" r="5" fill="var(--color-border)"/>
                <circle cx="70" cy="90" r="5" fill="var(--color-border)"/>
                <path d="M50 55h20" stroke="var(--color-border)" stroke-width="2" stroke-linecap="round"/>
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
                v-for="item in cartList"
                :key="item.id"
                class="cart-item glass-card"
                :class="{ 'selected': item.checked, 'out-of-stock': item.product.stock === 0 }"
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
                    <span class="current-price">¥{{ item.product.price }}</span>
                    <span v-if="item.product.originalPrice && item.product.originalPrice > item.product.price" class="original-price">
                      ¥{{ item.product.originalPrice }}
                    </span>
                  </div>
                </div>

                <div class="item-quantity">
                  <div class="quantity-selector" :class="{ disabled: item.product.stock === 0 }">
                    <button class="qty-btn" @click="decreaseQuantity(item)" :disabled="item.quantity <= 1 || item.product.stock === 0">-</button>
                    <input v-model="item.quantity" type="number" :min="1" :max="item.product.stock" readonly />
                    <button class="qty-btn" @click="increaseQuantity(item)" :disabled="item.quantity >= item.product.stock">+</button>
                  </div>
                </div>

                <div class="item-subtotal">
                  <span class="subtotal-label">小计</span>
                  <span class="subtotal-price" :class="{ disabled: item.product.stock === 0 }">
                    ¥{{ (item.product.price * item.quantity).toFixed(2) }}
                  </span>
                </div>

                <button class="delete-btn" @click="handleDelete(item.id)" title="删除">
                  <el-icon><Delete /></el-icon>
                </button>
              </div>
            </div>

            <div class="cart-footer glass">
              <div class="footer-left">
                <el-checkbox v-model="selectAll" @change="handleSelectAll">
                  全选
                </el-checkbox>
                <span class="selected-info" v-if="!isManageMode && selectedCount > 0">
                  已选 {{ selectedCount }} 件商品
                </span>
              </div>

              <div class="footer-right" v-if="!isManageMode">
                <div class="total-info">
                  <span class="total-label">合计：</span>
                  <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
                </div>
                <button class="btn btn-primary checkout-btn" @click="handleCheckout" :disabled="selectedCount === 0">
                  去结算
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
          </template>
        </div>
      </div>

      <!-- 收藏确认弹窗 -->
      <el-dialog
        v-model="showFavoriteDialog"
        width="400px"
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
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ShoppingCart, Delete, ShoppingBag, Star } from '@element-plus/icons-vue'
import { getCartList, updateQuantity, deleteCartItem, updateChecked, clearCart, batchDeleteCartItems } from '@/api/cart'
import { batchAddToFavorite } from '@/api/favorite'
import ProductImage from '@/components/ProductImage.vue'

const router = useRouter()

const goBack = () => {
  if (window.history.length > 1) {
    router.go(-1)
  } else {
    router.push('/')
  }
}

const handleGoBack = () => {
  goBack()
}

const cartList = ref([])
const loading = ref(false)
const selectAll = ref(false)
const isManageMode = ref(false)
const showFavoriteDialog = ref(false)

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
    await updateQuantity({ cartId: item.id, quantity: item.quantity })
  } catch (e) {
    console.error(e)
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCartItem(id)
    ElMessage.success('删除成功')
    await loadCartList()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  }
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

const handleClearCart = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要清空购物车吗？此操作不可恢复',
      '清空购物车',
      {
        confirmButtonText: '确定清空',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
    await clearCart()
    ElMessage.success('购物车已清空')
    await loadCartList()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
      ElMessage.error('清空购物车失败')
    }
  }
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
    const cartIds = selectedItems.map(item => item.id)
    await batchDeleteCartItems(cartIds)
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
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedItems.length} 件商品吗？`,
      '删除商品',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const cartIds = selectedItems.map(item => item.id)
    await batchDeleteCartItems(cartIds)
    ElMessage.success('删除成功')
    isManageMode.value = false
    await loadCartList()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
      ElMessage.error('删除失败')
    }
  }
}
</script>

<style scoped>
.cart-page {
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
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass);
}

.main {
  padding-top: 120px;
  padding-bottom: 100px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.page-title .el-icon {
  font-size: 32px;
  color: var(--color-text-secondary);
}

.cart-count {
  font-size: 14px;
  color: var(--color-text-tertiary);
  padding: 6px 12px;
  background: var(--color-bg-glass);
  border-radius: var(--radius-md);
}

.empty-cart {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 40px;
  text-align: center;
}

.empty-illustration {
  width: 120px;
  height: 120px;
  margin-bottom: 24px;
  opacity: 0.8;
}

.empty-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.empty-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
  margin: 0 0 32px 0;
}

.cart-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 24px;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  transition: all var(--transition-base);
  border: 2px solid transparent;
}

.cart-item.selected {
  border-color: var(--color-text-primary);
  background: var(--color-bg-glass-hover);
}

.cart-item.out-of-stock {
  opacity: 0.6;
}

.item-select {
  flex-shrink: 0;
}

.item-image {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: var(--radius-md);
  overflow: hidden;
  cursor: pointer;
  flex-shrink: 0;
  background: var(--color-bg-glass);
}

.stock-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 12px;
  font-weight: 600;
}

.stock-badge {
  position: absolute;
  bottom: 4px;
  left: 4px;
  padding: 2px 8px;
  background: rgba(255, 107, 53, 0.9);
  color: white;
  font-size: 10px;
  font-weight: 600;
  border-radius: var(--radius-sm);
}

.item-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.item-brand {
  font-size: 10px;
  color: var(--color-text-tertiary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.item-name {
  font-size: 15px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin: 0;
  cursor: pointer;
  transition: color var(--transition-fast);
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.4;
}

.item-name:hover {
  color: var(--color-accent-hover);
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
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-bg-glass);
}

.quantity-selector.disabled {
  opacity: 0.5;
  pointer-events: none;
}

.qty-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  color: var(--color-text-secondary);
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.qty-btn:hover:not(:disabled) {
  background: var(--color-bg-glass-hover);
  color: var(--color-text-primary);
}

.qty-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

.quantity-selector input {
  width: 44px;
  height: 32px;
  text-align: center;
  background: transparent;
  border: none;
  border-left: 1px solid var(--color-border);
  border-right: 1px solid var(--color-border);
  color: var(--color-text-primary);
  font-size: 14px;
  font-weight: 600;
  outline: none;
  -moz-appearance: textfield;
}

.quantity-selector input::-webkit-outer-spin-button,
.quantity-selector input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.item-subtotal {
  text-align: right;
  flex-shrink: 0;
  min-width: 100px;
}

.subtotal-label {
  display: block;
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-bottom: 4px;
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
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-tertiary);
  cursor: pointer;
  transition: all var(--transition-fast);
  flex-shrink: 0;
}

.delete-btn:hover {
  color: #ff4d4f;
  border-color: #ff4d4f;
  background: rgba(255, 77, 79, 0.1);
}

.cart-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-radius: var(--radius-lg);
  position: fixed;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%);
  width: calc(100% - 48px);
  max-width: 1200px;
  box-shadow: var(--shadow-glass-lg);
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

.footer-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.total-info {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.total-label {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.total-price {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.checkout-btn {
  padding: 14px 48px;
  font-size: 16px;
}

.checkout-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px 20px;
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
}

.btn-secondary {
  background: transparent;
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
}

.btn-secondary:hover:not(:disabled) {
  border-color: var(--color-border-hover);
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
}

.btn-secondary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-danger {
  background: transparent;
  border: 1px solid #ff4d4f;
  color: #ff4d4f;
}

.btn-danger:hover:not(:disabled) {
  background: rgba(255, 77, 79, 0.1);
}

.btn-danger:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-text {
  background: transparent;
  color: var(--color-text-tertiary);
  padding: 8px 12px;
}

.btn-text:hover {
  color: #ff4d4f;
  background: rgba(255, 77, 79, 0.1);
}

.btn-text .el-icon {
  font-size: 16px;
}

.btn-manage {
  background: transparent;
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
}

.btn-manage:hover {
  border-color: var(--color-border-hover);
  color: var(--color-text-primary);
  background: var(--color-bg-glass);
}

.footer-right.manage-mode {
  gap: 12px;
}

/* Favorite Dialog Styles */
.favorite-dialog .el-dialog {
  border-radius: var(--radius-xl);
}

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
  background: var(--color-bg-glass);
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
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
  border: none;
}

.favorite-dialog-actions .btn-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
}

.favorite-dialog-actions .btn-primary:hover {
  background: var(--color-accent-hover);
}

.favorite-dialog-actions .btn-secondary {
  background: var(--color-bg-glass);
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
}

.favorite-dialog-actions .btn-secondary:hover {
  background: var(--color-bg-glass-hover);
  color: var(--color-text-primary);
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

  .page-title {
    font-size: 22px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .cart-footer {
    flex-direction: column;
    gap: 16px;
    padding: 16px;
    bottom: 16px;
    left: 12px;
    right: 12px;
    width: auto;
  }

  .footer-left,
  .footer-right {
    width: 100%;
    justify-content: space-between;
  }

  .checkout-btn {
    width: 100%;
  }

  .item-image {
    width: 80px;
    height: 80px;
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
}
</style>
