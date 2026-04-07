package com.zhn.zhnblog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.annotation.CheckOwnership;
import com.zhn.zhnblog.common.annotation.RequireLogin;
import com.zhn.zhnblog.dto.ArticleDTO;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.AuthService;
import com.zhn.zhnblog.vo.ArticleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/articles")
public class ArticleController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private AuthService authService;

    // 公开接口：无需登录
    @GetMapping
    public Result listArticles(@RequestParam(defaultValue = "1") Integer pagenum,
                               @RequestParam(defaultValue = "10") Integer size,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false) Long tagId) {  // 新增标签筛选

        Page<Article> page = new Page<>(pagenum, size);
        Page<ArticleVO> articleVOPage = articleService.listArticles(page, keyword, categoryId, tagId);
        return Result.success(articleVOPage);
    }

    @PostMapping
    @RequireLogin
    public Result addArticle(@RequestBody ArticleDTO articleDTO) {
        Long userId = authService.getCurrentUserId();
        Article article = new Article();
        BeanUtils.copyProperties(articleDTO, article);
        article.setUserId(userId);
        ArticleVO saved = articleService.saveArticle(article, articleDTO.getCategoryIds(), articleDTO.getTagIds());
        return Result.success(saved);
    }

    @PutMapping("/{id}")
    @RequireLogin
    @CheckOwnership(resourceType = "article", resourceIdIndex = 0)
    public Result updateArticle(@PathVariable Long id, @RequestBody ArticleDTO articleDTO) {
        Article article = new Article();
        BeanUtils.copyProperties(articleDTO, article);
        ArticleVO updated = articleService.updateArticle(id, article, articleDTO.getCategoryIds(), articleDTO.getTagIds());
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    @RequireLogin
    @CheckOwnership(resourceType = "article", resourceIdIndex = 0)
    public Result deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result getArticle(@PathVariable Long id) {
        ArticleVO articleVo = articleService.getArticleDetail(id);
        if (articleVo == null) {
            return Result.error(ResultCode.NOT_FOUND, "文章不存在");
        }
        return Result.success(articleVo);
    }


}