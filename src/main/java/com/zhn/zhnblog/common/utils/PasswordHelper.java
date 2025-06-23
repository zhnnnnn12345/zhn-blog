package com.zhn.zhnblog.common.utils;

import com.zhn.zhnblog.entity.User;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具类
 */
public class PasswordHelper {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public static void encryptPassword(User user) {
        // BCrypt 自动生成盐值并哈希，无需单独存储盐值
        String hashedPassword = encoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        // 注意：BCrypt 的盐值已嵌入哈希字符串，无需单独存储
    }

    public static boolean matches(@NotBlank(message = "密码不能为空") String password, String password1) {
        return encoder.matches(password, password1);
    }
}
