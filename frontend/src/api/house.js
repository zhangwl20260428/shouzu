import request from '@/utils/request'

export function getHouseList(params) {
  return request({
    url: '/business/house/list',
    method: 'get',
    params
  })
}

export function getHouseById(id) {
  return request({
    url: `/business/house/${id}`,
    method: 'get'
  })
}

export function getHouseStatistics() {
  return request({
    url: '/business/house/statistics',
    method: 'get'
  })
}

export function addHouse(data) {
  return request({
    url: '/business/house',
    method: 'post',
    data
  })
}

export function updateHouse(data) {
  return request({
    url: '/business/house',
    method: 'put',
    data
  })
}

export function deleteHouse(id) {
  return request({
    url: `/business/house/${id}`,
    method: 'delete'
  })
}

export function deleteHouses(ids) {
  return request({
    url: '/business/house/batch',
    method: 'delete',
    data: ids
  })
}

export function assignTenant(data) {
  return request({
    url: '/business/house/assign-tenant',
    method: 'post',
    data
  })
}

export function updatePaymentStatus(houseId, isPaid) {
  return request({
    url: `/business/house/payment-status/${houseId}`,
    method: 'put',
    data: { isPaid }
  })
}
