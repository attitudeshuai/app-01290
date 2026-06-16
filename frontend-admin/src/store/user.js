import { defineStore } from 'pinia'
import { login as loginApi, getUserInfo, logout as logoutApi } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    permissions: JSON.parse(localStorage.getItem('permissions') || '[]')
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    roleId: (state) => state.user?.roleId,
    roleName: (state) => state.user?.roleName,
    username: (state) => state.user?.username,
    realName: (state) => state.user?.realName,
    // 检查是否有某个权限
    hasPermission: (state) => (permCode) => {
      return state.permissions.includes(permCode)
    },
    // 检查是否有任意一个权限
    hasAnyPermission: (state) => (permCodes) => {
      return permCodes.some(code => state.permissions.includes(code))
    }
  },

  actions: {
    // 登录
    async login(loginForm) {
      const res = await loginApi(loginForm)
      this.token = res.data.token
      this.user = res.data.user
      this.permissions = res.data.permissions || []
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('user', JSON.stringify(res.data.user))
      localStorage.setItem('permissions', JSON.stringify(res.data.permissions || []))
      return res
    },

    // 获取用户信息
    async fetchUserInfo() {
      const res = await getUserInfo()
      this.user = res.data
      localStorage.setItem('user', JSON.stringify(res.data))
      return res
    },

    // 退出登录
    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // ignore
      }
      this.token = ''
      this.user = null
      this.permissions = []
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      localStorage.removeItem('permissions')
      router.push('/login')
    },

    // 根据角色获取首页路由
    getHomeRoute() {
      const roleId = this.user?.roleId
      switch (roleId) {
        case 1: return '/admin'
        case 2: return '/supervisor'
        case 3: return '/teacher'
        case 4: return '/student'
        default: return '/login'
      }
    }
  }
})
