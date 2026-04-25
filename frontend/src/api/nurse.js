import request from '@/utils/request'

export function getNurseList() {
  return request({
    url: '/nurses',
    method: 'get'
  })
}

export function getNurseById(id) {
  return request({
    url: `/nurses/${id}`,
    method: 'get'
  })
}

export function createNurse(data) {
  return request({
    url: '/nurses',
    method: 'post',
    data
  })
}

export function updateNurse(id, data) {
  return request({
    url: `/nurses/${id}`,
    method: 'put',
    data
  })
}

export function deleteNurse(id) {
  return request({
    url: `/nurses/${id}`,
    method: 'delete'
  })
}
