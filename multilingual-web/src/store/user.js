import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 🌟 1. 定义状态 (State)
  // 初始化时优先从 localStorage 读取，如果没有则为空
  const token = ref(localStorage.getItem('satoken') || '')
  
  // 初始化用户信息，如果没有则为空对象
  // ⚠️ 修复：增加 try-catch 防止 JSON.parse 解析非法字符串报错
  const userInfo = ref({})
  try {
    const savedInfo = localStorage.getItem('userInfo')
    if (savedInfo) {
      userInfo.value = JSON.parse(savedInfo)
    }
  } catch (e) {
    console.error('解析用户信息失败', e)
    localStorage.removeItem('userInfo')
  }

  const cartTotal = ref(0)

  // 🌟 2. 派生状态 (Getters)
  // ⚠️ 修复：增加对 token 有效性的判断，不仅仅是非空
  const isLogin = computed(() => {
    return !!token.value && token.value !== 'undefined' && token.value !== 'null'
  })

  // 🌟 3. 动作 (Actions)
  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('satoken', newToken)
  }

  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const setCartTotal = (total) => {
    cartTotal.value = total
  }

  // 彻底清理状态（退出登录用）
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    cartTotal.value = 0
    localStorage.removeItem('satoken')
    localStorage.removeItem('userInfo')
    // 可选：清除购物车相关的其他本地存储
    sessionStorage.removeItem('checkout_ids')
  }

  return { 
    token, userInfo, cartTotal, isLogin, 
    setToken, setUserInfo, setCartTotal, logout 
  }
})