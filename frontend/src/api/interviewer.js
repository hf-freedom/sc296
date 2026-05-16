import request from '@/utils/request'

export function getInterviewerList(params) {
  return request({
    url: '/interviewers',
    method: 'get',
    params
  })
}

export function getInterviewer(id) {
  return request({
    url: `/interviewers/${id}`,
    method: 'get'
  })
}

export function createInterviewer(data) {
  return request({
    url: '/interviewers',
    method: 'post',
    data
  })
}

export function updateInterviewer(id, data) {
  return request({
    url: `/interviewers/${id}`,
    method: 'put',
    data
  })
}

export function deleteInterviewer(id) {
  return request({
    url: `/interviewers/${id}`,
    method: 'delete'
  })
}
