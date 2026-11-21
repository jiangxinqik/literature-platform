package com.literature.literature_platform.dto;

import java.util.List;

/**
 * 保存角色权限分配的请求体
 *
 * <p>前端提交的是该角色「最终应该拥有」的完整权限 ID 列表，
 * 后端按整体覆盖处理，不支持增量。</p>
 */
public class RolePermissionSaveDTO {

    private List<Long> permissionIds;

    public List<Long> getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(List<Long> permissionIds) {
        this.permissionIds = permissionIds;
    }
}
