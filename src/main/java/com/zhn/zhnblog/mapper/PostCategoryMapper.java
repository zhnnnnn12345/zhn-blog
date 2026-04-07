package com.zhn.zhnblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhn.zhnblog.entity.relation.PostCategory;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 文章-分类关联表 Mapper
 */
@Mapper
public interface PostCategoryMapper extends BaseMapper<PostCategory> {

    /**
     * 根据分类 ID 查询关联的文章 ID 列表
     */
    @Select("SELECT post_id FROM post_categories WHERE category_id = #{categoryId}")
    List<Long> selectPostIdsByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 根据分类 ID 删除所有关联记录
     */
    @Delete("DELETE FROM post_categories WHERE category_id = #{categoryId}")
    int deleteByCategoryId(@Param("categoryId") Long categoryId);
}