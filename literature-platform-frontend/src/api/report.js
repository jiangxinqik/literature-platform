// src/api/report.js
import request from './axios.js'

/**
 * 提交举报
 * @param {Object} data { articleId, reasonType, reasonDetail }
 */
export const submitReport = (data) => {
  return request({
    url: '/api/report',
    method: 'post',
    data,
  })
}

/**
 * 查询我是否已举报过某作品
 */
export const getReportStatus = (articleId) => {
  return request({
    url: '/api/report/check',
    method: 'get',
    params: { articleId },
  })
}

/**
 * 后台：举报列表
 */
export const getAdminReports = (params) => {
  return request({
    url: '/api/admin/report/list',
    method: 'get',
    params,
  })
}

/**
 * 后台：待处理举报数
 */
export const getPendingReportCount = () => {
  return request({
    url: '/api/admin/report/pending-count',
    method: 'get',
  })
}

/**
 * 后台：处理举报
 * @param {Number} id 举报单 ID
 * @param {Object} data { approved: true 属实下架 / false 不属实驳回, remark }
 */
export const handleReport = (id, data) => {
  return request({
    url: `/api/admin/report/${id}/handle`,
    method: 'put',
    data,
  })
}
