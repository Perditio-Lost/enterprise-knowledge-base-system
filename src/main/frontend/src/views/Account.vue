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

              <div class="switch">
                <span @click="openForgotPasswordDialog">忘记密码</span>
                <span class="divider">|</span>
                <span @click="isRegister = true">注册账号</span>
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

              <el-button size="large" type="primary" class="full" @click="openEmailDialog">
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

    <!-- 邮箱验证 Dialog -->
    <el-dialog
        v-model="emailDialogVisible"
        title="绑定邮箱"
        width="400px"
        align-center
        :modal="false"
        class="email-dialog"
    >
      <el-form label-width="80px">
        <el-form-item label="邮箱">
          <el-input v-model="emailForm.email" type="email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="验证码">
          <el-input v-model="emailForm.code" placeholder="请输入验证码">
            <template #append>
              <el-button @click="sendVerificationCode" :disabled="codeSending || countdown > 0">
                {{ countdown > 0 ? `${countdown}秒后重试` : '发送' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="emailDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRegisterWithEmail">注册</el-button>
      </template>
    </el-dialog>

    <!-- 自定义模糊背景遮罩 -->
    <transition name="blur-fade">
      <div v-if="emailDialogVisible || forgotPasswordDialogVisible" class="blur-backdrop" @click="closeAllDialogs"></div>
    </transition>

    <!-- 忘记密码 Dialog -->
    <el-dialog
        v-model="forgotPasswordDialogVisible"
        title="重置密码"
        width="400px"
        align-center
        :modal="false"
        class="email-dialog"
    >
      <el-form label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="forgotPasswordForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="forgotPasswordForm.email" type="email" placeholder="请输入绑定的邮箱" />
        </el-form-item>
        <el-form-item label="验证码">
          <el-input v-model="forgotPasswordForm.code" placeholder="请输入验证码">
            <template #append>
              <el-button @click="sendForgotPasswordCode" :disabled="forgotCodeSending || forgotCountdown > 0">
                {{ forgotCountdown > 0 ? `${forgotCountdown}秒后重试` : '发送' }}
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="forgotPasswordForm.newPassword" type="password" placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="forgotPasswordForm.confirmPassword" type="password" placeholder="请再次输入密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="forgotPasswordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitResetPassword">重置密码</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, nextTick, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from "element-plus";
import { loginApi, registerApi, resetPasswordApi } from "@/api/auth.js";
import { sendVerificationCodeApi } from '@/api/email'

const theme = ref('light')
const isRegister = ref(false)
const pageRef = ref(null)

// 同步主题到 HTML 根元素，让 Dialog 能获取 CSS 变量
watch(theme, (newTheme) => {
  document.documentElement.setAttribute('data-theme', newTheme)
}, { immediate: true })

onMounted(() => {
  // 初始化时设置主题
  document.documentElement.setAttribute('data-theme', theme.value)
})

const role = ref('')
const username = ref('')
const password = ref('')

const register = ref({
  username: '',
  password: '',
  confirm: ''
})

const emailDialogVisible = ref(false)
const emailForm = ref({
  email: '',
  code: ''
})
const codeSending = ref(false)
const countdown = ref(0)

// 忘记密码相关
const forgotPasswordDialogVisible = ref(false)
const forgotPasswordForm = ref({
  username: '',
  email: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})
const forgotCodeSending = ref(false)
const forgotCountdown = ref(0)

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

    console.log('登录响应:', res)  // 调试信息
    console.log('res.data:', res.data)  // 调试信息

    // 响应拦截器返回的是 Result 对象 { code, message, data }
    // data 才是真正的业务数据
    const data = res.data  // res.data 包含 { token, username, role, userId, email, avatarUrl, fullName, birthday }

    if (!data) {
      throw new Error('登录响应数据为空')
    }

    const token = data.token
    const roleFromServer = data.role
    const usernameFromServer = data.username
    const userId = data.userId
    const email = data.email || ''
    const avatarUrl = data.avatarUrl || ''
    const fullName = data.fullName || ''
    const birthday = data.birthday || ''

    console.log('Token:', token)  // 调试信息

    // 存 Pinia
    store.login(token, roleFromServer, usernameFromServer, userId, email, avatarUrl, fullName, birthday)

    ElMessage.success('登录成功')
    await router.push('/dashboard')
  } catch (err) {
    console.error('登录错误:', err)  // 调试信息
    ElMessage.error(err.message || '登录失败')
  }
}

