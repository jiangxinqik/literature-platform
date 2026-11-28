package com.literature.literature_platform.dto;

import lombok.Data;

/**
 * 管理员新建用户入参
 * 与注册的区别：角色由管理员指定，可创建 ADMIN / AUTHOR / AUDITOR / READER
 */
@Data
public class AdminCreateUserDTO {

    private String username;
    private String password;
    private String nickname;
    private String email;
    /** ADMIN / AUTHOR / AUDITOR / READER，为空默认 READER */
    private String role;

}
