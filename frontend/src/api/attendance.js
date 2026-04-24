import request from '@/utils/request'

export function getAttendanceList(params) {
  return request({
    url: '/attendance',
    method: 'get',
    params
  })
}

export function createAttendance(data) {
  return request({
    url: '/attendance',
    method: 'post',
    data
  })
}

export function updateAttendance(id, data) {
  return request({
    url: `/attendance/${id}`,
    method: 'put',
    data
  })
}

export function getAttendanceSummary(params) {
  return request({
    url: '/attendance/summary',
    method: 'get',
    params
  })
}
