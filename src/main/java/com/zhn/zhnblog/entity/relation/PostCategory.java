package com.zhn.zhnblog.entity.relation;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@TableName("post_categories")
@AllArgsConstructor
@NoArgsConstructor
public class PostCategory {

    @TableField("post_id")
    private Long articleId;
    @TableField("category_id")
    private Long categoryId;

}
