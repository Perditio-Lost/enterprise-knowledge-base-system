<template>
  <div class="auth-page" :data-theme="theme" ref="pageRef">
    <!-- Header（占位） -->
    <header class="auth-header" />

    <!-- Main -->
    <main class="auth-main">
      <div class="card-grid">
        <!-- Brand Flip -->
        <div class="brand-flip-wrapper">
          <div class="brand-flip-card" :class="{ flipped: isRegister }">

            <!-- Brand Front -->
            <section class="glass-card brand-card brand-front">
              <div class="brand-content">
                <div class="brand-logo">
                  <img src="../assets/logo.png" alt="logo" draggable="false"/>
                </div>
                <h1>Knowledge Base</h1>
                <p>统一的企业知识管理与检索工具</p>
              </div>
            </section>

            <!-- Brand Back（注册态展示） -->
            <section class="glass-card brand-card brand-back">
              <div class="brand-content">
                <h1>Welcome!</h1>
                <h2>Knowledge Base</h2>
                <p>创建账号，开始你的知识之旅</p>
                <p>一站式存储、检索、分享企业核心知识</p>
                <p class="slogan" draggable="false" >
                  让知识流转更顺畅&nbsp;让工作决策更高效
                </p>
              </div>
            </section>

          </div>
        </div>


        <!-- Flip Login / Register -->
        <div class="flip-wrapper">
          <div class="flip-card" :class="{ flipped: isRegister }">

            <!-- Login -->
            <section class="glass-card login-card front">
              <button class="theme-toggle" @click="toggleTheme">
                {{ theme === 'light' ? 'Dark' : 'Light' }}
              </button>

              <h2>登录</h2>

              <el-select v-model="role" size="large" placeholder="选择身份">
                <el-option label="普通用户" value="user" />
                <el-option label="管理员" value="manager" />
                <el-option label="系统管理员" value="root" />
              </el-select>

              <el-input v-model="username" size="large" placeholder="账号" />
              <el-input
                  v-model="password"
                  size="large"
                  type="password"
                  show-password
                  placeholder="密码"
              />

              <el-button size="large" type="primary" class="full" @click="login">
                登录
              </el-button>

              <div class="switch" @click="isRegister = true">
                没有账号？<span>注册</span>
              </div>
            </section>

            <!-- Register -->
            <section class="glass-card login-card back">
              <button class="theme-toggle" @click="toggleTheme">
                {{ theme === 'light' ? 'Dark' : 'Light' }}
              </button>
              <h2>注册</h2>
              <el-input v-model="register.username" size="large" placeholder="账号" />
              <el-input
                  v-model="register.password"
                  size="large"
                  type="password"
                  placeholder="密码"
              />
              <el-input
                  v-model="register.confirm"
                  size="large"
                  type="password"
                  placeholder="确认密码"
              />

              <el-button size="large" type="primary" class="full" @click="submitRegister">
                注册
              </el-button>

              <div class="switch" @click="isRegister = false">
                已有账号？<span>登录</span>
              </div>
            </section>

          </div>
        </div>
      </div>
    </main>

    <!-- Footer -->
    <footer class="auth-footer">
      © 2025 Knowledge Base System. All rights reserved.
    </footer>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import {ElMessage} from "element-plus";
import {loginApi, registerApi} from "@/api/auth.js";

const theme = ref('light')
const isRegister = ref(false)
const pageRef = ref(null)

const role = ref('')
const username = ref('')
const password = ref('')

const register = ref({
  username: '',
  password: '',
  confirm: ''
})

const router = useRouter()
const store = useUserStore()

