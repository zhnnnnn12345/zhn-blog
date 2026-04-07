package com.zhn.zhnblog.controller;

import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.CommentService;
import com.zhn.zhnblog.service.UserService;
import com.zhn.zhnblog.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final UserService userService;
    private final ArticleService articleService;
    private final CommentService commentService;

    @GetMapping("/public")
    public Result getPublicStats() {
        DashboardVO vo = new DashboardVO();
        vo.setTotalArticles(articleService.count());
        vo.setTotalComments(commentService.count());
        vo.setTotalUsers(userService.count());
        vo.setTodayVisits(0L);
        return Result.success(vo);
    }
}