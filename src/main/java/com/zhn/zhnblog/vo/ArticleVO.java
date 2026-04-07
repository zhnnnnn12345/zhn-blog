package com.zhn.zhnblog.vo;

import lombok.Data;

import java.time.LocalDateTime;

// 返回给前端的视图对象（vo）
@Data
public class ArticleVO {
    private Long id;
    private String title;
    private String content;
    private String summary;         // 摘要（可能由实体的 content 截取）
    private String userName;      // 作者用户名（关联用户表）
    private String categoryNames;   // 分类名称（关联分类表）
    private String tagNames;        // 标签名称（关联标签表）
    private LocalDateTime createTime; // 格式化后的创建时间
}
