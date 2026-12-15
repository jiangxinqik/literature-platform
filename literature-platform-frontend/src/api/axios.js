import axios from 'axios'
import { ElMessage } from 'element-plus'

// ========== 业务码常量（前端单一来源，与后端 constant/BizCode.java 对应）==========
// 04 修改计划 G2：这两类「同一个大类码下还要让前端分清楚该干什么」的情况，
// 以前靠比对 msg 里的中文词（'禁用' / '已经举报'）来分支——文案一改逻辑就失效。
// 现在后端返回独立业务码，前端只认码、不认文案。
export const BIZ_CODE = {
    ACCOUNT_DISABLED: 4031,  // 账号被禁用：HTTP 仍 403，前端据此踢回登录
    REPORT_DUPLICATE: 4091,  // 重复举报：前端据此把按钮置为「已举报」
}

// 创建 axios 实例
const request = axios.create({
    // 开发期由 .env.development 提供后端主机地址；
    // 生产留空 → 走同源 /api，打包产物里不含主机名
    baseURL: import.meta.env.VITE_API_BASE || '',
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

// ========== 统一错误对象 ==========
// 拦截器有两条失败分支：响应体 code 非 200（HTTP 仍是 200）和 HTTP 层 4xx/5xx。
// 改造前两条分支 reject 出来的对象形状不同（一个有 statusCode、一个只有 response），
// 页面只能猜"这次是哪种错误"。现在统一成同一形状：
//   message / msg / statusCode / response(可能没有)
// 页面统一用 error.msg 取提示语、error.statusCode 判断类型。
function buildError(msg, statusCode, response) {
    const err = new Error(msg)
    err.msg = msg
    err.statusCode = statusCode
    if (response) {
        // 保留原始响应，兼容旧页面从 error.response.data.msg 取提示语的写法
        err.response = response
    }
    return err
}

// ========== 请求拦截器 ==========
request.interceptors.request.use(
    (config) => {
        let token = localStorage.getItem('token')

        if (!token || token === 'undefined' || token === 'null' || token.trim() === '') {
            return config
        }

        // 调试日志只在开发环境输出：生产构建时会被 Vite 静态替换掉，产物里搜不到
        if (import.meta.env.DEV) {
            console.log('✅ 请求携带 Token:', config.url)
        }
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
        if (import.meta.env.DEV) {
            console.log('📦 响应数据:', res)
        }

        // 特别处理：评论校验接口直接返回布尔值，不弹全局错误
        if (response.config.url && response.config.url.includes('/comment/check/')) {
            if (res.code === 200) {
                return res.data // 返回 true/false
            }
            return Promise.reject(buildError(res.msg || '校验失败', res.code, response))
        }

        // 登录接口（有 token 字段）
        if (res.token) {
            return res
        }

        // 响应体 code === 401，跳登录
        if (res.code === 401) {
            handleUnauthorized(res.msg)
            return Promise.reject(buildError(res.msg || '未授权', 401, response))
        }

        // 业务码 4031：账号被禁用 → 清登录态、跳登录（不再比对 msg 里有没有"禁用"两个字）
        if (res.code === BIZ_CODE.ACCOUNT_DISABLED) {
            handleUnauthorized(res.msg)
            return Promise.reject(buildError(res.msg, res.code, response))
        }

        // 其他接口：code === 200 返回 data
        if (res.code === 200) {
            return res.data
        }

        // code === 409 状态冲突（重复点赞、重复收藏、分类重名等）
        // 这不是"出错"，而是"你这样操作过了"，用 warning 样式更准确，且不吓人
        if (res.code === 409) {
            const msg = res.msg || '操作重复，请勿重复提交'
            ElMessage.warning(msg)
            return Promise.reject(buildError(msg, 409, response))
        }

        // 业务码 4091：重复举报 → 黄色警告 + 带着 4091 拒绝（举报按钮据此置为「已举报」）
        // ⚠️ statusCode 传 res.code（4091），不是死 409：其他 409（重复点赞/收藏/重名）不受影响
        if (res.code === BIZ_CODE.REPORT_DUPLICATE) {
            const msg = res.msg || '你已经举报过这篇作品'
            ElMessage.warning(msg)
            return Promise.reject(buildError(msg, res.code, response))
        }

        // code === 404 资源不存在（作品已被删除等）
        if (res.code === 404) {
            const msg = res.msg || '内容不存在或已被删除'
            ElMessage.error(msg)
            return Promise.reject(buildError(msg, 404, response))
        }

        // 其他情况：code !== 200
        const msg = res.msg || '请求失败'
        ElMessage.error(msg)
        return Promise.reject(buildError(msg, res.code, response))
    },
    (error) => {
        console.error('❌ HTTP 错误:', error)

        // 评论校验接口报错：直接 reject，不触发全局跳登录/弹窗
        if (error.config && error.config.url && error.config.url.includes('/comment/check/')) {
            return Promise.reject(
                buildError(error.message || '校验失败', error.response?.status, error.response)
            )
        }

        if (error.response) {
            const status = error.response.status
            const serverMsg = error.response.data?.msg
            let msg = serverMsg

            if (status === 401) {
                msg = serverMsg || '登录已过期，请重新登录'
                handleUnauthorized(msg)
            } else if (status === 403) {
                // 看响应体里的业务码：4031 = 账号被禁用（踢回登录）；其余 403 只弹红字、不跳登录
                if (error.response?.data?.code === BIZ_CODE.ACCOUNT_DISABLED) {
                    msg = serverMsg || '账号已被禁用'
                    handleUnauthorized(msg)
                } else {
                    msg = serverMsg || '没有权限访问'
                    ElMessage.error(msg)
                }
            } else if (status === 404) {
                msg = serverMsg || '内容不存在或已被删除'
                ElMessage.error(msg)
            } else if (status === 409) {
                msg = serverMsg || '操作重复，请勿重复提交'
                ElMessage.warning(msg)
            } else if (status === 500) {
                msg = serverMsg || '服务器错误，请稍后重试'
                ElMessage.error(msg)
            } else {
                msg = serverMsg || '请求失败'
                ElMessage.error(msg)
            }
            return Promise.reject(buildError(msg, status, error.response))
        }

        const netMsg = '网络连接失败，请检查网络'
        ElMessage.error(netMsg)
        return Promise.reject(buildError(netMsg, 0, null))
    }
)

export default request
