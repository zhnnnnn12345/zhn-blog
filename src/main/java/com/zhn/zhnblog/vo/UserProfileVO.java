package com.zhn.zhnblog.vo;

import lombok.Data;

import javax.management.relation.Role;
import java.time.LocalDateTime;

// 返回给前端的视图对象（vo）
@Data
public class UserProfileVO {

    private String username;
    private String email;
    private String avatar;
//    private Role role;
    private String bio;
    private String phone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
