import request from '@/utils/request'

export function getCandidateList(params) {
  return request({
    url: '/candidates',
    method: 'get',
    params
  })
}

export function getCandidate(id) {
  return request({
    url: `/candidates/${id}`,
    method: 'get'
  })
}

export function createCandidate(data) {
  return request({
    url: '/candidates',
    method: 'post',
    data
  })
}

export function updateCandidate(id, data) {
  return request({
    url: `/candidates/${id}`,
    method: 'put',
    data
  })
}

export function deleteCandidate(id) {
  return request({
    url: `/candidates/${id}`,
    method: 'delete'
  })
}

export function getCandidateStages(id) {
  return request({
    url: `/candidates/${id}/stages`,
    method: 'get'
  })
}
