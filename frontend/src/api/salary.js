import request from '@/utils/request'

export function getSalaryList(params) {
  return request({
    url: '/salary',
    method: 'get',
    params
  })
}

export function calculateSalary(params) {
  return request({
    url: '/salary/calculate',
    method: 'post',
    params
  })
}

export function updateSalaryStatus(id, status) {
  return request({
    url: `/salary/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function exportSalary(year, month) {
  window.location.href = `/api/salary/export?year=${year}&month=${month}`
}
