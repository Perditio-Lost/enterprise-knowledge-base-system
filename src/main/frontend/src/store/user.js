import { defineStore } from 'pinia'


export const useUserStore = defineStore('user', {
    state: () => ({
        token: '',
        username: '',
        role: '', // 'root' | 'manager' | 'user'
        userId: null,
        email: '',
        avatarUrl: '',
        fullName: '',
        birthday: ''
    }),
    actions: {
        login(token, role, username, userId, email = '', avatarUrl = '', fullName = '', birthday = '') {
            this.token = token
            this.role = role
            this.username = username
            this.userId = userId
            this.email = email
            this.avatarUrl = avatarUrl
            this.fullName = fullName
            this.birthday = birthday
            localStorage.setItem('token', token)
            localStorage.setItem('role', role)
            localStorage.setItem('username', username)
            localStorage.setItem('userId', userId)
            localStorage.setItem('email', email)
            localStorage.setItem('avatarUrl', avatarUrl)
            localStorage.setItem('fullName', fullName)
            localStorage.setItem('birthday', birthday)
        },
        loadFromStorage() {
            this.token = localStorage.getItem('token') || ''
            this.role = localStorage.getItem('role') || ''
            this.username = localStorage.getItem('username') || ''
            this.userId = localStorage.getItem('userId') || null
            this.email = localStorage.getItem('email') || ''
            this.avatarUrl = localStorage.getItem('avatarUrl') || ''
            this.fullName = localStorage.getItem('fullName') || ''
            this.birthday = localStorage.getItem('birthday') || ''
        },
        logout() {
            this.token = ''
            this.role = ''
            this.username = ''
            this.userId = null
            this.email = ''
            this.avatarUrl = ''
            this.fullName = ''
            this.birthday = ''
            localStorage.clear()
        }
    }
})