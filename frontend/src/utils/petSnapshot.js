/**
 * 用同一份 3D 模型（/models/lulu.glb）渲染一张静态头像快照（dataURL）。
 * 供聊天面板的小头像 / 欢迎大头像使用，保证与悬浮桌宠造型、配色一致。
 */
import * as THREE from 'three'
import { GLTFLoader } from 'three/examples/jsm/loaders/GLTFLoader.js'

let cache = null

export function renderPetSnapshot(size = 256) {
  if (cache) return Promise.resolve(cache)
  return new Promise((resolve) => {
    let renderer
    try {
      const canvas = document.createElement('canvas')
      renderer = new THREE.WebGLRenderer({ canvas, alpha: true, antialias: true, preserveDrawingBuffer: true })
      renderer.setPixelRatio(1)
      renderer.setSize(size, size, false)
      renderer.outputColorSpace = THREE.SRGBColorSpace
      renderer.toneMapping = THREE.NoToneMapping
      renderer.setClearColor(0x000000, 0)

      const scene = new THREE.Scene()
      scene.add(new THREE.AmbientLight(0xffffff, 2.6))
      const key = new THREE.DirectionalLight(0xffffff, 0.45)
      key.position.set(2.2, 4, 3.5)
      scene.add(key)
      const fill = new THREE.DirectionalLight(0xffffff, 0.25)
      fill.position.set(-3, 1.5, -2)
      scene.add(fill)

      const camera = new THREE.PerspectiveCamera(26, 1, 0.01, 100)
      camera.position.set(0, 0.62, 3.05)
      camera.lookAt(0, 0.55, 0)

      const loader = new GLTFLoader()
      loader.load(
        '/models/lulu.glb',
        (gltf) => {
          try {
            const model = gltf.scene
            const box = new THREE.Box3().setFromObject(model)
            const s3 = box.getSize(new THREE.Vector3())
            const center = box.getCenter(new THREE.Vector3())
            const s = 1.18 / (s3.y || 1)
            model.scale.setScalar(s)
            model.position.set(-center.x * s, -box.min.y * s, -center.z * s)
            model.traverse((o) => {
              if (o.isMesh && o.material) {
                o.material.envMapIntensity = 0
                o.material.metalness = 0
                o.material.roughness = 0.9
                fixColor(o.material)
              }
            })
            const pivot = new THREE.Group()
            pivot.rotation.y = -0.5
            pivot.add(model)
            scene.add(pivot)
            renderer.render(scene, camera)
            cache = canvas.toDataURL('image/png')
            resolve(cache)
          } catch (e) {
            resolve('')
          } finally {
            try { renderer.dispose() } catch (e) { /* ignore */ }
          }
        },
        undefined,
        () => resolve('')
      )
    } catch (e) {
      resolve('')
    }
  })
}

/** 与 PetLulu3D 相同的贴图校色：提亮 + 轻微饱和 + 补蓝 */
function fixColor(mat) {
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
    const SAT = 1.10, GAIN = 1.10
    for (let i = 0; i < px.length; i += 4) {
      let r = px[i], g = px[i + 1], b = px[i + 2]
      const l = 0.299 * r + 0.587 * g + 0.114 * b
      r = l + (r - l) * SAT
      g = l + (g - l) * SAT
      b = l + (b - l) * SAT
      px[i] = Math.max(0, Math.min(255, r * GAIN + 4))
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
    tex.needsUpdate = true
    mat.map = tex
    mat.needsUpdate = true
  } catch (e) { /* ignore */ }
}
