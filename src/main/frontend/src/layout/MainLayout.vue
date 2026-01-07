<template>
  <div class="layout-root" ref="layoutRootRef">
    <header class="layout-header glass-panel">
      <div class="header-left">
        <div class="mobile-only nav-btn-wrapper">
          <button class="hamburger" @click="menuDrawerVisible = true" aria-label="Toggle menu">
            <span></span>
            <span></span>
            <span></span>
          </button>
        </div>

        <div class="logo-group">
          <el-icon :size="50" class="logo-icon desktop-only"><img src="../assets/logo.png" alt="logo"/></el-icon>
          <h3 class="logo-text desktop-only">KBS</h3>
        </div>
      </div>

      <div class="header-center">
        <span class="info-text datetime">{{ dateTime }}</span>
        <span class="info-text weather desktop-only">{{ weather }}</span>
      </div>

      <div class="header-right">
        <button class="icon-btn" @click="toggleDark($event)">
          <el-icon :size="18">
            <component :is="isDark ? Moon : Sunny" />
          </el-icon>
        </button>
        <div class="user-trigger" @click="drawerVisible = true">
          <el-avatar :size="32" :src="avatarUrl" class="user-avatar" />
        </div>
      </div>
    </header>

    <div class="layout-body">
      <aside class="layout-aside glass-panel desktop-only">
        <el-menu
            router
            class="custom-menu"
            :default-active="$route.path"
        >
          <el-menu-item index="/app/dashboard">
            <el-icon><Odometer /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="/app/search">
            <el-icon><Search /></el-icon>
            <span>全文检索</span>
          </el-menu-item>
          <el-menu-item index="/app/graph">
            <el-icon><Share /></el-icon>
            <span>知识图谱</span>
          </el-menu-item>
          <el-menu-item index="/app/upload">
            <el-icon><UploadFilled /></el-icon>
            <span>上传贡献</span>
          </el-menu-item>
          <!-- TODO: 只有管理员和超管才能看到知识审核菜单 -->
          <el-menu-item index="/app/audit">
            <el-icon><Stamp /></el-icon>
            <span>知识审核</span>
          </el-menu-item>
          <!-- TODO: 只有管理员和超管才能看到评论后台菜单 -->
          <el-menu-item index="/app/review-manage">
            <el-icon><ChatDotRound /></el-icon>
            <span>评论后台</span>
          </el-menu-item>
          <!-- TODO: 只有超管才能看到账号管理菜单 -->
          <el-menu-item index="/app/account-manage">
            <el-icon><User /></el-icon>
            <span>账号管理</span>
          </el-menu-item>
        </el-menu>
      </aside>

      <main class="layout-main glass-panel">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>

    <el-drawer
        v-model="menuDrawerVisible"
        direction="ltr"
        size="260px"
        :with-header="false"
        class="glass-drawer"
    >
      <div class="drawer-container">
        <div class="logo-group">
          <el-icon :size="50" class="logo-icon"><img src="../assets/logo.png" alt="logo"/></el-icon>
          <h3 class="drawer-title">Knowledge Base</h3>
        </div>
        <el-menu
            router
            class="custom-menu"
            :default-active="$route.path"
            @select="menuDrawerVisible = false"
        >
          <el-menu-item index="/app/dashboard"><el-icon><Odometer /></el-icon>仪表盘</el-menu-item>
          <el-menu-item index="/app/search"><el-icon><Search /></el-icon>全文检索</el-menu-item>
          <el-menu-item index="/app/graph"><el-icon><Share /></el-icon>知识图谱</el-menu-item>
          <el-menu-item index="/app/upload"><el-icon><UploadFilled /></el-icon>上传贡献</el-menu-item>
          <!-- TODO: 移动端菜单也根据角色显示 -->
          <el-menu-item index="/app/audit"><el-icon><Stamp /></el-icon>知识审核</el-menu-item>
          <el-menu-item index="/app/review-manage"><el-icon><ChatDotRound /></el-icon>评论后台</el-menu-item>
          <el-menu-item index="/app/account-manage"><el-icon><User /></el-icon>账号管理</el-menu-item>
        </el-menu>
      </div>
    </el-drawer>

    <el-drawer
        v-model="drawerVisible"
        direction="rtl"
        size="300px"
        :with-header="false"
        class="glass-drawer"
    >
      <div class="drawer-container user-drawer-content">
        <div class="user-info-section">
          <el-avatar :size="72" :src="avatarUrl" class="large-avatar" />
          <h3 class="user-name">{{ fullName }}</h3>
          <p class="user-email">{{ userEmail }}</p>
        </div>

        <div class="drawer-actions">
          <el-button class="action-btn" plain :icon="User" @click="showProfileDialog">个人资料</el-button>
          <el-button class="action-btn" plain :icon="Star">知识收藏</el-button>
          <el-button class="action-btn" plain :icon="Clock">历史记录</el-button>
          <div class="drawer-footer">
            <el-button class="action-btn danger-btn" plain icon="SwitchButton" @click="handleLogout">退出登录</el-button>
          </div>
        </div>
      </div>
    </el-drawer>

    <!-- 个人资料对话框 -->
    <el-dialog
        v-model="profileDialogVisible"
        title="个人资料"
        width="500px"
        :close-on-click-modal="false"
    >
      <el-form :model="profileForm" label-width="80px" v-loading="profileLoading">
        <el-form-item label="用户名">
          <el-input v-model="profileForm.username" :disabled="!isEditing || isRootUser">
            <template #append v-if="isRootUser">
              <span style="color: var(--text-sub); font-size: 12px;">不可修改</span>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-input v-model="profileForm.role" disabled>
            <template #append>
              <span style="color: var(--text-sub); font-size: 12px;">不可修改</span>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="profileForm.email" disabled>
            <template #append>
              <span style="color: var(--text-sub); font-size: 12px;">不可修改</span>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="profileForm.fullName" placeholder="请输入姓名" :disabled="!isEditing" />
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker
              v-model="profileForm.birthday"
              type="date"
              placeholder="选择日期"
              style="width: 100%"
              :disabled="!isEditing"
          />
        </el-form-item>
        <el-form-item label="头像 URL">
          <el-input v-model="profileForm.avatarUrl" placeholder="请输入头像URL" :disabled="!isEditing" />
        </el-form-item>
        <el-form-item label="注册时间">
          <el-input v-model="profileForm.createdAt" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="profileDialogVisible = false">取消</el-button>
          <el-button type="warning" @click="showPasswordDialog" :icon="Lock">修改密码</el-button>
          <el-button v-if="!isEditing" type="primary" @click="isEditing = true">编辑</el-button>
          <el-button v-else type="success" @click="saveProfile" :loading="profileLoading">保存</el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog
        v-model="passwordDialogVisible"
        title="修改密码"
        width="450px"
        :close-on-click-modal="false"
    >
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入旧密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="passwordDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="changePassword" :loading="passwordLoading">确认修改</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { useDark, useToggle } from '@vueuse/core'
import { ref, onMounted, watch, computed, nextTick } from 'vue'
import { useUserStore } from '@/store/user'
import { useRouter } from 'vue-router'
import {
  Sunny, Moon,ChatDotRound,
  Odometer, Search, Share, UploadFilled, Stamp, User,
  Star, Clock, Lock
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

import { getWeather, getCity } from '@/api/weather'

const isDark = useDark()
const userStore = useUserStore()
const router = useRouter()
const layoutRootRef = ref(null)

const drawerVisible = ref(false)
const menuDrawerVisible = ref(false)
const dateTime = ref('')
const weather = ref('')

// 个人资料对话框
const profileDialogVisible = ref(false)
const profileLoading = ref(false)
const isEditing = ref(false)
const profileForm = ref({
  username: '',
  role: '',
  email: '',
  fullName: '',
  birthday: null,
  avatarUrl: '',
  createdAt: ''
})

// 修改密码对话框
const passwordDialogVisible = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref(null)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次密码输入不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 从 store 中获取用户信息
const username = computed(() => userStore.username)

const role = computed(() => userStore.role)
const fullName = computed(() => userStore.fullName)
const userEmail = computed(() => userStore.email)
const avatarUrl = computed(() => userStore.avatarUrl)

// 计算是否为root用户
const isRootUser = computed(() => {
  return role.value === 'root'
})

// 显示个人资料对话框
const showProfileDialog = async () => {
  profileDialogVisible.value = true
  profileLoading.value = true
  isEditing.value = false
  
  try {
    const response = await request.get('/account/profile')
    if (response.code === 200) {
      const data = response.data
      profileForm.value = {
        username: data.username || '',
        role: data.role || '',
        email: data.email || '',
        fullName: data.fullName || '',
        birthday: data.birthday || null,
        avatarUrl: data.avatarUrl || '',
        createdAt: data.createdAt ? new Date(data.createdAt).toLocaleString() : ''
      }
    } else {
      ElMessage.error('获取个人信息失败')
    }
  } catch (error) {
    console.error('获取Profile失败:', error)
    ElMessage.error('获取个人信息失败')
  } finally {
    profileLoading.value = false
  }
}

// 保存个人资料
const saveProfile = async () => {
  profileLoading.value = true
  
  try {
    const response = await request.post('/account/profile/update', {
      username: profileForm.value.username,
      fullName: profileForm.value.fullName,
      birthday: profileForm.value.birthday,
      avatarUrl: profileForm.value.avatarUrl
    })
    
    if (response.code === 200) {
      ElMessage.success('更新成功')
      isEditing.value = false
      
      // 更新store中的用户信息
      if (profileForm.value.username) {
        userStore.username = profileForm.value.username
      }
      if (profileForm.value.fullName) {
        userStore.fullName = profileForm.value.fullName
      }
      if (profileForm.value.avatarUrl) {
        userStore.avatarUrl = profileForm.value.avatarUrl
      }
      
      // 如果修改了用户名，需要重新登录
      if (profileForm.value.username !== username.value) {
        ElMessage.warning('用户名已修改，请重新登录')
        setTimeout(() => {
          handleLogout()
        }, 2000)
      }
    } else {
      ElMessage.error(response.message || '更新失败')
    }
  } catch (error) {
    console.error('更新Profile失败:', error)
    ElMessage.error('更新失败')
  } finally {
    profileLoading.value = false
  }
}

// 显示修改密码对话框
const showPasswordDialog = () => {
  passwordDialogVisible.value = true
  profileDialogVisible.value = false
  passwordForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
}

// 修改密码
const changePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    passwordLoading.value = true
    
    try {
      const response = await request.post('/account/update-password', {
        username: username.value,
        oldPassword: passwordForm.value.oldPassword,
        newPassword: passwordForm.value.newPassword
      })
      
      if (response.code === 200) {
        ElMessage.success('密码修改成功，请重新登录')
        passwordDialogVisible.value = false
        
        // 延迟登出
        setTimeout(() => {
          handleLogout()
        }, 1500)
      } else {
        ElMessage.error(response.message || '修改失败')
      }
    } catch (error) {
      console.error('修改密码失败:', error)
      ElMessage.error('修改密码失败')
    } finally {
      passwordLoading.value = false
    }
  })
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

