import request from './axios.js'

// 获取作品列表（分页）
export const getArticleList = (params) => {
  return request({
    url: '/api/article/list',
    method: 'get',
    params: params,
  })
}

// 获取作品详情
export const getArticleDetail = (id) => {
  return request({
    url: `/api/article/${id}`,
    method: 'get',
  })
}

// 获取我的作品列表
export const getMyArticles = (params) => {
  const userStr = localStorage.getItem('user')
  let userId = null
  if (userStr && userStr !== 'undefined') {
    try {
      const user = JSON.parse(userStr)
      userId = user.id
    } catch (e) {
      console.error('解析用户信息失败', e)
    }
  }

  return request({
    url: '/api/article/list',
    method: 'get',
    params: {
      ...params,
      authorId: userId,
    },
  })
}

// 更新作品
export const updateArticle = (data) => {
  return request({
    url: '/api/article/update',
    method: 'put',
    data: data,
  })
}

// 发布作品
export const createArticle = (data) => {
  return request({
    url: '/api/article/create',
    method: 'post',
    data: data,
  })
}

// 保存草稿
export const saveDraft = (data) => {
  return request({
    url: '/api/article/draft',
    method: 'post',
    data: data,
  })
}

// 删除作品（逻辑删除）
export const deleteArticle = (id) => {
  return request({
    url: `/api/article/withdraw?articleId=${id}`,
    method: 'post',
  })
}

/**
 * 修改连载状态
 */
export const updateSerialStatus = (data) => {
  return request({
    url: '/api/article/serial-status',
    method: 'put',
    data: data
  })
}

/**
 * 🆕 重新提交审核
 */
export const resubmitArticle = (id) => {
  return request({
    url: `/api/article/resubmit/${id}`,
    method: 'post',
  })
}

/**
 * 🆕 发布草稿
 */
export const publishDraft = (id) => {
  return request({
    url: `/api/article/publish/${id}`,
    method: 'post',
  })
}

/**
 * 🆕 作者主动下架作品
 */
export const authorWithdraw = (id) => {
  return request({
    url: `/api/article/author/withdraw/${id}`,
    method: 'post',
  })
}

/**
 * 🆕 回收站：查询当前作者已删除的作品
 */
export const getRecycleBin = () => {
  return request({
    url: '/api/article/recycle-bin',
    method: 'get',
  })
}

/**
 * 🆕 回收站：恢复作品
 */
export const restoreArticle = (id) => {
  return request({
    url: `/api/article/restore/${id}`,
    method: 'post',
  })
}
