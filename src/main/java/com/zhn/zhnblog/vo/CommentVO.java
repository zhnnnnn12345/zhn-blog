package com.zhn.zhnblog.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentVO {
    private Long id;
    private String content;
    private LocalDateTime createdAt;
    private Long userId;
    private String authorName;      // 评论者昵称
    private String authorAvatar;    // 头像（可选）
    private Long postId;
    private String articleTitle;   // 新增
}