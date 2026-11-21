import request from './axios.js'

// 用户登录
export const login = (username, password) => {
  return request({
    url: '/api/user/login',
    method: 'post',
    data: { username, password },
  })
}

// 🆕 游客登录
export const guestLogin = () => {
  return request({
    url: '/api/user/guest', // ⚠️ 这里写的是你后端的游客登录接口，如果后端叫别的，请告诉我
    method: 'post',
  })
}

// 用户注册
export const register = (data) => {
  return request({
    url: '/api/user/register',
    method: 'post',
    data: data,
  })
}

// 获取当前用户信息
export const getUserInfo = () => {
  return request({
    url: '/api/user/info',
    method: 'get',
  })
}

// 更新用户信息（昵称、邮箱）
export const updateUserInfo = (data) => {
  return request({
    url: '/api/user/update',
    method: 'put',
    data: data,
  })
}

// 修改密码
export const updatePassword = (data) => {
  return request({
    url: '/api/user/password',
    method: 'put',
    data: data,
  })
}

/**
 * 更新用户头像
 */
export const updateAvatar = (avatar) => {
  return request({
    url: '/api/user/avatar',
    method: 'put',
    data: { avatar },
  })
}

/**
 * 读者申请成为作者（返回新 token 与用户信息）
 */
export const applyAsAuthor = () => {
  return request({
    url: '/api/user/apply-author',
    method: 'post',
  })
}