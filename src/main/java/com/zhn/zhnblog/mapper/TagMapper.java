package com.zhn.zhnblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhn.zhnblog.entity.Tag;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {

    @Select("select t.* from tags t " +
            "join post_tags pt on t.id = pt.tag_id " +
            "where pt.post_id = #{articleId}")
    List<Tag> selectByArticleId(Long articleId);

}
