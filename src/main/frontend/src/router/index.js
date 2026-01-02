import { createRouter, createWebHistory } from 'vue-router'

// 登录页
import Account from '@/views/Account.vue'
// 主布局
import MainLayout from '@/layout/MainLayout.vue'
// 主页面
import Dashboard from '@/views/Dashboard.vue'
import Upload from "@/views/Upload.vue";
import Audit from "@/views/Audit.vue";

const router = createRouter({
    history: createWebHistory(),
    routes: [
        /**
         * 根路径
         * 未登录 → /login
         * 已登录 → /app
         */
        {
            path: '/',
            redirect: () => {
                const token = localStorage.getItem('token')
                return token ? '/app' : '/login'
            }
        },
        
        /**
         * 登录页
         */
        {
            path: '/login',
            component: Account
        },
        
        /**
         * 主系统容器
         */
        {
            path: '/app',
            component: MainLayout,
            meta: { requiresAuth: true },
            children: [
                {
                    path: '',
                    redirect: '/app/dashboard'
                },
                {
                    path: '/app/dashboard',
                    component: Dashboard
                },
                
                {
                    path: '/app/upload',
                    component: Upload
                },
                {
                    path: '/app/review',
                    component: Audit,
                    meta: { requiresAdmin: true }
                }
                
                // 后续功能页面全部加在这里
            ]
        },
        
        /**
         * 兜底路由（不存在路径）
         */
        {
            path: '/:pathMatch(.*)*',
            redirect: () => {
                const token = localStorage.getItem('token')
                return token ? '/app' : '/login'
            }
        }
    ]
})

/**
 * 全局路由守卫
 * 控制是否允许进入系统
 */
router.beforeEach((to) => {
    const token = localStorage.getItem('token')
    const isLogin = !!token
    
    // 未登录：只能访问 login
    if (!isLogin && to.path !== '/login') {
        return '/login'
    }
    
    // 已登录：不允许回 login
    if (isLogin && to.path === '/login') {
        return '/app'
    }
    
    // 检查是否需要管理员权限
    if (to.meta.requiresAdmin) {
        const role = localStorage.getItem('role')
        if (role !== 'manager' && role !== 'root') {
            // 非管理员用户跳转到上传页面
            return '/app/upload'
        }
    }
    
    return true
})

export default router
