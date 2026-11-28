// src/api/export.js
import request from './axios.js'

// 开发期来自 .env.development，生产为空 → 走同源
const API_BASE = import.meta.env.VITE_API_BASE || ''

/**
 * 通用下载方法（用 fetch 请求，带 Authorization 头，处理文件流）
 */
export const downloadFile = (url, fileName) => {
  const token = localStorage.getItem('token')
  if (!token || token === 'undefined' || token === 'null') {
    alert('请先登录')
    return Promise.reject(new Error('未登录'))
  }

  return new Promise((resolve, reject) => {
    fetch(url, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
      .then(response => {
        if (!response.ok) {
          throw new Error('下载失败：' + response.status)
        }
        return response.blob()
      })
      .then(blob => {
        const link = document.createElement('a')
        const blobUrl = window.URL.createObjectURL(blob)
        link.href = blobUrl
        link.download = fileName
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(blobUrl)
        resolve()
      })
      .catch(error => {
        console.error('下载失败:', error)
        reject(error)
      })
  })
}

/**
 * 导出用户列表
 */
export const exportUsers = () => {
  const date = new Date().toISOString().slice(0, 10)
  return downloadFile(
    `${API_BASE}/api/admin/users/export`,
    `用户列表_${date}.xlsx`
  )
}

/**
 * 导出作品列表
 */
export const exportArticles = () => {
  const date = new Date().toISOString().slice(0, 10)
  return downloadFile(
    `${API_BASE}/api/admin/articles/export`,
    `作品列表_${date}.xlsx`
  )
}

/**
 * 导出分类列表
 */
export const exportCategories = () => {
  const date = new Date().toISOString().slice(0, 10)
  return downloadFile(
    `${API_BASE}/api/category/export`,
    `分类列表_${date}.xlsx`
  )
}

/**
 * 🆕 导出日志列表（按筛选条件）
 * @param {Object} params - { username, operation, status, startTime, endTime }
 */
export const exportLogs = (params = {}) => {
  const date = new Date().toISOString().slice(0, 10)

  // 拼查询参数
  const query = new URLSearchParams()
  if (params.username) query.append('username', params.username)
  if (params.operation) query.append('operation', params.operation)
  if (params.status !== '' && params.status !== null && params.status !== undefined) {
    query.append('status', params.status)
  }
  if (params.startTime) query.append('startTime', params.startTime)
  if (params.endTime) query.append('endTime', params.endTime)

  const queryStr = query.toString()
  const url = `${API_BASE}/api/admin/logs/export` + (queryStr ? '?' + queryStr : '')

  return downloadFile(url, `系统日志_${date}.xlsx`)
}