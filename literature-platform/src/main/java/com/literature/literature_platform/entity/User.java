package com.literature.literature_platform.entity;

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
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
}