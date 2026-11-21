// src/api/log.js
import request from './axios.js'

/**
 * 获取日志列表（分页）
 */
export const getLogs = (page = 1, size = 20, params = {}) => {
  return request({
    url: '/api/log/list',
    method: 'get',
    params: {
      page,
      size,
      username: params.username || undefined,
      operation: params.operation || undefined,
      status: params.status !== '' ? params.status : undefined,
      startTime: params.startTime || undefined,
      endTime: params.endTime || undefined
    }
  })
}

/**
 * 获取日志详情
 */
export const getLogById = (id) => {
  return request({
    url: `/api/log/${id}`,
    method: 'get'
  })
}

/**
 * 删除日志
 */
export const deleteLog = (id) => {
  return request({
    url: `/api/log/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 清空所有日志
 */
export const clearAllLogs = () => {
  return request({
    url: '/api/log/clear',
    method: 'delete'
  })
}