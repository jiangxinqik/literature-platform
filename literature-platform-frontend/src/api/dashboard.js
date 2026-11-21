// src/api/dashboard.js
import request from './axios.js'

/**
 * 获取仪表盘统计数据
 */
export const getDashboardData = () => {
  return request({
    url: '/api/dashboard/data',
    method: 'get'
  })
}