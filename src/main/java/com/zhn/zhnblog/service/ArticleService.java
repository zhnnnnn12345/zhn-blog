package com.zhn.zhnblog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.vo.ArticleVO;

import java.util.List;

public interface ArticleService extends IService<Article> {

    /**
     * 分页查询文章（支持关键词、分类、标签筛选）
     */
    Page<ArticleVO> listArticles(Page<Article> page, String keyword, Long categoryId, Long tagId);

    /**
     * 保存文章（含分类、标签关联）
     */
    ArticleVO saveArticle(Article article, List<Long> categoryIds, List<Long> tagIds);

    /**
     * 更新文章（含分类、标签关联）
     */
    ArticleVO updateArticle(Long id, Article article, List<Long> categoryIds, List<Long> tagIds);

    /**
     * 删除文章
     */
    void deleteArticle(Long id);

    /**
     * 获取文章详情
     */
    ArticleVO getArticleDetail(Long id);

    /**
     * 获取当前用户文章列表
     */
    Page<ArticleVO> listUserArticles(Long userId, Integer pagenum, Integer size);

}