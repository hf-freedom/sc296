import request from '@/utils/request'

export function getScheduleList(params) {
  return request({
    url: '/interviews',
    method: 'get',
    params
  })
}

export function getSchedule(id) {
  return request({
    url: `/interviews/${id}/detail`,
    method: 'get'
  })
}

export function createSchedule(data) {
  return request({
    url: '/interviews/schedule',
    method: 'post',
    data
  })
}

export function updateSchedule(id, data) {
  return request({
    url: `/interviews/${id}`,
    method: 'put',
    data
  })
}

export function cancelSchedule(id) {
  return request({
    url: `/interviews/${id}/cancel-by-interviewer`,
    method: 'put',
    params: { interviewerId: 'system' }
  })
}

export function confirmSchedule(id) {
  return request({
    url: `/interviews/${id}/confirm`,
    method: 'put'
  })
}

export function submitEvaluation(id, data) {
  return request({
    url: `/interviews/${id}/feedback`,
    method: 'put',
    data
  })
}

export function reschedule(id, data) {
  return request({
    url: `/interviews/${id}/reschedule`,
    method: 'put',
    data
  })
}

export function getAlternativeInterviewers(id, excludedInterviewerId) {
  return request({
    url: `/interviews/${id}/alternative-interviewers`,
    method: 'get',
    params: { excludedInterviewerId }
  })
}
