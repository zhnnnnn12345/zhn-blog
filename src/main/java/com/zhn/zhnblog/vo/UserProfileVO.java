package com.zhn.zhnblog.vo;

import lombok.Data;

import java.time.LocalDateTime;

// 返回给前端的视图对象（vo）
@Data
public class UserProfileVO {
    private Long id;
    private String username;
    private String email;
    private String avatar;
    private String bio;
    private String phone;
    private LocalDateTime createdAt;
}
