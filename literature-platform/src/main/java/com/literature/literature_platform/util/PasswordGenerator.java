package com.literature.literature_platform.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 临时工具：把明文密码转成 BCrypt 密文，用于手工往 sys_user 表插入管理员账号。
 *
 * <p>用法：运行 main 方法，参数传明文密码；不传则用占位串 CHANGE_ME。</p>
 *
 * <p>注意：这是开发期辅助工具，不参与任何业务流程。</p>
 */
public class PasswordGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = args.length > 0 ? args[0] : "CHANGE_ME";
        String encoded = encoder.encode(password);
        System.out.println("密码 '" + password + "' 的 BCrypt 加密结果:");
        System.out.println(encoded);
    }
}
