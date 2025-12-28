import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import FileUpload from '../views/KnowledgeUpload.vue'  // 保持引用原文件名，但组件内部已更新

const routes = [
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: Dashboard
  },
  {
    path: '/file-upload',
    name: 'FileUpload',
    component: FileUpload
  },
  {
    path: '/login',
    name: 'Login',
    // 动态导入登录组件
    component: () => import('../views/Account.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router