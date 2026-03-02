import { defineStore } from 'pinia'
import { ref } from 'vue'
import { loginApi, logoutApi, getUserInfoApi } from '@/api/login'
import router from '@/router'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const token = ref(localStorage.getItem('satoken') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo')) || null)
  const isAuthenticated = ref(!!localStorage.getItem('satoken'))

  // 登录
  const login = async (username, password, rememberMe = false) => {
    try {
      const response = await loginApi({ username, password, rememberMe })
      
      // 保存 token
      token.value = response.token
      localStorage.setItem('satoken', response.token)
      isAuthenticated.value = true
      
      // 获取用户信息
      await getUserInfo()
      
      // 跳转到首页
      router.push('/')
      return Promise.resolve(response)
    } catch (error) {
      return Promise.reject(error)
    }
  }

  // 获取用户信息
  const getUserInfo = async () => {
    try {
      const data = await getUserInfoApi()
      userInfo.value = data
      localStorage.setItem('userInfo', JSON.stringify(data))
      return Promise.resolve(data)
    } catch (error) {
      return Promise.reject(error)
    }
  }

  // 退出登录
  const logout = async () => {
    try {
      await logoutApi()
    } catch (error) {
      console.error('退出登录失败:', error)
    } finally {
      // 清除本地存储
      token.value = ''
      userInfo.value = null
      isAuthenticated.value = false
      localStorage.removeItem('satoken')
      localStorage.removeItem('userInfo')
      
      // 跳转到登录页
      router.push('/login')
    }
  }

  // 初始化时加载用户信息
  const initAuth = async () => {
    if (token.value) {
      try {
        await getUserInfo()
      } catch (error) {
        logout()
      }
    }
  }

  return {
    token,
    userInfo,
    isAuthenticated,
    login,
    logout,
    getUserInfo,
    initAuth
  }
})