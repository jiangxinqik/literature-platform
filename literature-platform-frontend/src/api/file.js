import request from './axios.js'

/**
 * 上传文件
 * @param {File} file
 * @returns {Promise<string>} 返回文件访问URL
 */
export const uploadFile = async (file) => {
  const formData = new FormData()
  formData.append('file', file)

  const res = await request({
    url: '/api/file/upload',
    method: 'POST',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })

  return res
}