import request from '@/utils/request'

export function getRoleList(params) {
  return request({
    url: '/system/role/list',
    method: 'get',
    params
  })
}

export function getAllRoles() {
  return request({
    url: '/system/role/all',
    method: 'get'
  })
}

export function getRoleById(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'get'
  })
}

export function getMenuIdsByRoleId(roleId) {
  return request({
    url: `/system/role/menu-ids/${roleId}`,
    method: 'get'
  })
}

export function addRole(data) {
  return request({
    url: '/system/role',
    method: 'post',
    data
  })
}

export function updateRole(data) {
  return request({
    url: '/system/role',
    method: 'put',
    data
  })
}

export function deleteRole(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'delete'
  })
}

export function deleteRoles(ids) {
  return request({
    url: '/system/role/batch',
    method: 'delete',
    data: ids
  })
}

export function assignMenu(data) {
  return request({
    url: '/system/role/assign-menu',
    method: 'post',
    data
  })
}
