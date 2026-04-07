    package com.zhn.zhnblog.mapper;

    import com.baomidou.mybatisplus.core.mapper.BaseMapper;
    import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
    import com.zhn.zhnblog.entity.Article;
    import com.zhn.zhnblog.vo.ArticleVO;
    import org.apache.ibatis.annotations.Mapper;
    import org.apache.ibatis.annotations.Param;
    import org.apache.ibatis.annotations.Select;

    @Mapper
    public interface ArticleMapper extends BaseMapper<Article> {
        /**
         * 根据文章ID查询详情（包含作者、分类名、标签名）
         * 优化：增加 GROUP_CONCAT 的长度限制，避免截断
         */
        @Select("SELECT " +
                "p.id AS id, " +
                "p.title AS title, " +
                "p.content AS content, " +
                "SUBSTRING(p.content, 1, 200) AS summary, " +
                "u.username AS userName, " +
                "GROUP_CONCAT(DISTINCT c.name ORDER BY c.id SEPARATOR ',') AS categoryNames, " +
                "GROUP_CONCAT(DISTINCT t.name ORDER BY t.id SEPARATOR ',') AS tagNames, " +
                "p.created_at AS createTime " +
                "FROM posts p " +
                "LEFT JOIN users u ON p.user_id = u.id " +
                "LEFT JOIN post_categories pc ON p.id = pc.post_id " +
                "LEFT JOIN categories c ON pc.category_id = c.id " +
                "LEFT JOIN post_tags pt ON p.id = pt.post_id " +
                "LEFT JOIN tags t ON pt.tag_id = t.id " +
                "WHERE p.id = #{id} " +
                "GROUP BY p.id, p.title, p.content, p.created_at")
        ArticleVO selectArticleVoById(@Param("id") Long id);

        /**
         * 分页查询文章，支持关键词、分类ID、标签ID的组合筛选
         * 使用 <script> 动态 SQL 拼接条件
         */
        @Select("<script>" +
                "SELECT a.* FROM posts a " +
                "<where>" +
                "   <if test='keyword != null and keyword != \"\"'>" +
                "       AND (a.title LIKE CONCAT('%', #{keyword}, '%') OR a.content LIKE CONCAT('%', #{keyword}, '%'))" +
                "   </if>" +
                "   <if test='categoryId != null'>" +
                "       AND EXISTS (SELECT 1 FROM post_categories pc WHERE pc.post_id = a.id AND pc.category_id = #{categoryId})" +
                "   </if>" +
                "   <if test='tagId != null'>" +
                "       AND EXISTS (SELECT 1 FROM post_tags pt WHERE pt.post_id = a.id AND pt.tag_id = #{tagId})" +
                "   </if>" +
                "</where>" +
                "ORDER BY a.created_at DESC" +
                "</script>")
        Page<Article> selectPageWithConditions(Page<Article> page,
                                               @Param("keyword") String keyword,
                                               @Param("categoryId") Long categoryId,
                                               @Param("tagId") Long tagId);

        /**
         * 根据分类 ID 分页查询文章
         */
        @Select("SELECT a.* FROM posts a " +
                "INNER JOIN post_categories pc ON a.id = pc.post_id " +
                "WHERE pc.category_id = #{categoryId} " +
                "ORDER BY a.created_at DESC")
        Page<Article> selectArticlesByCategoryId(Page<Article> page, @Param("categoryId") Long categoryId);

        /**
         * 统计某分类下的文章数量
         */
        @Select("SELECT COUNT(*) FROM posts a " +
                "INNER JOIN post_categories pc ON a.id = pc.post_id " +
                "WHERE pc.category_id = #{categoryId}")
        long countByCategoryId(@Param("categoryId") Long categoryId);

        /**
         * 根据标签 ID 分页查询文章
         */
        @Select("SELECT a.* FROM posts a " +
                "INNER JOIN post_tags pt ON a.id = pt.post_id " +
                "WHERE pt.tag_id = #{tagId} " +
                "ORDER BY a.created_at DESC")
        Page<Article> selectArticlesByTagId(Page<Article> page, @Param("tagId") Long tagId);

        /**
         * 统计某标签下的文章数量
         */
        @Select("SELECT COUNT(*) FROM posts a " +
                "INNER JOIN post_tags pt ON a.id = pt.post_id " +
                "WHERE pt.tag_id = #{tagId}")
        long countByTagId(@Param("tagId") Long tagId);
    }