package com.zhn.zhnblog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户会话实体，用于缓存用户会话信息
 */
@TableName("user_sessions")  // MyBatis-Plus 表名映射
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSession {

    @TableId(type = IdType.INPUT)  // 手动输入ID
    @TableField("session_id")
    private String sessionId;

    @TableField("user_id")
    private Long userId;  // 外键字段，直接存储用户ID

    @TableField("expires_at")
    private LocalDateTime expiresAt;

    @TableField("data")
    private String data;

    // 非数据库字段：关联的用户对象（手动查询填充）
    @TableField(exist = false)
    private User user;
}