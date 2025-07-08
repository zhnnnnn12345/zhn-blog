package com.zhn.zhnblog.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

// 接受来自前端的dto(数据对象)
@Data
public class ArticleDTO {
    private String title;
    private String content;
    private List<Long> categoryIds;
    private List<Long> tagIds;

    // 数据校验
    @NotNull(message = "标题不能为空")
    @Size(min = 3, max = 100, message = "标题长度需在3-100个字符之间")
    public String getTitle() {
        return title;
    }

    @NotNull(message = "内容不能为空")
    @Size(min = 10, message = "内容长度至少10个字符")
    public String getContent() {
        return content;
    }
}