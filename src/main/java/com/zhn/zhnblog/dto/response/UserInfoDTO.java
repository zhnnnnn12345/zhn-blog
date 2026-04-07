package com.zhn.zhnblog.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserInfoDTO {
    private Long id;
    private String username;
    private String email;
    private String avatar;
    private String bio;
    private String phone;
    private String role;       // 角色名称
    private LocalDateTime createdAt;
}
