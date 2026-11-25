import { defineStore } from 'pinia'

/**
 * 用户状态管理（Pinia Store）
 * 管理用户登录令牌、用户信息、菜单权限等全局状态
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    // 登录令牌，优先从 localStorage 恢复
    token: localStorage.getItem('token') || '',
    // 用户基本信息
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    // 用户菜单权限列表
    menus: JSON.parse(localStorage.getItem('menus') || '[]')
  }),

  getters: {
    /** 是否已登录 */
    isLoggedIn: (state) => !!state.token,
    /** 当前用户角色标识 */
    roleKey: (state) => state.userInfo?.roleKey || '',
    /** 用户头像地址 */
    avatar: (state) => state.userInfo?.avatar || ''
  },

  actions: {
    /** 保存登录令牌 */
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },

    /** 保存用户信息 */
    setUserInfo(info) {
      this.userInfo = info
      localStorage.setItem('userInfo', JSON.stringify(info))
    },

    /** 保存菜单权限 */
    setMenus(menus) {
      this.menus = menus
      localStorage.setItem('menus', JSON.stringify(menus))
    },

    /** 退出登录，清除所有状态 */
    logout() {
      this.token = ''
      this.userInfo = null
      this.menus = []
      localStorage.clear()
    },

    /** 更新头像地址 */
    updateAvatar(avatar) {
      if (this.userInfo) {
        this.userInfo.avatar = avatar
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      }
    }
  }
})
