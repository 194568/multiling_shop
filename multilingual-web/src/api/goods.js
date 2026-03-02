import request from '@/utils/request'

// 获取商品列表 (你后端对应的可能是分页查询或者条件查询接口)
// 请把 '/goods/list' 换成你后端真实的查询接口路径！
export const getGoodsList = (params) => {
  return request({
    url: '/goods/getGoodsPage', 
    method: 'get',
    params
  })
}