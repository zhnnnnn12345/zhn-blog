package com.zhn.zhnblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhn.zhnblog.entity.relation.PostTag;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PostTagMapper extends BaseMapper<PostTag> {

    /**
     * 根据标签 ID 查询关联的文章 ID 列表
     */
    @Select("SELECT post_id FROM post_tags WHERE tag_id = #{tagId}")
    List<Long> selectPostIdsByTagId(@Param("tagId") Long tagId);

    /**
     * 根据标签 ID 删除所有关联记录
     */
    @Delete("DELETE FROM post_tags WHERE tag_id = #{tagId}")
    int deleteByTagId(@Param("tagId") Long tagId);

}
