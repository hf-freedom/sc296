import request from '@/utils/request'

export function getPositionList(params) {
  return request({
    url: '/positions',
    method: 'get',
    params
  })
}

export function getPosition(id) {
  return request({
    url: `/positions/${id}`,
    method: 'get'
  })
}

export function createPosition(data) {
  return request({
    url: '/positions',
    method: 'post',
    data
  })
}

export function updatePosition(id, data) {
  return request({
    url: `/positions/${id}`,
    method: 'put',
    data
  })
}

export function deletePosition(id) {
  return request({
    url: `/positions/${id}`,
    method: 'delete'
  })
}

export function getPositionStages(positionId) {
  return request({
    url: `/positions/${positionId}/stages`,
    method: 'get'
  })
}

export function updatePositionStages(positionId, stages) {
  return request({
    url: `/positions/${positionId}/stages`,
    method: 'put',
    data: { stages }
  })
}
