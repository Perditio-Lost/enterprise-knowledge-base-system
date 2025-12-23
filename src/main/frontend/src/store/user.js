import { defineStore } from 'pinia'


export const useUserStore = defineStore('user', {
    state: () => ({
        token: '',
        role: '' // 'root' | 'manager' | 'user'
    }),
    actions: {
        login(token, role) {
            this.token = token
            this.role = role
            localStorage.setItem('token', token)
            localStorage.setItem('role', role)
        },
        loadFromStorage() {
            this.token = localStorage.getItem('token') || ''
            this.role = localStorage.getItem('role') || ''
        },
        logout() {
            this.token = ''
            this.role = ''
            localStorage.clear()
        }
    }
})