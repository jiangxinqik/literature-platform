// src/api/recommend.js
import request from './axios.js'

/**
 * 获取热门推荐
 * @param {number} limit - 返回数量，默认10
 */
export const getHotRecommend = (limit = 10) => {
  return request({
    url: '/api/recommend/hot',
    method: 'get',
    params: { limit }
  })
}

/**
 * 获取为你推荐（基于用户兴趣）
 * @param {number} userId - 用户ID
 * @param {number} limit - 返回数量，默认10
 */
export const getPersonalRecommend = (userId, limit = 10) => {
  return request({
    url: '/api/recommend/personal',
    method: 'get',
    params: { userId, limit }
  })
}

/**
 * 获取最新推荐
 * @param {number} limit - 返回数量，默认10
 */
export const getLatestRecommend = (limit = 10) => {
  return request({
    url: '/api/recommend/latest',
    method: 'get',
    params: { limit }
  })
}