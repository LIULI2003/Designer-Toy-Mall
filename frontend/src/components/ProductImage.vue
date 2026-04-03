<template>
  <div class="product-image-wrapper">
    <div class="product-image-container" :style="containerStyle">
      <img
        v-if="imageSrc"
        :src="imageSrc"
        :alt="alt"
        class="product-image"
        @error="handleError"
        @load="handleLoad"
      />
      <div v-if="!loaded || error" class="image-placeholder">
        <div class="placeholder-content">
          <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" class="placeholder-icon">
            <path d="M20.59 13.41L13.42 20.58C13.2343 20.766 13.0137 20.9135 12.7709 21.0141C12.5281 21.1148 12.2678 21.1666 12.005 21.1666C11.7422 21.1666 11.4819 21.1148 11.2391 21.0141C10.9963 20.9135 10.7757 20.766 10.59 20.58L2 12V2H12L20.59 10.59C20.9625 10.9647 21.1716 11.4716 21.1716 12C21.1716 12.5284 20.9625 13.0353 20.59 13.41Z" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M7 7H7.01" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <span class="placeholder-text">{{ alt || '潮流玩具' }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  src: {
    type: String,
    default: ''
  },
  alt: {
    type: String,
    default: '商品图片'
  },
  width: {
    type: [Number, String],
    default: '100%'
  },
  height: {
    type: [Number, String],
    default: '100%'
  }
})

const loaded = ref(false)
const error = ref(false)

const imageSrc = computed(() => {
  if (!props.src) {
    // 使用默认图片 URL
    return 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=trendy%20toy%20figure&image_size=landscape_16_9'
  }
  
  if (props.src.startsWith('http://') || props.src.startsWith('https://')) {
    return props.src
  }
  
  if (props.src.startsWith('/')) {
    return props.src
  }
  
  return '/' + props.src
})

const containerStyle = computed(() => ({
  width: typeof props.width === 'number' ? props.width + 'px' : props.width,
  height: typeof props.height === 'number' ? props.height + 'px' : props.height
}))

const handleLoad = () => {
  loaded.value = true
  error.value = false
}

const handleError = () => {
  error.value = true
  loaded.value = false
}
</script>

<style scoped>
.product-image-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
}

.product-image-container {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  background: transparent;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-image-container:hover .product-image {
  transform: scale(1.05);
}

.image-placeholder {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, 
    rgba(255, 255, 255, 0.9) 0%, 
    rgba(240, 240, 240, 0.95) 50%, 
    rgba(255, 255, 255, 0.9) 100%);
}

.placeholder-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  opacity: 0.5;
}

.placeholder-icon {
  width: 48px;
  height: 48px;
  color: #333;
}

.placeholder-text {
  font-size: 12px;
  color: #666;
  text-align: center;
  max-width: 80%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
