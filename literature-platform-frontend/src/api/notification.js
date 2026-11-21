// src/api/notification.js
import request from './axios.js'

/**
 * 获取消息列表（分页）
 */
export const getNotifications = (userId, page = 1, size = 20) => {
  return request({
    url: '/api/notification/list',
    method: 'get',
    params: { userId, page, size }
  })
}

/**
 * 获取未读消息数量
 */
export const getUnreadCount = (userId) => {
  return request({
    url: '/api/notification/unread/count',
    method: 'get',
    params: { userId }
  })
}

/**
 * 标记单条消息为已读
 */
export const markAsRead = (id, userId) => {
  return request({
    url: `/api/notification/read/${id}`,
    method: 'put',
    params: { userId }
  })
}

/**
 * 标记所有消息为已读
 */
export const markAllAsRead = (userId) => {
  return request({
    url: '/api/notification/read/all',
    method: 'put',
    params: { userId }
  })
}

/**
 * 删除消息
 */
export const deleteNotification = (id, userId) => {
  return request({
    url: `/api/notification/delete/${id}`,
    method: 'delete',
    params: { userId }
  })
}