// 主题切换（带圆形扩散动画）
const toggleDark = async (event: MouseEvent) => {
  const x = event.clientX
  const y = event.clientY
  
  // 计算需要覆盖整个屏幕的圆形半径
  const endRadius = Math.hypot(
    Math.max(x, window.innerWidth - x),
    Math.max(y, window.innerHeight - y)
  ) * 1.5

  const oldTheme = isDark.value
  const newTheme = !oldTheme
  
  if (!layoutRootRef.value) {
    isDark.value = newTheme
    return
  }
  
  // 第一步：创建旧主题的页面快照作为遮罩层
  const oldThemeSnapshot = document.createElement('div')
  oldThemeSnapshot.innerHTML = layoutRootRef.value.outerHTML
  
  // 应用旧主题的样式
  const oldBg = oldTheme ? '#111827' : '#f3f4f6'
  const oldTextColor = oldTheme ? '#f9fafb' : '#1f2937'
  const oldGlassBg = oldTheme ? 'rgba(31, 41, 55, 0.7)' : 'rgba(255, 255, 255, 0.75)'
  const oldGlassBorder = oldTheme ? 'rgba(255, 255, 255, 0.08)' : 'rgba(255, 255, 255, 0.6)'
  
  oldThemeSnapshot.style.cssText = `
    position: fixed;
    top: 0;
    left: 0;
    width: 100vw;
    height: 100vh;
    z-index: 9998;
    pointer-events: none;
    background-color: ${oldBg};
    color: ${oldTextColor};
    --bg-color: ${oldBg};
    --text-main: ${oldTextColor};
    --glass-bg: ${oldGlassBg};
    --glass-border: ${oldGlassBorder};
  `
  
  // 将所有子元素的样式也应用上
  const oldGlassElements = oldThemeSnapshot.querySelectorAll('.glass-panel')
  oldGlassElements.forEach((el: any) => {
    el.style.background = oldGlassBg
    el.style.borderColor = oldGlassBorder
  })
  
  document.body.appendChild(oldThemeSnapshot)
  
  // 第二步：切换主题（底下的页面变成新主题）
  isDark.value = newTheme
  
  // 等待DOM更新
  await nextTick()
  
  // 第三步：创建新主题的页面快照
  const newThemeSnapshot = document.createElement('div')
  newThemeSnapshot.innerHTML = layoutRootRef.value.outerHTML
  
  // 应用新主题的样式
  const newBg = newTheme ? '#111827' : '#f3f4f6'
  const newTextColor = newTheme ? '#f9fafb' : '#1f2937'
  const newGlassBg = newTheme ? 'rgba(31, 41, 55, 0.7)' : 'rgba(255, 255, 255, 0.75)'
  const newGlassBorder = newTheme ? 'rgba(255, 255, 255, 0.08)' : 'rgba(255, 255, 255, 0.6)'
  
  newThemeSnapshot.style.cssText = `
    position: fixed;
    top: 0;
    left: 0;
    width: 100vw;
    height: 100vh;
    z-index: 9999;
    pointer-events: none;
    background-color: ${newBg};
    color: ${newTextColor};
    --bg-color: ${newBg};
    --text-main: ${newTextColor};
    --glass-bg: ${newGlassBg};
    --glass-border: ${newGlassBorder};
    clip-path: circle(0px at ${x}px ${y}px);
  `
  
  // 将所有子元素的样式也应用上
  const newGlassElements = newThemeSnapshot.querySelectorAll('.glass-panel')
  newGlassElements.forEach((el: any) => {
    el.style.background = newGlassBg
    el.style.borderColor = newGlassBorder
  })
  
  document.body.appendChild(newThemeSnapshot)
  
  // 强制重绘
  newThemeSnapshot.offsetHeight
  
  // 添加过渡动画
  newThemeSnapshot.style.transition = 'clip-path 0.8s cubic-bezier(0.4, 0, 0.2, 1)'
  
  // 触发圆形扩散动画（从小到大）
  requestAnimationFrame(() => {
    newThemeSnapshot.style.clipPath = `circle(${endRadius}px at ${x}px ${y}px)`
  })
  
  // 动画结束后清理（不要立即清理，让每个动画独立完成）
  setTimeout(() => {
    if (oldThemeSnapshot.parentNode) {
      document.body.removeChild(oldThemeSnapshot)
    }
    if (newThemeSnapshot.parentNode) {
      document.body.removeChild(newThemeSnapshot)
    }
  }, 850)
}

