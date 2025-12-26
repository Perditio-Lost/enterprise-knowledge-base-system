import { defineStore } from 'pinia'


export const useUserStore = defineStore('user', {
    state: () => ({
        token: '',
        username: '',
        role: '', // 'root' | 'manager' | 'user'
        userId: null
    }),
    actions: {
        login(token, role, username, userId) {
            this.token = token
            this.role = role
            this.username = username
            this.userId = userId
            localStorage.setItem('token', token)
            localStorage.setItem('role', role)
            localStorage.setItem('username', username)
            localStorage.setItem('userId', userId)
        },
        loadFromStorage() {
            this.token = localStorage.getItem('token') || ''
            this.role = localStorage.getItem('role') || ''
            this.username = localStorage.getItem('username') || ''
            this.userId = localStorage.getItem('userId') || null
        },
        logout() {
            this.token = ''
            this.role = ''
            this.username = ''
            this.userId = null
            localStorage.clear()
        }
    }
})