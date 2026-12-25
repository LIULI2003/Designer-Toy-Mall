<template>
  <!-- 独立页面模式 -->
  <div v-if="!isModal" class="tracking-page">
    <div class="background-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
    </div>

    <header class="page-header">
      <div class="header-content">
        <button class="back-button glass-button" @click="router.go(-1)">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回</span>
        </button>
        <div class="page-title">
          <el-icon class="title-icon"><Van /></el-icon>
          <h1>物流详情</h1>
        </div>
        <div class="header-spacer"></div>
      </div>
    </header>

    <main class="page-content">
      <TrackingContent :order-id="orderId" />
    </main>
  </div>

  <!-- 弹窗模式 -->
  <Teleport v-else to="body">
    <transition name="modal-fade">
      <div class="tracking-modal-overlay" v-if="visible" @click="handleClose">
        <div class="tracking-modal-container" @click.stop>
          <div class="tracking-modal-header">
            <button class="back-button glass-button" @click.stop="handleClose">
              <el-icon><ArrowLeft /></el-icon>
              <span>关闭</span>
            </button>
            <div class="page-title">
              <el-icon class="title-icon"><Van /></el-icon>
              <h1>物流详情</h1>
            </div>
            <div class="header-spacer"></div>
          </div>

          <div class="tracking-modal-body">
            <TrackingContent :order-id="orderId" />
          </div>
        </div>
      </div>
    </transition>
  </Teleport>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowLeft, Van } from '@element-plus/icons-vue'
import TrackingContent from './TrackingContent.vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: undefined // 不传这个 prop 则视为页面模式
  },
  orderId: {
    type: [Number, String],
    default: undefined
  }
})

const emit = defineEmits(['close'])

const router = useRouter()
const route = useRoute()

const isModal = computed(() => props.visible !== undefined)

const orderId = computed(() => {
  return props.orderId || route.params.orderId
})

const handleClose = () => {
  emit('close')
}
</script>

<script>
export default {
  name: 'TrackingDetail'
}
</script>

<style scoped>
/* ==================== 页面模式样式 ==================== */
.tracking-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8f0 100%);
  position: relative;
  overflow-x: hidden;
}

.background-decoration {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.4;
}

.circle-1 {
  width: 500px;
  height: 500px;
  background: linear-gradient(135deg, #1a1a1a 0%, #4a4a4a 100%);
  top: -200px;
  right: -150px;
}

.circle-2 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #4a4a4a 0%, #8a8a8a 100%);
  bottom: -150px;
  left: -100px;
}

.circle-3 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #6a6a6a 0%, #aaaaaa 100%);
  top: 40%;
  left: 30%;
}

.page-header {
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 20px 24px;
  backdrop-filter: blur(20px);
  background: rgba(255, 255, 255, 0.1);
}

.header-content {
  max-width: 900px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 20px;
}

.back-button {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border-radius: 50px;
  font-size: 14px;
  font-weight: 600;
  border: 1px solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(12px);
  background: rgba(255, 255, 255, 0.25);
  color: #333;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

.back-button:hover {
  background: rgba(255, 255, 255, 0.4);
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  font-size: 28px;
  color: #1a1a1a;
}

.page-title h1 {
  margin: 0;
  font-size: 22px;
  font-weight: 800;
  color: #1a1a1a;
}

.header-spacer {
  flex: 1;
}

.page-content {
  position: relative;
  z-index: 1;
  padding: 20px 24px 60px;
}

/* ==================== 弹窗模式样式 ==================== */
.tracking-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(4px);
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: opacity 0.3s ease;
}

.modal-fade-enter-from,
.modal-fade-leave-to {
  opacity: 0;
}

.modal-fade-enter-active .tracking-modal-container,
.modal-fade-leave-active .tracking-modal-container {
  transition: transform 0.3s ease, opacity 0.3s ease;
}

.modal-fade-enter-from .tracking-modal-container,
.modal-fade-leave-to .tracking-modal-container {
  transform: scale(0.95);
  opacity: 0;
}

.tracking-modal-container {
  width: 100%;
  max-width: 900px;
  max-height: 90vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8f0 100%);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
}

.tracking-modal-header {
  padding: 20px 24px;
  backdrop-filter: blur(20px);
  background: rgba(255, 255, 255, 0.1);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  gap: 20px;
  flex-shrink: 0;
}

.tracking-modal-body {
  flex: 1;
  overflow-y: auto;
  padding: 20px 24px 24px;
}

/* ==================== 响应式 ==================== */
@media (max-width: 900px) {
  .tracking-modal-overlay {
    padding: 12px;
  }

  .tracking-modal-container {
    max-width: 100%;
    max-height: 95vh;
    border-radius: 20px;
  }

  .tracking-modal-header {
    padding: 16px;
  }

  .page-title h1 {
    font-size: 18px;
  }

  .tracking-modal-body {
    padding: 16px;
  }
}
</style>
