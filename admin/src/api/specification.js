import request from '@/utils/request'

export const getSpecificationList = (params) => {
  return request({
    url: '/Specification/findAll', 
    method: 'get',
    params
  })
}

export const addSpecification = (data) => {
  return request({
    url: '/Specification/addSpecification', 
    method: 'post',
    data
  })
}

export const updateSpecification = (data) => {
  return request({
    url: '/Specification/updateSpecification', 
    method: 'post',
    data
  })
}

export const deleteSpecification = (id) => {
  return request({
    url: '/Specification/deleteSpecification', 
    method: 'delete',
    params: { id }
  })
}

export const findByProductTypeId = (productTypeId) => {
  return request({
    url: '/Specification/findByProductTypeId',
    method: 'get',
    params: { productTypeId }
  })
}