const toggleTheme = async (event) => {
  const x = event.clientX
  const y = event.clientY
  
  // 计算需要覆盖整个屏幕的圆形半径（增加额外余量确保覆盖边角）
  const endRadius = Math.hypot(
    Math.max(x, window.innerWidth - x),
    Math.max(y, window.innerHeight - y)
  ) * 1.5  // 增加50%的余量，确保完全覆盖

  const oldTheme = theme.value
  const newTheme = oldTheme === 'light' ? 'dark' : 'light'
  
  // 立即切换主题（让按钮文字立即更新）
  theme.value = newTheme
  
  // 创建旧主题的页面副本作为遮罩
  const oldThemeClone = pageRef.value.cloneNode(true)
  oldThemeClone.setAttribute('data-theme', oldTheme)
  oldThemeClone.style.cssText = `
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    z-index: 9999;
    pointer-events: none;
  `
  document.body.appendChild(oldThemeClone)
  
  // 创建新主题的圆形扩散层
  const newThemeClone = pageRef.value.cloneNode(true)
  newThemeClone.setAttribute('data-theme', newTheme)
  newThemeClone.style.cssText = `
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    z-index: 10000;
    pointer-events: none;
    clip-path: circle(0px at ${x}px ${y}px);
  `
  document.body.appendChild(newThemeClone)
  
  // 强制重绘
  await nextTick()
  newThemeClone.offsetHeight
  
  // 添加过渡动画（使用更平滑的缓动函数）
  newThemeClone.style.transition = 'clip-path 0.8s cubic-bezier(0.4, 0, 0.2, 1)'
  
  // 触发圆形扩散动画（从小到大）
  requestAnimationFrame(() => {
    newThemeClone.style.clipPath = `circle(${endRadius}px at ${x}px ${y}px)`
  })
  
  // 动画结束后清理
  setTimeout(() => {
    if (oldThemeClone.parentNode) {
      document.body.removeChild(oldThemeClone)
    }
    if (newThemeClone.parentNode) {
      document.body.removeChild(newThemeClone)
    }
  }, 800)
}

const login = async () => {
  if (!role.value || !username.value || !password.value) {
    ElMessage.warning('请填写完整信息')
    return
  }

  try {
    const res = await loginApi({
      username: username.value,
      password: password.value,
      role: role.value
    })

    // 根据你的后端返回结构调整
    const data = res.data.data
    const token = data.token
    const roleFromServer = data.role

    // 存 Pinia / Vuex
    store.login(token, roleFromServer)

    // 本地持久化
    localStorage.setItem('token', token)

    await router.push('/')
  } catch (err) {
    ElMessage.error(
        err.response?.data?.message || '登录失败'
    )
  }
}

const submitRegister = async () => {
  if (!register.value.username || !register.value.password) {
    ElMessage.warning('请填写完整注册信息')
    return
  }

  if (register.value.password !== register.value.confirm) {
    ElMessage.warning('两次密码不一致')
    return
  }

  try {
    await registerApi({
      username: register.value.username,
      password: register.value.password,
      role: 'user'  // 默认角色为普通用户
    })

    ElMessage.success('注册成功，请登录')
    isRegister.value = false
    // 清空注册表单
    register.value = { username: '', password: '', confirm: '' }
  } catch (err) {
    ElMessage.error(
        err.response?.data?.message || '注册失败'
    )
  }
}
</script>

<style>
/* 引入方正楷体字体 */
@import url('https://cdn.jsdelivr.net/npm/lxgw-wenkai-webfont@1.1.0/style.css');

/* 全局重置，使用非 scoped 样式确保优先级 */
html {
  margin: 0 !important;
  padding: 0 !important;
}

body {
  margin: 0 !important;
  padding: 0 !important;
}
</style>

<style scoped>
/* =========================
   Theme Variables
========================= */
.auth-page[data-theme='light'] {
  --bg: #f5f7fb;
  --card-bg: rgba(255, 255, 255, 0.6);
  --border: rgba(0, 0, 0, 0.06);
  --text-main: #0f172a;
  --text-sub: #475569;
  --primary: #2563eb;

  --el-bg-color: transparent;
  --el-fill-color-blank: rgba(255, 255, 255, 0.85);
  --el-border-color: rgba(0, 0, 0, 0.12);
  --el-text-color-regular: #0f172a;
}

.auth-page[data-theme='dark'] {
  --bg: #0d1117;
  --card-bg: rgba(22, 27, 34, 0.72);
  --border: rgba(255, 255, 255, 0.08);
  --text-main: #e6edf3;
  --text-sub: #9da7b3;
  --primary: #3b82f6;

  --el-bg-color: transparent;
  --el-fill-color-blank: rgba(255, 255, 255, 0.04);
  --el-border-color: rgba(255, 255, 255, 0.14);
  --el-text-color-regular: #e6edf3;
  --el-text-color-placeholder: #7d8590;
}

/* =========================
   Base Layout
========================= */
.auth-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background:
      radial-gradient(600px at 20% 20%, rgba(59,130,246,0.18), transparent),
      radial-gradient(700px at 80% 80%, rgba(99,102,241,0.15), transparent),
      var(--bg);
  color: var(--text-main);
  transition: none;
  position: relative;
  overflow: hidden;
}

