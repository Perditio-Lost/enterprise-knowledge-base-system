import { createRouter, createWebHistory } from 'vue-router'
import Account from '@/views/Account.vue'
import Dashboard from "@/views/Dashboard.vue";
import AiChatTest from '@/views/AiChatTest.vue'

export default createRouter({
    history: createWebHistory(),
    routes: [
        { path:'/', redirect:'/login' },
        { path:'/login', component: Account },
        { path:'/dashboard', component:Dashboard },
        { path:'/ai-chat-test', component: AiChatTest },
    ]
})
