package com.zhn.zhnblog.entity.relation;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@TableName("post_tags")
@AllArgsConstructor
@NoArgsConstructor
public class PostTag {

    @TableField("post_id")
    private Long articleId;
    @TableField("tag_id")
    private Long tagId;


}
