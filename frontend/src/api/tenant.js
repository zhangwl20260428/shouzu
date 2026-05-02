import request from '@/utils/request'

export function getTenantList(params) {
  return request({
    url: '/business/tenant/list',
    method: 'get',
    params
  })
}

export function getAllTenants() {
  return request({
    url: '/business/tenant/all',
    method: 'get'
  })
}

export function getTenantById(id) {
  return request({
    url: `/business/tenant/${id}`,
    method: 'get'
  })
}

export function addTenant(data) {
  return request({
    url: '/business/tenant',
    method: 'post',
    data
  })
}

export function updateTenant(data) {
  return request({
    url: '/business/tenant',
    method: 'put',
    data
  })
}

export function deleteTenant(id) {
  return request({
    url: `/business/tenant/${id}`,
    method: 'delete'
  })
}

export function deleteTenants(ids) {
  return request({
    url: '/business/tenant/batch',
    method: 'delete',
    data: ids
  })
}
