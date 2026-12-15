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
 * 不传 userId：后端从 Token 里解当前用户，前端无法冒充别人（F10）
 * excludeIds：已展示过的作品 id 数组，后端跳过它们实现「换一批」（G3）
 *   → 拼成逗号字符串传，避开 axios 把数组序列化成 excludeIds[]= 的坑
 * @param {number} limit - 返回数量，默认10
 * @param {number[]} excludeIds - 要排除的作品 id，默认空数组（不排除）
 */
export const getPersonalRecommend = (limit = 10, excludeIds = []) => {
  const params = { limit }
  if (excludeIds && excludeIds.length) {
    params.excludeIds = excludeIds.join(',')
  }
  return request({
    url: '/api/recommend/personal',
    method: 'get',
    params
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