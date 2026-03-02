import request from '@/utils/request'

// 注册接口
export const registerApi = (data) => {
  return request({ url: '/user/register', method: 'post', data })
}