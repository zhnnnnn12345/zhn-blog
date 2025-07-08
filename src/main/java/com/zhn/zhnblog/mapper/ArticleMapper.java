package com.zhn.zhnblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.vo.ArticleVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
    // 查询文章详情（关联作者、分类、标签）
    @Select("SELECT " +
            "p.id AS id, " +
            "p.title AS title, " +
            "p.content AS content, " +
            "SUBSTRING(p.content, 1, 200) AS summary, " +
            "u.username AS authorName, " +
            "GROUP_CONCAT(DISTINCT c.name) AS categoryNames, " +
            "GROUP_CONCAT(DISTINCT t.name) AS tagNames, " +
            "p.created_at AS createTime, " +
            "IFNULL(pv.view_count, 0) AS viewCount " +
            "FROM posts p " +
            "LEFT JOIN users u ON p.user_id = u.id " +
            "LEFT JOIN post_categories pc ON p.id = pc.post_id " +
            "LEFT JOIN categories c ON pc.category_id = c.id " +
            "LEFT JOIN post_tags pt ON p.id = pt.post_id " +
            "LEFT JOIN tags t ON pt.tag_id = t.id " +
            "LEFT JOIN post_views pv ON p.id = pv.post_id " +
            "WHERE p.id = #{id} " +
            "GROUP BY p.id")
    ArticleVo selectArticleVoById(Long id);
}