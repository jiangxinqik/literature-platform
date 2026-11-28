package com.literature.literature_platform.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class RolePermission {
    private Long id;
    private String roleCode;
    private Long permissionId;
    private LocalDateTime createTime;

    // ========== Getter ==========
    // ========== Setter ==========
}
