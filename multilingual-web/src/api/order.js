import request from '@/utils/request'

/**
 * 提交订单
 * @param {Object} data 
 */
export const submitOrderApi = (data) => {
  return request({
    url: '/order/submit',
    method: 'post',
    data
  })
}
/**
 * 获取我的订单列表
 */
export const getOrderListApi = () => {
  return request({
    url: '/order/listOrder',
    method: 'get'
  })
}

/**
 * 获取订单详情
 * @param {string} orderId 
 */
export const getOrderDetailApi = (orderId) => {
  return request({
    url: '/order/orderDetail',
    method: 'get',
    params: {
      orderId
    }
  })
}