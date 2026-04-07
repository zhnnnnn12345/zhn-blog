package com.zhn.zhnblog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.dto.request.CommentCreateDTO;
import com.zhn.zhnblog.dto.request.CommentQueryDTO;
import com.zhn.zhnblog.entity.Comment;
import com.zhn.zhnblog.vo.CommentVO;
import org.springframework.stereotype.Service;

@Service
public interface CommentService extends IService<Comment> {
    /**
     * 发表评论
     */
    Result createComment(CommentCreateDTO dto);

    /**
     * 删除评论（物理删除）
     */
    Result deleteComment(Long commentId);

    /**
     * 获取文章评论列表（分页）
     */
    Page<CommentVO> listCommentsByPostId(CommentQueryDTO queryDTO);

    Page<CommentVO> listComments(Page<Comment> page, Long articleId, Long userId);
}
