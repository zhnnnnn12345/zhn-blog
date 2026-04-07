package com.zhn.zhnblog.controller;


import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.annotation.CheckOwnership;
import com.zhn.zhnblog.common.annotation.RequireLogin;
import com.zhn.zhnblog.dto.request.CommentCreateDTO;
import com.zhn.zhnblog.dto.request.CommentQueryDTO;
import com.zhn.zhnblog.service.CommentService;
import com.zhn.zhnblog.vo.CommentVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    // 发表评论：需要登录
    @PostMapping
    @RequireLogin
    public Result createComment(@RequestBody @Valid CommentCreateDTO dto) {
        return Result.success(commentService.createComment(dto));
    }

    // 删除评论：需要检查所有权
    @DeleteMapping("/{id}")
    @RequireLogin
    @CheckOwnership(resourceType = "comment", resourceIdIndex = 0)
    public Result deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success(null);
    }

    // 获取评论列表：公开
    @GetMapping
    public Result listComments(CommentQueryDTO queryDTO) {
        return Result.success(commentService.listCommentsByPostId(queryDTO));
    }



}
