import { createRouter, createWebHistory } from 'vue-router'

// 登录页
import Account from '@/views/Account.vue'
// 主布局
import MainLayout from '@/layout/MainLayout.vue'
// 主页面
import Dashboard from '@/views/Dashboard.vue'
import Search from "@/views/Search.vue";
import Graph from "@/views/Graph.vue"
import Upload from "@/views/Upload.vue";
import ReviewManage from "@/views/ReviewManage.vue";
import Audit from "@/views/Audit.vue";
import AccountManage from "@/views/AccountManage.vue";
import KnowledgeDetail from "@/views/KnowledgeDetail.vue";
import KnowledgeManage from "@/views/KnowledgeManage.vue";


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
                    path: '/app/search',
                    component: Search
                },
                {
                    path: '/app/graph',
                    component: Graph
                },
                {
                    path: '/app/upload',
                    component: Upload
                },
                {
                    path: '/app/audit',
                    component: Audit
                },
                {
                    path: '/app/knowledge-manage',
                    component: KnowledgeManage
                },
                {
                    path: '/app/review-manage',
                    component: ReviewManage
                },
                {
                    path: '/app/account-manage',
                    component: AccountManage
                },
                {
                    path: '/app/knowledge-detail/:id',
                    component: KnowledgeDetail
                },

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

    return true
})

export default router
