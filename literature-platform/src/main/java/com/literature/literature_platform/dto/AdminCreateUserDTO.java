package com.literature.literature_platform.dto;

/**
 * 管理员新建用户入参
 * 与注册的区别：角色由管理员指定，可创建 ADMIN / AUTHOR / AUDITOR / READER
 */
public class AdminCreateUserDTO {

    private String username;
    private String password;
    private String nickname;
    private String email;
    /** ADMIN / AUTHOR / AUDITOR / READER，为空默认 READER */
    private String role;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
