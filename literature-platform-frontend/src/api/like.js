// src/api/like.js
import request from './axios.js'

/**
 * 点赞
 */
export const like = (articleId) => {
  return request({
    url: `/api/like/${articleId}`,
    method: 'post',
  })
}

/**
 * 取消点赞
 */
export const unlike = (articleId) => {
  return request({
    url: `/api/like/${articleId}`,
    method: 'delete',
  })
}

/**
 * 查询点赞状态
 */
export const getLikeStatus = (articleId) => {
  return request({
    url: `/api/like/status/${articleId}`,
    method: 'get',
  })
}