.auth-header {
  height: 64px;
}

.auth-main {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 32px 16px;
}

.card-grid {
  display: grid;
  grid-template-columns: 420px 420px;
  gap: 32px;
  width: 100%;
  justify-content: center;
}

@media (max-width: 900px) {
  .card-grid {
    grid-template-columns: 1fr;
    max-width: 420px;
    padding: 0 16px;
  }
}

/* =========================
   Glass Card
========================= */
.glass-card {
  background: var(--card-bg);
  backdrop-filter: blur(28px) saturate(150%);
  border: 1px solid var(--border);
  border-radius: 20px;
  padding: 32px;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.35);
}

/* =========================
   Brand Card
========================= */
.brand-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.brand-logo {
  margin-bottom: 16px;
}

.brand-logo img {
  max-width: 120px;
  user-select: none;
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  -webkit-touch-callout: none;
}

/* Slogan 样式 */
.slogan {
  position: relative;
  font-size: 20px;
  font-weight: 500;
  font-family: 'LXGW WenKai', 'FZKai-Z03S', 'STKaiti', 'KaiTi', serif;
  letter-spacing: 1px;
  line-height: 1.8;
  user-select: none;
  background: linear-gradient(
    120deg,
    var(--primary),
    #3b82f6,
    #8b5cf6,
    var(--primary)
  );
  background-size: 200% auto;
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: gradient-shift 3s ease infinite;
  padding: 8px 0;
  margin-top: 12px;
}

@keyframes gradient-shift {
  0%, 100% {
    background-position: 0 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

/* =========================
   Flip Core
========================= */
.flip-wrapper {
  perspective: 1200px;
  width: 420px;
}

@media (max-width: 900px) {
  .flip-wrapper {
    width: 100%;
  }
}

.flip-card {
  position: relative;
  width: 100%;
  min-height: 420px;
  transform-style: preserve-3d;
  transition: transform 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

.flip-card.flipped {
  transform: rotateY(180deg);
}

.front,
.back {
  position: absolute;
  inset: 0;
  backface-visibility: hidden;
}

.back {
  transform: rotateY(180deg);
}

/* =========================
   Login / Register Card
========================= */
.login-card h2 {
  margin-bottom: 24px;
  text-align: center;
}

.login-card :deep(.el-input),
.login-card :deep(.el-select),
.login-card :deep(.el-button) {
  margin-bottom: 16px;
}

.full {
  width: 100%;
}

.switch {
  text-align: center;
  font-size: 14px;
  color: var(--text-sub);
  cursor: pointer;
}

.switch span {
  color: var(--primary);
}

/* =========================
   Theme Toggle
========================= */
.theme-toggle {
  position: absolute;
  top: 16px;
  right: 16px;
  border: 1px solid var(--border);
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(12px);
  padding: 6px 12px;
  border-radius: 10px;
  cursor: pointer;
  font-size: 13px;
  color: var(--text-sub);
  transition: all 0.3s ease;
  z-index: 10;
}

.theme-toggle:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.theme-toggle:active {
  transform: scale(0.95);
}

/* =========================
   Footer
========================= */
.auth-footer {
  text-align: center;
  padding: 16px;
  font-size: 13px;
  color: var(--text-sub);
}

.flip-card:hover .glass-card,
.brand-flip-card:hover .glass-card {
  box-shadow:
      0 20px 40px rgba(0, 0, 0, 0.18),
      inset 0 1px 0 rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(18px);
}
.glass-card {
  transition:
      box-shadow 0.3s ease,
      backdrop-filter 0.3s ease,
      border-color 0.3s ease;
}

/* =========================
   Brand Flip（反向）
========================= */
.brand-flip-wrapper {
  perspective: 1200px;
  width: 420px;
}

@media (max-width: 900px) {
  .brand-flip-wrapper {
    width: 100%;
  }
}

.brand-flip-card {
  position: relative;
  width: 100%;
  min-height: 420px;
  transform-style: preserve-3d;
  transition: transform 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 关键：反向旋转 */
.brand-flip-card.flipped {
  transform: rotateY(-180deg);
}

.brand-front,
.brand-back {
  position: absolute;
  inset: 0;
  backface-visibility: hidden;
}

.brand-back {
  transform: rotateY(180deg);
}

</style>