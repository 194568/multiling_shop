import request from '@/utils/request'

// 获取角色列表
export const getRoleList = () => {
  return request({
    url: '/role/findRPAll', 
    method: 'get'
  })
}

// 供下拉列表使用
export const getAllRoles = getRoleList

export const addRole = (data) => {
  return request({
    url: '/role/addRole', // 暂定接口
    method: 'post',
    data
  })
}

export const updateRole = (data) => {
  return request({
    url: '/role/updateRole', 
    method: 'post',
    data
  })
}

export const deleteRole = (rid) => {
  return request({
    url: '/role/deleteRole', 
    method: 'delete',
    params: { rid }
  })
}