// 打开邮箱验证弹窗
const openEmailDialog = () => {
  if (!register.value.username || !register.value.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }

  if (register.value.password !== register.value.confirm) {
    ElMessage.warning('两次密码不一致')
    return
  }

  emailDialogVisible.value = true
}

// 发送验证码
const sendVerificationCode = async () => {
  if (!emailForm.value.email) {
    ElMessage.warning('请输入邮箱')
    return
  }

  // 邮箱格式验证
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(emailForm.value.email)) {
    ElMessage.warning('邮箱格式不正确')
    return
  }

  try {
    codeSending.value = true
    await sendVerificationCodeApi(emailForm.value.email)
    ElMessage.success('验证码已发送，请查收邮件')

    // 开始倒计时
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (err) {
    ElMessage.error(err.message || '发送验证码失败')
  } finally {
    codeSending.value = false
  }
}

// 提交注册（带邮箱验证）
const submitRegisterWithEmail = async () => {
  if (!emailForm.value.email || !emailForm.value.code) {
    ElMessage.warning('请填写邮箱和验证码')
    return
  }

  try {
    await registerApi({
      username: register.value.username,
      password: register.value.password,
      role: 'user',
      email: emailForm.value.email,
      code: emailForm.value.code
    })

    ElMessage.success('注册成功，请登录')
    emailDialogVisible.value = false
    isRegister.value = false

    // 清空表单
    register.value = { username: '', password: '', confirm: '' }
    emailForm.value = { email: '', code: '' }
  } catch (err) {
    // 响应拦截器会抛出 Error 对象，直接获取 message
    ElMessage.error(err.message || '注册失败')
  }
}

// 关闭所有 Dialog
const closeAllDialogs = () => {
  emailDialogVisible.value = false
  forgotPasswordDialogVisible.value = false
}

// 打开忘记密码弹窗
const openForgotPasswordDialog = () => {
  forgotPasswordDialogVisible.value = true
}

