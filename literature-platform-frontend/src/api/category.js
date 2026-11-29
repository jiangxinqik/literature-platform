// src/api/category.js
import request from './axios.js'

/**
 * 获取所有分类（管理员，分页）
 */
export const getCategoryList = (pageNum = 1, pageSize = 10) => {
  return request({
    url: '/api/category/list',
    method: 'get',
    params: { pageNum, pageSize }
  })
}

/**
 * 获取启用的分类（前台用）
 */
export const getEnabledCategories = () => {
  return request({
    url: '/api/category/enabled',
    method: 'get'
  })
}

/**
 * 获取分类详情
 */
export const getCategoryById = (id) => {
  return request({
    url: `/api/category/${id}`,
    method: 'get'
  })
}

/**
 * 新增分类
 */
export const addCategory = (data) => {
  return request({
    url: '/api/category/add',
    method: 'post',
    data: data
  })
}

/**
 * 更新分类
 */
export const updateCategory = (data) => {
  return request({
    url: '/api/category/update',
    method: 'put',
    data: data
  })
}

/**
 * 删除分类
 */
export const deleteCategory = (id) => {
  return request({
    url: `/api/category/delete/${id}`,
    method: 'delete'
  })
}