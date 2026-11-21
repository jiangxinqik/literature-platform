import request from './axios.js'

// ==================== 用户管理 ====================

export const getAdminUsers = (params) => {
  return request({
    url: '/api/admin/users',
    method: 'get',
    params: params,
  }).then(res => {
    if (res && res.code === 200) {
      if (res.list !== undefined) {
        return {
          code: res.code,
          msg: res.msg,
          data: {
            list: res.list || [],
            total: res.total || 0,
            pageNum: res.pageNum || 1,
            pageSize: res.pageSize || 10,
            totalPages: res.totalPages || 0
          }
        }
      }
      if (res.data && res.data.list !== undefined) {
        return res
      }
    }
    return res
  })
}

export const banUser = (userId) => {
  return request({
    url: `/api/admin/user/${userId}/ban`,
    method: 'put',
  })
}

// 管理员新建用户
export const createUser = (data) => {
  return request({
    url: '/api/admin/user',
    method: 'post',
    data,
  })
}

export const unbanUser = (userId) => {
  return request({
    url: `/api/admin/user/${userId}/unban`,
    method: 'put',
  })
}

export const deleteUser = (userId) => {
  return request({
    url: `/api/admin/user/${userId}`,
    method: 'delete',
  })
}

// ==================== 作品管理 ====================

export const getAdminArticles = (params) => {
  return request({
    url: '/api/admin/articles',
    method: 'get',
    params: params,
  }).then(res => {
    if (res && res.code === 200) {
      if (res.list !== undefined) {
        return {
          code: res.code,
          msg: res.msg,
          data: {
            list: res.list || [],
            total: res.total || 0,
            pageNum: res.pageNum || 1,
            pageSize: res.pageSize || 10,
            totalPages: res.totalPages || 0
          }
        }
      }
      if (res.data && res.data.list !== undefined) {
        return res
      }
    }
    return res
  })
}

export const approveArticle = (articleId) => {
  return request({
    url: `/api/admin/article/${articleId}/approve`,
    method: 'put',
  })
}

export function rejectArticle(id, reason) {
  return request({
    url: `/api/admin/article/${id}/reject`,
    method: 'put',
    data: { reason }
  })
}

export function withdrawArticle(id, reason) {
  return request({
    url: `/api/admin/article/${id}/withdraw`,
    method: 'put',
    data: { reason }
  })
}

export const deleteArticle = (articleId) => {
  return request({
    url: `/api/admin/article/${articleId}`,
    method: 'delete',
  })
}