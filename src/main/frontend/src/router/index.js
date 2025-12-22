import { createRouter, createWebHistory } from 'vue-router'
import Account from '@/views/Account.vue'
import Dashboard from "@/views/Dashboard.vue";

export default createRouter({
    history: createWebHistory(),
    routes: [
        { path:'/', redirect:'/login' },
        { path:'/login', component: Account },
        { path:'/dashboard', component:Dashboard },
    ]
})