watch(isDark, (dark) => {
  document.documentElement.classList.toggle('dark', dark)
}, { immediate: true })

onMounted(() => {
  // 从本地存储加载用户信息
  userStore.loadFromStorage()
  
  const updateTime = () => {
    const now = new Date()
    dateTime.value = now.toLocaleDateString() + ' ' + now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  }
  updateTime()
  setInterval(updateTime, 1000)
  if (!navigator.geolocation) {
    weather.value = ''
    return
  }
  navigator.geolocation.getCurrentPosition(
      async position => {
        const { latitude, longitude } = position.coords
        try {
          // 获取天气数据
          const res = await getWeather(latitude, longitude)
          // 获取城市数据
          const city = await getCity(latitude, longitude)
          
          // 和风天气 API 返回格式: 
          // 天气: { now: { text: '晴', temp: '25' } }
          // 城市: { location: [{ name: '北京', ... }] }
          if (res.now) {
            if (city.location && city.location.length > 0) {
              weather.value = `${city.location[0].name} ${res.now.temp}°C ${res.now.text}`
            } else {
              weather.value = `${res.now.temp}°C ${res.now.text}`
            }
          } else {
            weather.value = ''
          }
        } catch (e) {
          console.error('获取天气失败:', e)
          weather.value = ''
        }
      },
      () => {
        weather.value = ''
      }
  )
})
</script>

