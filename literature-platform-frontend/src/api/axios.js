import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建 axios 实例
const request = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 10000,
})

// ========== 工具函数：清空登录态并跳登录 ==========
function clearAuthAndRedirect() {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    if (window.location.pathname !== '/login') {
        window.location.href = '/login'
    }
}

// ========== 工具函数：处理未授权 ==========
function handleUnauthorized(msg) {
    ElMessage.error(msg || '登录已过期，请重新登录')
    // 🆕 延迟 800ms 跳转，让提示能看见
    setTimeout(() => {
        clearAuthAndRedirect()
    }, 800)
}

// ========== 请求拦截器 ==========
request.interceptors.request.use(
    (config) => {
        let token = localStorage.getItem('token')

        if (!token || token === 'undefined' || token === 'null' || token.trim() === '') {
            console.log('⚠️ 没有有效的 Token，不添加 Authorization 头')
            return config
        }

        console.log('✅ 请求携带 Token:', config.url)
        config.headers.Authorization = `Bearer ${token}`
        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)

// ========== 响应拦截器 ==========
request.interceptors.response.use(
    (response) => {
        const res = response.data
        console.log('📦 响应数据:', res)

        // 🆕 特别处理：如果是评论校验接口，直接返回布尔值，不弹全局错误
        if (response.config.url && response.config.url.includes('/comment/check/')) {
            if (res.code === 200) {
                return res.data // 返回 true/false
            } else {
                return Promise.reject(new Error(res.msg || '校验失败'))
            }
        }

        // 登录接口（有 token 字段）
        if (res.token) {
            return res
        }

        // 响应体 code === 401，跳登录
        if (res.code === 401) {
            handleUnauthorized(res.msg)
            return Promise.reject(new Error(res.msg || '未授权'))
        }

        // 响应体 code === 403 且 msg 含"禁用"，跳登录
        if (res.code === 403 && res.msg && res.msg.includes('禁用')) {
            handleUnauthorized(res.msg)
            return Promise.reject(new Error(res.msg))
        }

        // 其他接口：code === 200 返回 data
        if (res.code === 200) {
            return res.data
        }

        // 🆕 code === 409 状态冲突（重复点赞、重复收藏、分类重名等）
        // 这不是"出错"，而是"你这样操作过了"，用 warning 样式更准确，且不吓人
        if (res.code === 409) {
            ElMessage.warning(res.msg || '操作重复，请勿重复提交')
            const conflictError = new Error(res.msg || '操作重复')
            conflictError.statusCode = 409
            return Promise.reject(conflictError)
        }

        // 🆕 code === 404 资源不存在（作品已被删除等）
        if (res.code === 404) {
            ElMessage.error(res.msg || '内容不存在或已被删除')
            const notFoundError = new Error(res.msg || '内容不存在')
            notFoundError.statusCode = 404
            return Promise.reject(notFoundError)
        }

        // 其他情况：code !== 200
        ElMessage.error(res.msg || '请求失败')
        const otherError = new Error(res.msg || '请求失败')
        otherError.statusCode = res.code
        return Promise.reject(otherError)
    },
    (error) => {
        console.error('❌ HTTP 错误:', error)

        // 🆕 特别处理：如果是评论校验接口报错，直接 reject，不触发全局跳登录/弹窗
        if (error.config && error.config.url && error.config.url.includes('/comment/check/')) {
            return Promise.reject(error)
        }

        if (error.response) {
            const status = error.response.status
            const msg = error.response.data?.msg

            if (status === 401) {
                handleUnauthorized('登录已过期，请重新登录')
            } else if (status === 403) {
                // 403 若含"禁用"字样，跳登录
                if (msg && msg.includes('禁用')) {
                    handleUnauthorized(msg)
                } else {
                    ElMessage.error(msg || '没有权限访问')
                }
            } else if (status === 404) {
                // 🆕 资源不存在：明确提示，不再报"请求失败"
                ElMessage.error(msg || '内容不存在或已被删除')
            } else if (status === 409) {
                // 🆕 状态冲突：用 warning，提示"已操作过"而不是"出错了"
                ElMessage.warning(msg || '操作重复，请勿重复提交')
            } else if (status === 500) {
                ElMessage.error(msg || '服务器错误，请稍后重试')
            } else {
                ElMessage.error(msg || '请求失败')
            }
        } else {
            ElMessage.error('网络连接失败，请检查网络')
        }
        return Promise.reject(error)
    }
)

export default request