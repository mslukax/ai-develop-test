import { defineStore } from 'pinia'
import { login as loginApi, getUserInfo, logout as logoutApi } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
    permissions: []
  }),
  getters: {
    isLoggedIn: state => !!state.token,
    username: state => state.userInfo.nickname || state.userInfo.username || ''
  },
  actions: {
    async login(loginData) {
      const res = await loginApi(loginData)
      this.token = res.data.token
      this.permissions = res.data.permissions || []
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      return res.data
    },
    async fetchUserInfo() {
      try {
        const res = await getUserInfo()
        this.userInfo = res.data
        this.permissions = res.data.permissions || []
        localStorage.setItem('userInfo', JSON.stringify(res.data))
      } catch { /* ignore */ }
    },
    async logout() {
      try { await logoutApi() } catch { /* ignore */ }
      this.token = ''
      this.userInfo = {}
      this.permissions = []
      localStorage.clear()
    }
  }
})
