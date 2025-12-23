<template>
  <div class="auth-page" :data-theme="theme">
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
                <h1>Welcome</h1>
                <p>创建账号，开始你的知识之旅</p>
                <p>一站式存储、检索、分享企业核心知识</p>
                <p>Knowledge Base</p>
                <p>
                  <u><strong>让知识流转更顺畅，让工作决策更高效</strong></u>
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
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import {ElMessage} from "element-plus";
import {loginApi, registerApi} from "@/api/auth.js";

const theme = ref('light')
const isRegister = ref(false)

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

const toggleTheme = () => {
  theme.value = theme.value === 'light' ? 'dark' : 'light'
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
  if (!username.value || !password.value || !role.value) {
    ElMessage.warning('请填写完整注册信息')
    return
  }

  try {
    await registerApi({
      username: username.value,
      password: password.value,
      role: role.value
    })

    ElMessage.success('注册成功，请登录')
    isRegister.value = false
  } catch (err) {
    ElMessage.error(
        err.response?.data?.message || '注册失败'
    )
  }
}
</script>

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
  grid-template-columns: 420px 380px;
  gap: 32px;
}

@media (max-width: 900px) {
  .card-grid {
    grid-template-columns: 1fr;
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
  /* 保留点击事件，仅禁止拖拽 */
}

/* =========================
   Flip Core
========================= */
.flip-wrapper {
  perspective: 1200px;
}

.flip-card {
  position: relative;
  width: 380px;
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
}

.brand-flip-card {
  position: relative;
  width: 420px;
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