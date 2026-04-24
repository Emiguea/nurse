import request from '@/utils/request'

export function getScheduleList(params) {
  return request({
    url: '/schedules',
    method: 'get',
    params
  })
}

export function autoGenerateSchedule(params) {
  return request({
    url: '/schedules/auto-generate',
    method: 'post',
    params
  })
}

export function updateSchedule(id, data) {
  return request({
    url: `/schedules/${id}`,
    method: 'put',
    data
  })
}

export function getShiftTypes() {
  return request({
    url: '/schedules/shift-types',
    method: 'get'
  })
}
