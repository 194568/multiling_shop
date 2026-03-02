import request from '@/utils/request'

/**
 * 1. 加入购物车
 * @param {Object} data 包含 goodId, goodsName, price, headerPic, num, specInfo
 */
export const addToCartApi = (data) => {
  return request({
    url: '/cart/addCart',
    method: 'post',
    data
  })
}

/**
 * 2. 获取我的购物车列表
 */
export const getCartListApi = () => {
  return request({
    url: '/cart/listCart',
    method: 'get'
  })
}

/**
 * 3. 修改购物车商品数量
 * @param {Number} id 购物车记录的专属主键 id
 * @param {Number} num 修改后的购买数量
 */
export const updateCartNumApi = (id, num) => {
  return request({
    url: '/cart/updateNumCart',
    method: 'post',
    params: { id, num }
  })
}

/**
 * 4. 删除购物车商品
 * @param {Number} id 购物车记录的专属主键 id
 */
export const deleteCartItemApi = (id) => {
  return request({
    url: '/cart/deleteCart',
    method: 'delete',
    params: { id }
  })
}