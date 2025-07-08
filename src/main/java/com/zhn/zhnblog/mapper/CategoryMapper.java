package com.zhn.zhnblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhn.zhnblog.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    @Select("select c.* from categories c " +
            "join post_categories pc on c.id = pc.category_id " +
            "where pc.post_id = #{articleId}")
    List<Category> selectByArticleId(Long articleId);

}
