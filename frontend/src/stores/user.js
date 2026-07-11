import { defineStore } from 'pinia'
import { authApi } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null')
  }),
  
  actions: {
    async login(username, password) {
      try {
        const res = await authApi.login({ username, password })
        if (res.code === 200 && res.data) {
          this.token = res.data.token
          this.userInfo = res.data
          localStorage.setItem('token', res.data.token)
          localStorage.setItem('userInfo', JSON.stringify(res.data))
          return { success: true, data: res.data }
        } else {
          return { success: false, message: res.message || '登录失败' }
        }
      } catch (error) {
        return { success: false, message: error.message || '网络错误' }
      }
    },
    
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  }
})
