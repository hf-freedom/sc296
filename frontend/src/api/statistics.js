import request from '@/utils/request'

export function getDashboardStats() {
  return request({
    url: '/statistics/dashboard',
    method: 'get'
  })
}

export function getInterviewTrends(params) {
  return request({
    url: '/statistics/trends',
    method: 'get',
    params
  })
}

export function getPositionStats() {
  return request({
    url: '/statistics/positions',
    method: 'get'
  })
}

export function getInterviewerStats() {
  return request({
    url: '/statistics/interviewers',
    method: 'get'
  })
}
