import request from '@/utils/request'

export const getAddressListApi = () => {
  return request({ url: '/address/list', method: 'get' })
}

export const addAddressApi = (data) => {
  return request({ url: '/address/add', method: 'post', data })
}