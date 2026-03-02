import request from '@/utils/request'

// 获取所有分类树（递归获取）
export const getProductTypeTree = () => {
  return request({
    url: '/productType/findAll', 
    method: 'get'
  })
}

// 获取一级商品类型分页列表
export const getProductTypeList = (params) => {
  return request({
    url: '/productType/findProductTypePage', 
    method: 'get',
    params
  })
}

// 搜索商品类型
export const searchProductType = (params) => {
  return request({
    url: '/productType/search', 
    method: 'get',
    params
  })
}

// 获取子分类（用于懒加载）
export const getProductTypeChildren = (parentId) => {
  return request({
    url: '/productType/findListChildrenByParentId',
    method: 'get',
    params: { parentId }
  })
}

// 根据层级查询分类列表（用于修改父级时的下拉展示）
export const getProductTypeByLevel = (level) => {
  return request({
    url: '/productType/selectByLevel',
    method: 'get',
    params: { level }
  })
}

export const addProductType = (data) => {
  return request({
    url: '/productType/addProductType', 
    method: 'post',
    data
  })
}

export const updateProductType = (data) => {
  return request({
    url: '/productType/updateProductType', 
    method: 'post',
    data
  })
}

export const deleteProductType = (id) => {
  return request({
    url: '/productType/deleteProductType', 
    method: 'delete',
    params: { id }
  })
}
