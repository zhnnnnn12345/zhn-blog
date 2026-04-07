package com.zhn.zhnblog.dto.request;

import lombok.Data;

@Data
public class CommentQueryDTO {
    private Long postId;          // 文章ID（必须）
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
