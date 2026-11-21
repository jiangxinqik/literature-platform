package com.literature.literature_platform;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = args.length > 0 ? args[0] : "CHANGE_ME";
        String encoded = encoder.encode(password);
        System.out.println("密码 '" + password + "' 的 BCrypt 加密结果:");
        System.out.println(encoded);
    }
}