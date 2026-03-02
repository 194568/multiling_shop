import request from '@/utils/request'

// 登录
export const loginApi = (data) => {
  return request.post('/auth/login', data , {
    headers: {
      'Content-Type': 'application/json'  
    }
  })
}

// 注册
export const registerApi = (data) => {
  return request.post('/api/auth/register', data)
}

// 获取用户信息
export const getUserInfoApi = () => {
  return request.get('/auth/adminInfo')
}

// 退出登录
export const logoutApi = () => {
  return request.post('/auth/logout')
}