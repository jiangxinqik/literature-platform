import request from './axios.js'

/**
 * 获取全部权限清单（用于渲染复选框）
 */
export const getAllPermissions = () => {
  return request({
    url: '/api/admin/permission/list',
    method: 'get',
  })
}

/**
 * 获取全部角色及其已有权限 ID
 */
export const getRolePermissions = () => {
  return request({
    url: '/api/admin/permission/roles',
    method: 'get',
  })
}

/**
 * 保存某角色的权限分配（整体覆盖）
 * @param {string} roleCode 角色编码
 * @param {number[]} permissionIds 该角色最终拥有的权限 ID
 */
export const saveRolePermissions = (roleCode, permissionIds) => {
  return request({
    url: `/api/admin/permission/role/${roleCode}`,
    method: 'put',
    data: { permissionIds },
  })
}
