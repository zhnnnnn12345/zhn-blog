package com.zhn.zhnblog.controller;

import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.annotation.RequireLogin;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.AuthService;
import com.zhn.zhnblog.vo.ArticleVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserArticleController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private AuthService authService;

    /**
     * 获取当前登录用户的文章列表（分页）
     */
    @GetMapping("/articles")
    @RequireLogin
    public Result getUserArticles(@RequestParam(defaultValue = "1") Integer pagenum,
                                  @RequestParam(defaultValue = "10") Integer size) {
        Long userId = authService.getCurrentUserId();
        Page<ArticleVO> page = articleService.listUserArticles(userId, pagenum, size);
        return Result.success(page);
    }
}