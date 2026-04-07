package com.zhn.zhnblog.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String email;
    private String avatar;
    private String bio;
    private String phone;
    private String role;          // "ROLE_USER" 或 "ADMIN"
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginTime;
}