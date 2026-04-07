package com.zhn.zhnblog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分类实体类
 */
@TableName("categories")  // MyBatis-Plus 表名映射
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    @TableId(type = IdType.AUTO)  // 主键自增
    private Long id;

    @TableField("name")  // 字段映射
    private String name;

    @TableField("description")
    private String description;

    // 非数据库字段：关联的文章列表（需手动查询）
    @TableField(exist = false)
    private List<Article> articles;

    // 非数据库字段，用于临时存储文章数量
    @TableField(exist = false)
    private Integer articleCount;
}