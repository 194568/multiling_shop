import request from '@/utils/request'

/**
 * 获取商品分类树 (3级结构)
 */
export const getProductTypeTreeApi = () => {
  return request({
    url: '/productType/findAll', 
    method: 'get'
  })
}