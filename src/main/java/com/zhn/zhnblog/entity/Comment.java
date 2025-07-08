package com.zhn.zhnblog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 评论实体，关联用户和文章
 */
@TableName("comments")  // 指定数据库表名
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    @TableId(type = IdType.AUTO)  // 主键，自增策略
    private Long id;

    @TableField("content")  // 对应数据库字段 content
    private String content;

    @TableField(value = "created_at", fill = FieldFill.INSERT)  // 插入时自动填充时间
    private LocalDateTime createdAt;

    // 外键字段：存储关联的用户ID和文章ID
    @TableField("user_id")
    private Long userId;

    @TableField("post_id")
    private Long postId;

    // 非数据库字段：关联的用户和文章对象（需手动查询填充）
    @TableField(exist = false)
    private User user;

    @TableField(exist = false)
    private Article article;
}