<style>
/* 引入霞鹜文楷 */
@import url('https://cdn.jsdelivr.net/npm/lxgw-wenkai-webfont@1.1.0/style.css');

:root {
  /* 字体策略：
     英文/数字使用 system-ui (Inter, Segoe UI 等) -> 清晰、几何感强
     中文使用 LXGW WenKai -> 人文感、书写感
  */
  --font-stack: system-ui, -apple-system, BlinkMacSystemFont, Roboto, sans-serif, 'LXGW WenKai';

  /* 配色：#2563EB (Royal Blue) */
  --primary: #2563eb;

  /* 背景色：沉稳的纯色 */
  --bg-color: #f3f4f6;
  --text-main: #1f2937;
  --text-sub: #6b7280;

  /* 液态玻璃变量 (Light) */
  --glass-bg: rgba(255, 255, 255, 0.75);
  --glass-border: rgba(255, 255, 255, 0.6);
  --glass-shadow: 0 0 5px rgba(0, 0, 0, 0.1);
  --glass-blur: 12px;
}

html.dark {
  --bg-color: #111827; /* 深灰，接近黑但不是纯黑，更护眼沉稳 */
  --text-main: #f9fafb;
  --text-sub: #9ca3af;

  /* 液态玻璃变量 (Dark) */
  --glass-bg: rgba(31, 41, 55, 0.7);
  --glass-border: rgba(255, 255, 255, 0.08);
  --glass-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.2);
}

