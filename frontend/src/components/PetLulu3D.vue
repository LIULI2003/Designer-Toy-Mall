<template>
  <div ref="hostRef" class="pet-3d" :class="{ hovering, dragging }">
    <canvas ref="canvasRef" class="pet-3d-canvas"></canvas>
  </div>
</template>

<script setup>
/**
 * 水豚噜噜 3D 桌宠渲染器（three.js）
 * - 加载 /models/lulu.glb，实时渲染，透明背景
 * - 空闲时缓慢自转 + 上下浮动
 * - 鼠标悬停时头部朝向指针，拖拽时轻微前倾摇摆
 * - 不可见（隐藏路由 / 页面切后台）时暂停渲染循环
 */
import { ref, onMounted, onUnmounted, watch } from 'vue'
import * as THREE from 'three'
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js'

const props = defineProps({
  size: { type: Number, default: 112 },
  modelUrl: { type: String, default: '/models/lulu.glb' },
  active: { type: Boolean, default: true },
  hovering: { type: Boolean, default: false },
  dragging: { type: Boolean, default: false }
})

const hostRef = ref(null)
const canvasRef = ref(null)

let renderer = null
let scene = null
let camera = null
let pivot = null           // 外层容器（浮动 / 倾斜 / 缩放），模型挂在它下面
let rafId = 0
let resizeObserver = null
let lastTime = 0
let clock = 0
let disposed = false
let hovering = props.hovering
let dragging = props.dragging

// 动画状态
const state = {
  spin: 0,          // 自转角
  spinSpeed: 0.32,  // 弧度/秒
  pointerX: 0,      // -1 ~ 1 指针归一化位置
  pointerY: 0,
  lookX: 0,         // 平滑后的看向量
  lookY: 0,
  tiltZ: 0,         // 拖拽倾斜
  vy: 0             // 浮动相位
}

function setup() {
  const canvas = canvasRef.value
  const host = hostRef.value
  if (!canvas || !host) return

  renderer = new THREE.WebGLRenderer({
    canvas,
    alpha: true,
    antialias: true,
    powerPreference: 'high-performance'
  })
  renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2))
  renderer.outputColorSpace = THREE.SRGBColorSpace
  // 不用 ACES 色调映射：它会把高饱和的黄/橙压成土黄色
  renderer.toneMapping = THREE.NoToneMapping
  renderer.setClearColor(0x000000, 0)

  scene = new THREE.Scene()

  // 模型贴图本身偏暗偏土，这里用「高环境光 + 低方向光」的近似平光方案，
  // 让颜色尽量贴近实拍图的鲜黄 / 鲜橙，而不是被阴影吃掉。
  scene.environment = null
  scene.environmentIntensity = 0
  scene.add(new THREE.AmbientLight(0xffffff, 2.6))

  const key = new THREE.DirectionalLight(0xffffff, 0.45)
  key.position.set(2.2, 4, 3.5)
  scene.add(key)
  const fill = new THREE.DirectionalLight(0xffffff, 0.25)
  fill.position.set(-3, 1.5, -2)
  scene.add(fill)

  camera = new THREE.PerspectiveCamera(26, 1, 0.01, 100)
  camera.position.set(0, 0.62, 3.05)
  camera.lookAt(0, 0.55, 0)

  pivot = new THREE.Group()
  scene.add(pivot)

  resize()
}

function resize() {
  const host = hostRef.value
  if (!host || !renderer || !camera) return
  const w = host.clientWidth || props.size
  const h = host.clientHeight || props.size
  renderer.setSize(w, h, false)
  camera.aspect = w / h
  camera.updateProjectionMatrix()
}

/**
 * 模型 baseColor 贴图整体偏暗偏土（平均 RGB ≈ 222/171/78，黄色发褐）。
 * 这里在浏览器端把贴图整体提亮、轻微加饱和并补一点蓝通道，让渲染结果
 * 接近实拍参考图的鲜黄（254/216/89）与鲜橙（253/164/38）。
 */
