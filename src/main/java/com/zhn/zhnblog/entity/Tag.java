package com.zhn.zhnblog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 标签实体
 */
@TableName("tags")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tag {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("name")
    private String name;

    // 非数据库字段：关联的文章列表（需手动查询）
    @TableField(exist = false)
    private List<Article> articles;

    // 非数据库字段：文章总数
    @TableField(exist = false)
    private Integer articleCount;
}