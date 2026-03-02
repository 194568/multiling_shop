import request from '@/utils/request'

// 获取管理员列表
export const getAdminList = () => {
  return request({
    url: '/admin/findRPAll', 
    method: 'get'
  })
}

// 新增管理员
export const addAdmin = (data) => {
  return request({
    url: '/admin/addAdmin', 
    method: 'post',
    data
  })
}

// 修改管理员
export const updateAdmin = (data) => {
  return request({
    url: '/admin/updateAdminRoleByAid', 
    method: 'put', 
    data
  })
}

// 删除管理员
export const deleteAdmin = (aid) => {
  return request({
    url: '/admin/deleteAdmin',
    method: 'delete',
    params: { aid }
  })
}