body {
  margin: 0;
  font-family: var(--font-stack),serif;
  background-color: var(--bg-color);
  color: var(--text-main);
  overflow: hidden;
}

/* 覆盖 Element UI Drawer 默认背景 */
.el-drawer__body {
  padding: 0 !important;
  background: transparent !important;
}
</style>

<style scoped>
/* ========================
   1. 布局骨架 (Flex Column)
======================== */
.layout-root {
  height: 100vh;
  width: 100vw;
  display: flex;
  flex-direction: column;
  padding: 16px;
  box-sizing: border-box;
  gap: 16px; /* Header 与 Body 的间距 */
}

/* ========================
   2. 通用玻璃面板 (Glass Panel)
======================== */
.glass-panel {
  background: var(--glass-bg);
  backdrop-filter: blur(var(--glass-blur));
  -webkit-backdrop-filter: blur(var(--glass-blur));
  border: 1px solid var(--glass-border);
  box-shadow: var(--glass-shadow);
  border-radius: 16px; /* 统一圆角 */
  transition: all 0.3s ease;
}

/* ========================
   3. Header (顶部栏)
======================== */
.layout-header {
  height: 60px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 1rem;
}

/* Header Left */
.header-left {
  display: flex;
  align-items: center;
  height: 100%; /* 确保高度填满以便对齐 */
}

.logo-group {
  display: flex;
  align-items: center; /* 垂直居中核心代码 */
  color: var(--primary);
}

