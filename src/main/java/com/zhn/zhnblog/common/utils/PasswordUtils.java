package com.zhn.zhnblog.common.utils;

import jakarta.validation.constraints.NotBlank;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具类
 */
public class PasswordUtils {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public static String encryptPassword(String password) {
        // BCrypt 自动生成盐值并哈希，无需单独存储盐值
        return encoder.encode(password);
        // 注意：BCrypt 的盐值已嵌入哈希字符串，无需单独存储
    }


    public static boolean matches(@NotBlank(message = "密码不能为空") String password, String hashedPassword) {
        return encoder.matches(password, hashedPassword);
    }
}