package com.literature.literature_platform.dto;

import java.util.List;

/**
 * 角色—权限分配视图对象
 *
 * <p>用于权限分配页面左侧的角色列表：每个角色带上已经拥有的权限 ID，
 * 前端据此把复选框打勾，无需再逐个角色请求一次。</p>
 */
public class RolePermissionVO {

    /** 角色编码，如 ADMIN / AUDITOR */
    private String roleCode;

    /** 角色中文名，如 管理员 / 审核员 */
    private String roleName;

    /** 角色职责说明 */
    private String description;

    /** 该角色当前拥有的权限 ID 列表 */
    private List<Long> permissionIds;

    public RolePermissionVO() {
    }

    public RolePermissionVO(String roleCode, String roleName, String description, List<Long> permissionIds) {
        this.roleCode = roleCode;
        this.roleName = roleName;
        this.description = description;
        this.permissionIds = permissionIds;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Long> getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(List<Long> permissionIds) {
        this.permissionIds = permissionIds;
    }
}
