/**
 * 静态资源地址拼接。
 *
 * 后端返回的图片地址是相对路径（如 `/uploads/xxx.jpg`），
 * 开发期前端在 5173、图片在 8080，必须补上主机名；生产同源部署时前缀为空。
 *
 * 这样"主机名"只存在于 `.env.*` 里，源码中不再出现写死的主机地址。
 *
 * @param {string} path 后端返回的相对路径
 * @returns {string} 可直接放进 img src 的地址
 */
const BASE = import.meta.env.VITE_API_BASE || ''

export const assetUrl = (path) => (path ? BASE + path : '')

export default assetUrl
