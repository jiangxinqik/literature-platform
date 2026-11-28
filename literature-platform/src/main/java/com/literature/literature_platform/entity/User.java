package com.literature.literature_platform.entity;

import lombok.Data;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String email;
    private String role;      // SUPER_ADMIN/PLATFORM_ADMIN/CONTENT_OPERATOR/AUTHOR/READER
    private Integer status;   // 0禁用 1启用
    private String avatar;    // 头像URL

    // Getter 和 Setter
}
