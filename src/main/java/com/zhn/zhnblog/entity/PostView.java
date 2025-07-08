package com.zhn.zhnblog.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文章浏览量实体类
 */
@TableName("post_views")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostView {

    @TableId(value = "post_id", type = IdType.INPUT)  // 使用Post的ID作为主键
    private Long postId;

    @TableField("view_count")
    private Long viewCount;

    @TableField("last_updated")
    private LocalDateTime lastUpdated;

    // 非数据库字段：关联的文章对象（需手动查询填充）
    @TableField(exist = false)
    private Article article;
}