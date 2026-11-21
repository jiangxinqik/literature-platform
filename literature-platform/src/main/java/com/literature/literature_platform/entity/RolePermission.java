package com.literature.literature_platform.entity;

import java.time.LocalDateTime;

public class RolePermission {
    private Long id;
    private String roleCode;
    private Long permissionId;
    private LocalDateTime createTime;

    // ========== Getter ==========
    public Long getId() { return id; }
    public String getRoleCode() { return roleCode; }
    public Long getPermissionId() { return permissionId; }
    public LocalDateTime getCreateTime() { return createTime; }

    // ========== Setter ==========
    public void setId(Long id) { this.id = id; }
    public void setRoleCode(String roleCode) { this.roleCode = roleCode; }
    public void setPermissionId(Long permissionId) { this.permissionId = permissionId; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}