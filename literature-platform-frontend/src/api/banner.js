// src/api/banner.js
import request from './axios.js'

/**
 * 获取所有轮播图（后台管理）
 */
export const getBannerList = () => {
  return request({
    url: '/api/banner/list',
    method: 'get'
  })
}

/**
 * 获取启用的轮播图（首页展示）
 */
export const getEnabledBanners = () => {
  return request({
    url: '/api/banner/enabled',
    method: 'get'
  })
}

/**
 * 获取轮播图详情
 */
export const getBannerById = (id) => {
  return request({
    url: `/api/banner/${id}`,
    method: 'get'
  })
}

/**
 * 新增轮播图
 */
export const addBanner = (data) => {
  return request({
    url: '/api/banner/add',
    method: 'post',
    data: data
  })
}

/**
 * 更新轮播图
 */
export const updateBanner = (data) => {
  return request({
    url: '/api/banner/update',
    method: 'put',
    data: data
  })
}

/**
 * 删除轮播图
 */
export const deleteBanner = (id) => {
  return request({
    url: `/api/banner/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 更新轮播图状态
 */
export const updateBannerStatus = (id, status) => {
  return request({
    url: `/api/banner/status/${id}`,
    method: 'put',
    params: { status }
  })
}