import request from './axios.js'

export function createComment(data) {
    return request({
        url: '/api/comment/create',
        method: 'post',
        data: data
    })
}

export function getCommentList(articleId, page = 1, size = 10) {
    return request({
        url: `/api/comment/list/${articleId}`,
        method: 'get',
        params: { page, size }
    })
}

export function deleteComment(commentId) {
    return request({
        url: `/api/comment/delete/${commentId}`,
        method: 'delete'
    })
}

export function checkCommentExists(commentId) {
    return request({
        url: `/api/comment/check/${commentId}`,
        method: 'get'
    })
}