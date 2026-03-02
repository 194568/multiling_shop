import request from '@/utils/request'

export const findByProductTypeId = (productTypeId) => {
  return request({
    url: '/Specification/findByProductTypeId',
    method: 'get',
    params: { productTypeId }
  })
}