import request from '@/utils/request'

export const getPermissionList = () => {
  return request({
    url: '/permission/findPerAll', 
    method: 'get'
  })
}

export const getAllPermissions = getPermissionList

export const addPermission = (data) => {
  return request({
    url: '/permission/addPermission', 
    method: 'post',
    data
  })
}

export const updatePermission = (data) => {
  return request({
    url: '/permission/updatePermission', 
    method: 'post',
    data
  })
}

export const deletePermission = (pid) => {
  return request({
    url: '/permission/deletePermission', 
    method: 'delete',
    params: { pid }
  })
}
