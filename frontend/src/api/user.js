import request from '@/utils/request'

export function getUserList(params) {
  return request({
    url: '/system/user/list',
    method: 'get',
    params
  })
}

export function getUserById(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'get'
  })
}

export function addUser(data) {
  return request({
    url: '/system/user',
    method: 'post',
    data
  })
}

export function updateUser(data) {
  return request({
    url: '/system/user',
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'delete'
  })
}

export function deleteUsers(ids) {
  return request({
    url: '/system/user/batch',
    method: 'delete',
    data: ids
  })
}

export function resetPassword(id) {
  return request({
    url: `/system/user/reset-password/${id}`,
    method: 'post'
  })
}

export function updatePassword(data) {
  return request({
    url: '/system/user/update-password',
    method: 'put',
    data
  })
}
