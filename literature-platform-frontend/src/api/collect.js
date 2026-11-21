// src/api/collect.js
import request from './axios.js'

/**
 * 收藏
 */
export const collect = (articleId) => {
  return request({
    url: `/api/collect/${articleId}`,
    method: 'post',
  })
}

/**
 * 取消收藏
 */
export const uncollect = (articleId) => {
  return request({
    url: `/api/collect/${articleId}`,
    method: 'delete',
  })
}

/**
 * 查询收藏状态
 */
export const getCollectStatus = (articleId) => {
  return request({
    url: `/api/collect/status/${articleId}`,
    method: 'get',
  })
}

/**
 * 获取我的收藏列表
 */
export const getMyCollects = () => {
  return request({
    url: '/api/collect/my-collects',
    method: 'get',
  })
}