package com.literature.literature_platform.entity;

import java.time.LocalDateTime;

public class Permission {
    private Long id;
    private String permissionName;
    private String permissionCode;
    private Long parentId;
    private Integer type;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // ========== Getter ==========
    public Long getId() { return id; }
    public String getPermissionName() { return permissionName; }
    public String getPermissionCode() { return permissionCode; }
    public Long getParentId() { return parentId; }
    public Integer getType() { return type; }
    public Integer getSortOrder() { return sortOrder; }
    public Integer getStatus() { return status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }

    // ========== Setter ==========
    public void setId(Long id) { this.id = id; }
    public void setPermissionName(String permissionName) { this.permissionName = permissionName; }
    public void setPermissionCode(String permissionCode) { this.permissionCode = permissionCode; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public void setType(Integer type) { this.type = type; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public void setStatus(Integer status) { this.status = status; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}