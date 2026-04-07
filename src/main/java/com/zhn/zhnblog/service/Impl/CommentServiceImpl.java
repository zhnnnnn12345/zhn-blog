package com.zhn.zhnblog.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.utils.UserContext;
import com.zhn.zhnblog.dto.request.CommentCreateDTO;
import com.zhn.zhnblog.dto.request.CommentQueryDTO;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.entity.Comment;
import com.zhn.zhnblog.entity.User;
import com.zhn.zhnblog.mapper.CommentMapper;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.AuthService;
import com.zhn.zhnblog.service.CommentService;
import com.zhn.zhnblog.service.UserService;
import com.zhn.zhnblog.vo.CommentVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.rsocket.RSocketProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private AuthService authService;
    @Autowired
    private ArticleService articleService;
    @Autowired
    private UserService userService;
    @Autowired
    private CommentMapper commentMapper;

    // 发表评论
    @Override
    @Transactional
    public Result createComment(CommentCreateDTO dto) {
        // 1. 获取当前登录用户ID
        Long currentUserId = authService.getCurrentUserId();
        if (currentUserId == null) {
            return Result.error(ResultCode.NOT_FOUND,"请先登录");
        }

        // 2. 检查文章是否存在且已发布（假设文章表有 status 字段，若没有则只检查存在性）
        Article article = articleService.getById(dto.getPostId());
        if (article == null) {
            return Result.error(ResultCode.NOT_FOUND,"文章不存在");
        }
        // 可选：检查文章是否已发布（如果文章有 status 字段）
        // if (article.getStatus() != Article.STATUS_PUBLISHED) {
        //     throw new BusinessException("文章未发布，暂不能评论");
        // }

        // 3. 构建评论实体
        Comment comment = Comment.builder()
                .content(dto.getContent())
                .userId(currentUserId)
                .postId(dto.getPostId())
                .build();
        save(comment);

        // 4. 返回VO（包含作者信息）
        return Result.success("评论成功");
    }

    // 删除评论
    @Override
    @Transactional
    public Result deleteComment(Long commentId) {
        Comment comment = getById(commentId);
        if (comment == null) {
            return Result.error(ResultCode.NOT_FOUND,"评论不存在");
        }

        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId == null) {
            return Result.error(ResultCode.NOT_FOUND,"请先登陆");
        }

        // 只有作者本人或管理员可删除
        if (!comment.getUserId().equals(currentUserId) && !UserContext.isAdmin()) {
            return Result.error(ResultCode.UNAUTHORIZED,"只有作者或管理员可删除");
        }

        removeById(commentId);
        return Result.success("删除成功");
    }

    // 分页查看评论
    @Override
    public Page<CommentVO> listCommentsByPostId(CommentQueryDTO queryDTO) {
        Long postId = queryDTO.getPostId();
        if (postId == null) {
            // 返回空分页，避免前端报错
            return new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        }

        Page<Comment> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getPostId, postId)
                .orderByDesc(Comment::getCreatedAt);
        Page<Comment> commentPage = page(page, wrapper);

        List<CommentVO> voList = commentPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        Page<CommentVO> result = new Page<>();
        result.setTotal(commentPage.getTotal());
        result.setRecords(voList);
        result.setCurrent(commentPage.getCurrent());
        result.setSize(commentPage.getSize());
        return result;
    }

    @Override
    public Page<CommentVO> listComments(Page<Comment> page, Long articleId, Long userId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        if (articleId != null) {
            wrapper.eq(Comment::getPostId, articleId);
        }
        if (userId != null) {
            wrapper.eq(Comment::getUserId, userId);
        }
        wrapper.orderByDesc(Comment::getCreatedAt);
        Page<Comment> commentPage = commentMapper.selectPage(page, wrapper);

        // 批量查询用户信息
        List<Long> userIds = commentPage.getRecords().stream()
                .map(Comment::getUserId)
                .distinct()
                .collect(Collectors.toList());
        final Map<Long, String> userNames;
        if (!userIds.isEmpty()) {
            List<User> users = userService.listByIds(userIds);
            userNames = users.stream().collect(Collectors.toMap(User::getId, User::getUsername));
        } else {
            userNames = Collections.emptyMap();
        }

        // 批量查询文章信息
        List<Long> articleIds = commentPage.getRecords().stream()
                .map(Comment::getPostId)
                .distinct()
                .collect(Collectors.toList());
        final Map<Long, String> articleTitles;
        if (!articleIds.isEmpty()) {
            List<Article> articles = articleService.listByIds(articleIds);
            articleTitles = articles.stream().collect(Collectors.toMap(Article::getId, Article::getTitle));
        } else {
            articleTitles = Collections.emptyMap();
        }

        // 转换为 VO
        List<CommentVO> voList = commentPage.getRecords().stream()
                .map(comment -> {
                    CommentVO vo = new CommentVO();
                    BeanUtils.copyProperties(comment, vo);
                    vo.setCreatedAt(comment.getCreatedAt());
                    vo.setAuthorName(userNames.get(comment.getUserId()));
                    vo.setArticleTitle(articleTitles.get(comment.getPostId()));
                    return vo;
                })
                .collect(Collectors.toList());

        Page<CommentVO> resultPage = new Page<>(commentPage.getCurrent(), commentPage.getSize());
        resultPage.setTotal(commentPage.getTotal());
        resultPage.setRecords(voList);
        return resultPage;
    }

    /**
     * 单个评论转 VO
     */
    private CommentVO convertToVO(Comment comment) {
        CommentVO vo = new CommentVO();
        BeanUtils.copyProperties(comment, vo);

        // 填充作者信息
        User author = userService.getById(comment.getUserId());
        if (author != null) {
            vo.setAuthorName(author.getUsername());
            vo.setAuthorAvatar(author.getAvatar()); // 如果 User 有 avatar 字段
        }
        return vo;
    }
}
