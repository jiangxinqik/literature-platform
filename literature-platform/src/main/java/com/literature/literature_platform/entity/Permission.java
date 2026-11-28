package com.literature.literature_platform.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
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
    // ========== Setter ==========
}