.logo-icon {
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-icon img {
  display: inline;
  height: 100%
}

.logo-text {
  font-family: 'LXGW WenKai', sans-serif;
  font-weight: 700;
  font-size: 20px;
  /* 视觉微调：有时候文字基线偏低，可微调 line-height 或 padding */
  padding-bottom: 2px;
}

/* Header Center */
.header-center {
  display: flex;
  align-items: center;
  gap: 16px;
  font-family: 'LXGW WenKai', sans-serif;
  font-feature-settings: "tnum"; /* 等宽数字 */
  margin: 0 auto;
}

.info-text {
  font-size: 1rem;
  font-weight: 500;
  color: var(--text-sub);
}

.info-divider {
  color: var(--glass-border);
}

/* Header Right */
.header-right {
  display: flex;
  align-items: center;
  height: 100%;
}

.icon-btn {
  background: transparent;
  border: none;
  cursor: pointer;
  color: var(--text-sub);
  padding: 8px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.icon-btn:hover {
  background: rgba(0,0,0,0.05);
  color: var(--primary);
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}

.user-trigger:hover {
  background: rgba(0,0,0,0.05);
}

.nickname {
  font-size: 14px;
  font-weight: 600;
  font-family: var(--font-stack),serif;
}

.user-avatar {
  border: 2px solid rgba(255,255,255,0.5);
}

/* ========================
   4. Body 布局 (Aside + Main)
======================== */
.layout-body {
  flex: 1; /* 占据剩余所有空间 */
  display: flex;
  gap: 16px; /* 侧边栏与主内容的间距 */
  min-height: 0; /* 防止 Flex 子元素溢出 */
}

/* Aside */
.layout-aside {
  width: 220px;
  display: flex;
  flex-direction: column;
  padding: 12px;
}

/* Menu Styles */
.custom-menu {
  border: none !important;
  background: transparent !important;
}

.custom-menu :deep(.el-menu-item) {
  height: 48px;
  line-height: 48px;
  margin-bottom: 4px;
  border-radius: 8px;
  color: var(--text-sub);
  font-family: 'LXGW WenKai', sans-serif;
  font-weight: 600;
  padding: 1rem;
}

.custom-menu :deep(.el-menu-item:hover) {
  background: rgba(37, 99, 235, 0.08); /* primary color fade */
  color: var(--primary);
}

.custom-menu :deep(.el-menu-item.is-active) {
  background: var(--primary);
  color: white;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
}

/* Main Content */
.layout-main {
  flex: 1; /* 宽度撑满剩余 */
  height: 100%; /* 高度撑满父容器 */
  padding: 20px;
  box-sizing: border-box;
  overflow-y: auto;
  position: relative;
  /* 卡片即使没内容也会显示背景，与 Aside/Header 对齐 */
}

/* ========================
   5. Drawer (抽屉样式)
======================== */
.glass-drawer :deep(.el-drawer) {
  background: var(--glass-bg) !important;
  backdrop-filter: blur(20px);
  border-left: 1px solid var(--glass-border);
}

.drawer-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 24px;
}

.user-info-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32px;
  margin-top: 20px;
}

.large-avatar {
  border: 4px solid rgba(255,255,255,0.3);
  box-shadow: 0 8px 16px rgba(0,0,0,0.1);
  margin-bottom: 16px;
}

.user-name {
  margin: 0 0 4px;
  font-size: 20px;
  font-family: var(--font-stack),serif;
}

.user-email {
  margin: 0;
  font-size: 13px;
  color: var(--text-sub);
  font-family: system-ui;
}

/* 按钮对其核心代码 */
.drawer-actions {
  display: flex;
  flex-direction: column; /* 垂直排列 */
  gap: 12px; /* 间距一致 */
  width: 100%;
}

.action-btn {
  width: 100%; /* 强制占满宽度 */
  justify-content: center; /* 文字居中对齐 */
  height: 44px;
  border-radius: 10px;
  font-family: 'LXGW WenKai', sans-serif;
  font-size: 15px;
  margin: 0 auto;
  transition: all 0.3s ease;
}

.action-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 底部按钮 */
.drawer-footer {
  margin-top: auto;
  width: 100%;
}

.danger-btn {
  color: #ef4444;
  border-color: rgba(239, 68, 68, 0.2);
  background: rgba(239, 68, 68, 0.05);
}
.danger-btn:hover {
  background: rgba(239, 68, 68, 0.1);
  border-color: #ef4444;
  color: #ef4444;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.2);
}

/* ========================
   6. 响应式
======================== */
.mobile-only { display: none; }

@media (max-width: 768px) {
  .desktop-only { display: none !important; }
  .mobile-only { display: flex; }

  .layout-body {
    flex-direction: column;
  }

  .layout-header {
    padding: 0 16px;
  }

  .nav-btn-wrapper {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 8px;
    margin-right: 12px;
    cursor: pointer;
    border-radius: 8px;
    transition: background 0.3s ease;
  }

  .nav-btn-wrapper:hover {
    background: rgba(37, 99, 235, 0.08);
  }

  .nav-btn-wrapper:active {
    background: rgba(37, 99, 235, 0.15);
  }
}

/* 路由动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.hamburger {
  width: 24px;
  height: 20px;
  padding: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  background: transparent;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;

  /* 点击体验优化 */
  -webkit-tap-highlight-color: transparent;
}

.hamburger span {
  display: block;
  height: 4px;
  width: 100%;
  background-color: var(--primary);
  border-radius: 2px;
  transition: all 0.3s ease;
}

/* Hover 效果 */
.hamburger:hover span {
  background-color: var(--text-main);
}
</style>