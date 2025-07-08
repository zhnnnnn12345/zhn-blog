package com.zhn.zhnblog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.dto.ArticleDTO;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.UserService;
import com.zhn.zhnblog.vo.ArticleVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/articles")
public class ArticleController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private UserService userService;

    // 处理文章列表的分页查询请求
    @GetMapping
    public Result listArticles(@RequestParam(defaultValue = "1") Integer pagenum,
                               @RequestParam(defaultValue = "10") Integer size,
                               @RequestParam(required = false) String Keyword,
                               @RequestParam(required = false) Long categoryId) {

        Page<Article> page1 = new Page<>(pagenum, size);
        Result result = articleService.listArticles(page1, Keyword, categoryId);
        return result;
    }

    // 增加文章
    @PostMapping
    public Result addArticle(@RequestBody ArticleDTO articleDTO) {
        Long userid = userService.getCurrentUserId();
        Article article = new Article();
        BeanUtils.copyProperties(articleDTO, article);
        article.setUserId(userid);
        return articleService.saveArticle(article, articleDTO.getCategoryIds(), articleDTO.getTagIds());
    }

    // 更新文章
    @PutMapping("/{id}")
    public Result updateArticle(@PathVariable Long id, @RequestBody ArticleDTO articleDTO) {
        Article article = new Article();
        BeanUtils.copyProperties(articleDTO, article);
        return articleService.updateArticle(id, article, articleDTO.getCategoryIds(), articleDTO.getTagIds());
    }

    // 删除文章
    @DeleteMapping("/{id}")
    public Result deleteArticle(@PathVariable Long id) {

        return articleService.deleteArticle(id);
    }

    // 获取文章
    @GetMapping("/{id}")
    public Result getArticle(@PathVariable Long id) {
        ArticleVo articleVo = articleService.getArticleDetail(id);
        if (articleVo == null) {
            return Result.error(ResultCode.NOT_FOUND, "文章不存在");
        }
        // 增加浏览量（异步处理）
        // asyncService.incrementViewCount(id);
        return Result.success(articleVo);
    }
}
