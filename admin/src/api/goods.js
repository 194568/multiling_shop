import request from '@/utils/request'

// 获取商品分页列表
export const getProductList = (params) => {
  return request({
    url: '/goods/getGoodsPage', 
    method: 'get',
    params
  })
}

// 获取商品详情（包含图片）
export const getGoodsById = (id) => {
  return request({
    url: '/goods/getGoodsDetail', 
    method: 'get',
    params: { id }
  })
}

// 新增商品
export const addProduct = (data) => {
  return request({
    url: '/goods/addGoods', 
    method: 'post',
    data
  })
}

// 修改商品
export const updateProduct = (data) => {
  return request({
    url: '/goods/updateGoods', 
    method: 'post',
    data
  })
}

// 删除商品
export const deleteProduct = (id) => {
  return request({
    url: '/goods/deleteGoods', 
    method: 'delete',
    params: { id }
  })
}

// 上架/下架商品
export const updateProductStatus = (id, isMarketable) => {
  return request({
    url: '/goods/updateGoodsMarketable',
    method: 'post',
    params: { id, isMarketable }
  })
}
