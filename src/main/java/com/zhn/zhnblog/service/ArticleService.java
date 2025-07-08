package com.zhn.zhnblog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.vo.ArticleVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ArticleService extends IService<Article> {

    Result saveArticle(Article article, List<Long> categoryIds, List<Long> tagIds);
    Result updateArticle(Long id, Article article, List<Long> categoryIds, List<Long> tagIds);
    ArticleVo getArticleDetail(Long id);
    Result deleteArticle(Long id);
    Result listArticles(Page<Article> page, String keyword, Long categoryId);

}