function fixMaterialColor(mat) {
  const map = mat.map
  if (!map || !map.image) return
  try {
    const img = map.image
    const c = document.createElement('canvas')
    c.width = img.width
    c.height = img.height
    const ctx = c.getContext('2d')
    ctx.drawImage(img, 0, 0)
    const data = ctx.getImageData(0, 0, c.width, c.height)
    const px = data.data
    const SAT = 1.10   // 饱和度增益
    const GAIN = 1.10  // 亮度增益
    for (let i = 0; i < px.length; i += 4) {
      let r = px[i], g = px[i + 1], b = px[i + 2]
      const l = 0.299 * r + 0.587 * g + 0.114 * b
      r = l + (r - l) * SAT
      g = l + (g - l) * SAT
      b = l + (b - l) * SAT
      px[i]     = Math.max(0, Math.min(255, r * GAIN + 4))
      px[i + 1] = Math.max(0, Math.min(255, g * GAIN + 4))
      px[i + 2] = Math.max(0, Math.min(255, b * (GAIN + 0.06) + 6))
    }
    ctx.putImageData(data, 0, 0)
    const tex = new THREE.CanvasTexture(c)
    tex.colorSpace = THREE.SRGBColorSpace
    tex.flipY = map.flipY
    tex.wrapS = map.wrapS
    tex.wrapT = map.wrapT
    tex.magFilter = map.magFilter
    tex.minFilter = map.minFilter
    tex.anisotropy = map.anisotropy
    tex.needsUpdate = true
    mat.map = tex
    mat.needsUpdate = true
  } catch (e) {
    /* 贴图处理失败时保留原贴图 */
  }
}

function loadModel() {
  const loader = new GLTFLoader()
  loader.load(
    props.modelUrl,
    (gltf) => {
      if (disposed) return
      const model = gltf.scene
      // 归一化：把模型缩放到大约 1.15 的高度，并底部对齐到 y=0
      const box = new THREE.Box3().setFromObject(model)
      const size = box.getSize(new THREE.Vector3())
      const center = box.getCenter(new THREE.Vector3())
      const targetH = 1.18
      const scale = targetH / (size.y || 1)
      model.scale.setScalar(scale)
      model.position.set(-center.x * scale, -box.min.y * scale, -center.z * scale)

      model.traverse((o) => {
        if (o.isMesh) {
          o.frustumCulled = false
          if (o.material) {
            o.material.envMapIntensity = 0
            o.material.metalness = 0
            o.material.roughness = 0.9
            o.material.side = THREE.FrontSide
            fixMaterialColor(o.material)
          }
        }
      })
      pivot.add(model)
      lastTime = performance.now()
      startLoop()
    },
    undefined,
    (err) => {
      // 加载失败不阻塞页面，仅记录
      console.warn('[PetLulu3D] 模型加载失败：', err?.message || err)
    }
  )
}

function startLoop() {
  if (rafId) return
  const tick = (now) => {
    rafId = requestAnimationFrame(tick)
    const dt = Math.min((now - lastTime) / 1000, 0.05)
    lastTime = now
    clock += dt
    update(dt)
    renderer.render(scene, camera)
  }
  rafId = requestAnimationFrame(tick)
}

function stopLoop() {
  if (rafId) {
    cancelAnimationFrame(rafId)
    rafId = 0
  }
}

