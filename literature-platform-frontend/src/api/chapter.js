// src/api/chapter.js
import request from './axios.js'

/**
 * 发布章节
 */
export const addChapter = (data) => {
  return request({
    url: '/api/chapter/add',
    method: 'post',
    data: data
  })
}

/**
 * 获取某作品的所有章节
 */
export const getChapters = (articleId) => {
  return request({
    url: `/api/chapter/list/${articleId}`,
    method: 'get'
  })
}

/**
 * 获取章节详情
 */
export const getChapterById = (id) => {
  return request({
    url: `/api/chapter/${id}`,
    method: 'get'
  })
}

/**
 * 获取某作品的最新章节
 */
export const getLatestChapter = (articleId) => {
  return request({
    url: `/api/chapter/latest/${articleId}`,
    method: 'get'
  })
}

/**
 * 更新章节
 */
export const updateChapter = (data) => {
  return request({
    url: '/api/chapter/update',
    method: 'put',
    data: data
  })
}

/**
 * 删除章节
 */
export const deleteChapter = (id) => {
  return request({
    url: `/api/chapter/delete/${id}`,
    method: 'delete'
  })
}