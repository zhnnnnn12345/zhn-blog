package com.zhn.zhnblog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户实体类
 */
@TableName("users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("username")
    private String username;

    @TableField("password")
    private String password;

    @TableField("avatar")
    private String avatar;

    @TableField("email")
    private String email;

    @TableField("bio")
    private String bio; // 个人简介

    @TableField("phone")
    private String phone; // 手机号（脱敏存储）

    @TableField("last_login_time")
    private LocalDateTime lastLoginTime; // 最后登录时间

    @TableField("role")
    private Role role = Role.ROLE_USER;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private List<Article> articles;

    @TableField(exist = false)
    private List<Comment> comments;

    @TableField(exist = false)
    private List<UserSession> sessions;

    public enum Role {
        ROLE_USER, ROLE_ADMIN;
    }
}