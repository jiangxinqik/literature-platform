package com.literature.literature_platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注册请求体。
 * 校验规则与前端注册页保持一致（用户名 3-20 位、密码至少 6 位）：
 * 前端校验只为体验，后端才是真正的边界。
 */
@Data
public class RegisterDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度需为 3-20 个字符")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, message = "密码长度不能少于 6 位")
    private String password;

    private String nickname;

    /** 选填，但填了就必须是合法邮箱 */
    @Email(message = "邮箱格式不正确")
    private String email;
}