// 发送忘记密码验证码
const sendForgotPasswordCode = async () => {
  if (!forgotPasswordForm.value.email) {
    ElMessage.warning('请输入邮箱')
    return
  }

  // 邮箱格式验证
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(forgotPasswordForm.value.email)) {
    ElMessage.warning('邮箱格式不正确')
    return
  }

  try {
    forgotCodeSending.value = true
    await sendVerificationCodeApi(forgotPasswordForm.value.email)
    ElMessage.success('验证码已发送，请查收邮件')

    // 开始倒计时
    forgotCountdown.value = 60
    const timer = setInterval(() => {
      forgotCountdown.value--
      if (forgotCountdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (err) {
    ElMessage.error(err.message || '发送验证码失败')
  } finally {
    forgotCodeSending.value = false
  }
}

// 提交重置密码
const submitResetPassword = async () => {
  const form = forgotPasswordForm.value

  if (!form.username || !form.email || !form.code || !form.newPassword || !form.confirmPassword) {
    ElMessage.warning('请填写所有字段')
    return
  }

  if (form.newPassword !== form.confirmPassword) {
    ElMessage.warning('两次密码不一致')
    return
  }

  try {
    await resetPasswordApi({
      username: form.username,
      email: form.email,
      code: form.code,
      newPassword: form.newPassword
    })

    ElMessage.success('密码重置成功，请登录')
    forgotPasswordDialogVisible.value = false

    // 清空表单
    forgotPasswordForm.value = {
      username: '',
      email: '',
      code: '',
      newPassword: '',
      confirmPassword: ''
    }
  } catch (err) {
    ElMessage.error(err.message || '重置密码失败')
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

/* =========================
   Select 下拉菜单样式（全局）
========================= */
/* 暗色模式下拉框 */
html[data-theme='dark'] .el-select-dropdown {
  background: #161b22 !important;
  border: 1px solid rgba(255, 255, 255, 0.14) !important;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.6) !important;
}

html[data-theme='dark'] .el-select-dropdown__item {
  color: #e6edf3 !important;
}

html[data-theme='dark'] .el-select-dropdown__item:hover {
  background: rgba(59, 130, 246, 0.15) !important;
}

html[data-theme='dark'] .el-select-dropdown__item.selected {
  color: #3b82f6 !important;
  background: rgba(59, 130, 246, 0.2) !important;
}

html[data-theme='dark'] .el-select-dropdown__item.hover {
  background: rgba(59, 130, 246, 0.15) !important;
}

/* 亮色模式下拉框 */
html[data-theme='light'] .el-select-dropdown {
  background: #ffffff !important;
  border: 1px solid rgba(0, 0, 0, 0.12) !important;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15) !important;
}

html[data-theme='light'] .el-select-dropdown__item {
  color: #0f172a !important;
}

html[data-theme='light'] .el-select-dropdown__item:hover {
  background: rgba(37, 99, 235, 0.08) !important;
}

html[data-theme='light'] .el-select-dropdown__item.selected {
  color: #2563eb !important;
  background: rgba(37, 99, 235, 0.12) !important;
}

/* Popper 容器 */
html[data-theme='dark'] .el-popper.is-light {
  background: #161b22 !important;
  border-color: rgba(255, 255, 255, 0.14) !important;
}

html[data-theme='dark'] .el-popper.is-light .el-popper__arrow::before {
  background: #161b22 !important;
  border-color: rgba(255, 255, 255, 0.14) !important;
}
</style>

<style scoped>
/* =========================
   Theme Variables
========================= */
/* 全局变量，确保 Dialog 也能访问 */
:root[data-theme='light'],
.auth-page[data-theme='light'] {
  --bg: #f5f7fb;
  --card-bg: rgba(255, 255, 255, 0.6);
  --dialog-bg: #f5f7fb;
  --border: rgba(0, 0, 0, 0.06);
  --dialog-border: rgba(0, 0, 0, 0.15);
  --text-main: #0f172a;
  --text-sub: #475569;
  --primary: #2563eb;

  --el-bg-color: transparent;
  --el-fill-color-blank: rgba(255, 255, 255, 0.85);
  --el-border-color: rgba(0, 0, 0, 0.12);
  --el-text-color-regular: #0f172a;
}

:root[data-theme='dark'],
.auth-page[data-theme='dark'] {
  --bg: #0d1117;
  --card-bg: rgba(22, 27, 34, 0.72);
  --dialog-bg: #0d1117;
  --border: rgba(255, 255, 255, 0.08);
  --dialog-border: rgba(255, 255, 255, 0.2);
  --text-main: #e6edf3;
  --text-sub: #9da7b3;
  --primary: #3b82f6;

  --el-bg-color: transparent;
  --el-fill-color-blank: rgba(255, 255, 255, 0.04);
  --el-border-color: rgba(255, 255, 255, 0.14);
  --el-text-color-regular: #e6edf3;
  --el-text-color-placeholder: #7d8590;

  /* Select 下拉框样式 */
  --el-bg-color-overlay: #161b22;
  --el-fill-color-light: rgba(255, 255, 255, 0.08);
  --el-text-color-primary: #e6edf3;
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
.login-card :deep(.el-select) {
  margin-bottom: 16px;
}

.login-card :deep(.el-button) {
  margin-bottom: 16px;
}

/* 登录/注册按钮样式修复 */
.login-card :deep(.el-button--primary) {
  background: var(--primary) !important;
  border-color: var(--primary) !important;
  color: #ffffff !important;
}

.login-card :deep(.el-button--primary:hover) {
  opacity: 0.9;
}

.full {
  width: 100%;
}

.switch {
  text-align: center;
  font-size: 14px;
  color: var(--text-sub);
  user-select: none;
}

.switch span:not(.divider) {
  color: var(--primary);
  cursor: pointer;
  transition: all 0.3s;
}

.switch span:not(.divider):hover {
  opacity: 0.7;
}

.switch .divider {
  margin: 0 12px;
  color: var(--text-sub);
  opacity: 0.5;
  cursor: default;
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

/* =========================
   Email Dialog 模糊背景
========================= */
/* 自定义模糊背景遮罩 */
.blur-backdrop {
  position: fixed;
  inset: 0;
  z-index: 2000;
  backdrop-filter: blur(12px) brightness(0.7);
  -webkit-backdrop-filter: blur(12px) brightness(0.7);
  background: rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

/* 模糊背景淡入淡出动画 */
.blur-fade-enter-active,
.blur-fade-leave-active {
  transition: all 0.3s ease;
}

.blur-fade-enter-from,
.blur-fade-leave-to {
  opacity: 0;
  backdrop-filter: blur(0px) brightness(1);
  -webkit-backdrop-filter: blur(0px) brightness(1);
}

/* Dialog 卡片样式 */
:deep(.email-dialog) {
  /* 隐藏默认遮罩 */
  .el-overlay {
    display: none;
  }
}

/* Dialog 容器 */
.email-dialog :deep(.el-dialog) {
  z-index: 2001 !important;
  background-color: var(--dialog-bg) !important;
  border: 3px solid var(--dialog-border);
  border-radius: 20px;
  box-shadow:
      0 30px 60px rgba(0, 0, 0, 0.5),
      0 15px 30px rgba(0, 0, 0, 0.3),
      inset 0 2px 4px rgba(255, 255, 255, 0.15),
      inset 0 -2px 4px rgba(0, 0, 0, 0.1);
  padding: 0;
  outline: 2px solid rgba(255, 255, 255, 0.15);
  outline-offset: -5px;
  position: relative;
}

/* 顶部高光效果 */
.email-dialog :deep(.el-dialog)::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(
      90deg,
      transparent,
      rgba(255, 255, 255, 0.3) 50%,
      transparent
  );
  border-radius: 20px 20px 0 0;
}

/* Dialog 头部 */
.email-dialog :deep(.el-dialog__header) {
  padding: 24px 32px 16px;
  margin: 0;
  background-color: var(--dialog-bg) !important;

}

.email-dialog :deep(.el-dialog__title) {
  color: var(--text-main);
  font-size: 20px;
  font-weight: 600;
}

/* Dialog 关闭按钮 */
.email-dialog :deep(.el-dialog__headerbtn) {
  top: 20px;
  right: 20px;
}

.email-dialog :deep(.el-dialog__close) {
  color: var(--text-sub);
  font-size: 20px;
}

.email-dialog :deep(.el-dialog__close:hover) {
  color: var(--text-main);
}

/* Dialog 主体 */
.email-dialog :deep(.el-dialog__body) {
  padding: 16px 32px 24px;
  color: var(--text-main);
  background: transparent !important;
}

/* Dialog 底部 */
.email-dialog :deep(.el-dialog__footer) {
  padding: 1rem 0.5rem;
  border-top: 1px solid var(--border);
  background: transparent !important;
}

/* Form 样式 */
.email-dialog :deep(.el-form-item__label) {
  color: var(--text-main);
}

/* Input 样式 */
.email-dialog :deep(.el-input__wrapper) {
  background: var(--el-fill-color-blank);
  border: 1px solid var(--el-border-color);
  box-shadow: none;
}

.email-dialog :deep(.el-input__wrapper:hover) {
  border-color: var(--primary);
}

.email-dialog :deep(.el-input__wrapper.is-focus) {
  border-color: var(--primary);
  box-shadow: 0 0 0 1px var(--primary) inset;
}

.email-dialog :deep(.el-input__inner) {
  color: var(--text-main);
}

.email-dialog :deep(.el-input__inner::placeholder) {
  color: var(--text-sub);
}

/* Button 样式（只影响 Dialog 内的按钮）*/
/* Button 样式，仅影响 Dialog 内的按钮 */
.email-dialog :deep(.el-button) {
  border-radius: 8px;
}

.email-dialog :deep(.el-button--primary) {
  background: var(--primary);
  border-color: var(--primary);
}

.email-dialog :deep(.el-button--primary:hover) {
  opacity: 0.9;
}

</style>
