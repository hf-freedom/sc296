import request from '@/utils/request'

export function getMeetingRoomList(params) {
  return request({
    url: '/meeting-rooms',
    method: 'get',
    params
  })
}

export function getMeetingRoom(id) {
  return request({
    url: `/meeting-rooms/${id}`,
    method: 'get'
  })
}

export function createMeetingRoom(data) {
  return request({
    url: '/meeting-rooms',
    method: 'post',
    data
  })
}

export function updateMeetingRoom(id, data) {
  return request({
    url: `/meeting-rooms/${id}`,
    method: 'put',
    data
  })
}

export function deleteMeetingRoom(id) {
  return request({
    url: `/meeting-rooms/${id}`,
    method: 'delete'
  })
}
