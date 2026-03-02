import request from '@/utils/request'

export const getBrandList = () => {
  return request({
    url: '/brand/findBrandAll', 
    method: 'get'
  })
}

export const addBrand = (data) => {
  return request({
    url: '/brand/addBrand', 
    method: 'post',
    data
  })
}

export const updateBrand = (data) => {
  return request({
    url: '/brand/updateBrand', 
    method: 'post',
    data
  })
}

export const deleteBrand = (id) => {
  return request({
    url: '/brand/deleteBrand', 
    method: 'delete',
    params: { id }
  })
}