function update(dt) {
  if (!pivot) return

  // 空闲时左右缓慢摆动（±15°），像摆件一样展示；悬停 / 拖拽时回正并跟随指针
  const swayAmp = dragging ? 0.02 : hovering ? 0.04 : 0.26
  const targetSpeed = 0.9
  state.spinSpeed += (targetSpeed - state.spinSpeed) * Math.min(1, dt * 3)
  state.spin = Math.sin(clock * state.spinSpeed) * swayAmp

  // 浮动（呼吸感）+ 轻微摇摆
  state.vy += dt * 1.9
  const bob = Math.sin(state.vy) * (dragging ? 0.012 : 0.022)
  const swayZ = Math.sin(state.vy * 0.5) * (dragging ? 0 : 0.035)

  // 头部朝向指针：把指针位置转换成 y 轴微转 + 前倾
  const targetLookX = hovering ? state.pointerX * 0.45 : 0
  const targetLookY = hovering ? state.pointerY * 0.10 : 0
  state.lookX += (targetLookX - state.lookX) * Math.min(1, dt * 5)
  state.lookY += (targetLookY - state.lookY) * Math.min(1, dt * 5)

  // 拖拽时轻微倾斜
  const targetTilt = dragging ? 0.14 : 0
  state.tiltZ += (targetTilt - state.tiltZ) * Math.min(1, dt * 6)

  // 注意：glTF 模型根节点自身带 -90° X 旋转（Y-up 校正），
  // 这里通过外层 pivot 变换，避免把自身旋转覆盖掉。
  pivot.position.y = bob
  pivot.rotation.y = state.spin + state.lookX
  pivot.rotation.x = -state.lookY + (dragging ? 0.05 : 0)
  pivot.rotation.z = state.tiltZ + swayZ

  // 拖拽时轻微缩放，像被拎起来
  const targetScale = dragging ? 1.05 : hovering ? 1.02 : 1
  pivot.scale.x += (targetScale - pivot.scale.x) * Math.min(1, dt * 8)
  pivot.scale.y += (targetScale - pivot.scale.y) * Math.min(1, dt * 8)
  pivot.scale.z += (targetScale - pivot.scale.z) * Math.min(1, dt * 8)
}

// 指针位置 → 归一化看向量
function onPointerMove(e) {
  const host = hostRef.value
  if (!host) return
  const rect = host.getBoundingClientRect()
  const cx = rect.left + rect.width / 2
  const cy = rect.top + rect.height / 2
  const nx = (e.clientX - cx) / (window.innerWidth * 0.5)
  const ny = (e.clientY - cy) / (window.innerHeight * 0.5)
  state.pointerX = Math.max(-1, Math.min(1, nx))
  state.pointerY = Math.max(-1, Math.min(1, ny))
}

function onVisibilityChange() {
  if (document.hidden) {
    stopLoop()
  } else if (props.active && scene) {
    lastTime = performance.now()
    startLoop()
  }
}

watch(() => props.hovering, (v) => {
  hovering = v
  if (v) window.addEventListener('pointermove', onPointerMove)
  else {
    window.removeEventListener('pointermove', onPointerMove)
    state.pointerX = 0
    state.pointerY = 0
  }
})

watch(() => props.dragging, (v) => { dragging = v })

watch(() => props.active, (v) => {
  if (v && !document.hidden) {
    lastTime = performance.now()
    startLoop()
  } else {
    stopLoop()
  }
})

onMounted(() => {
  hovering = props.hovering
  dragging = props.dragging
  setup()
  loadModel()
  if (props.hovering) window.addEventListener('pointermove', onPointerMove)
  document.addEventListener('visibilitychange', onVisibilityChange)
  if (typeof ResizeObserver !== 'undefined' && hostRef.value) {
    resizeObserver = new ResizeObserver(() => resize())
    resizeObserver.observe(hostRef.value)
  }
})

onUnmounted(() => {
  disposed = true
  stopLoop()
  window.removeEventListener('pointermove', onPointerMove)
  document.removeEventListener('visibilitychange', onVisibilityChange)
  if (resizeObserver) resizeObserver.disconnect()
  if (scene) {
    scene.traverse((o) => {
      if (o.isMesh) {
        o.geometry?.dispose?.()
        const mats = Array.isArray(o.material) ? o.material : [o.material]
        mats.forEach((m) => {
          if (!m) return
          Object.values(m).forEach((v) => { if (v && v.isTexture) v.dispose() })
          m.dispose?.()
        })
      }
    })
  }
  renderer?.dispose?.()
})
</script>

<style scoped>
.pet-3d {
  width: 112px;
  height: 112px;
  position: relative;
  cursor: grab;
  user-select: none;
  -webkit-user-drag: none;
}
.pet-3d.dragging {
  cursor: grabbing;
}
.pet-3d-canvas {
  width: 100%;
  height: 100%;
  display: block;
  outline: none;
  filter: drop-shadow(0 8px 12px rgba(120, 70, 10, 0.28));
  transition: filter 0.2s ease;
}
.pet-3d.hovering .pet-3d-canvas {
  filter: drop-shadow(0 10px 16px rgba(120, 70, 10, 0.36));
}
</style>
