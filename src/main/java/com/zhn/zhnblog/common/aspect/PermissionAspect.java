package com.zhn.zhnblog.common.aspect;


import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.annotation.CheckOwnership;
import com.zhn.zhnblog.common.annotation.RequireRole;
import com.zhn.zhnblog.common.utils.UserContext;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.entity.Comment;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

// 创建权限切面
@Aspect
@Component
@RequiredArgsConstructor
public class PermissionAspect {

    private final ArticleService articleService;
    private final CommentService commentService;

    /**
     * 处理 @RequireLogin 注解（环绕通知）
     */
    @Around("@annotation(com.zhn.zhnblog.common.annotation.RequireLogin)")
    public Object checkLogin(ProceedingJoinPoint joinPoint) throws Throwable {
        if (UserContext.getCurrentUserId() == null) {
            return Result.error(ResultCode.USER_NOT_EXIST,"请先登陆"); // 直接返回统一错误响应
        }
        return joinPoint.proceed(); // 校验通过，继续执行目标方法
    }

    /**
     * 处理 @RequireRole 注解（环绕通知）
     */
    @Around("@annotation(requireRole)")
    public Object checkRole(ProceedingJoinPoint joinPoint, RequireRole requireRole) throws Throwable {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            return Result.error(ResultCode.USER_NOT_EXIST,"请先登录");
        }
        String currentRole = UserContext.getCurrentUserRole();
        if (currentRole == null) {
            return Result.error(ResultCode.NOT_FOUND,"无法获取用户角色");
        }
        // 判断当前角色是否在允许的角色列表中
        boolean allowed = Arrays.asList(requireRole.value()).contains(currentRole);
        if (!allowed) {
            return Result.error(ResultCode.UNAUTHORIZED,"权限不足，需要角色" + Arrays.toString(requireRole.value()));
        }
        return joinPoint.proceed();
    }

    /**
     * 处理 @CheckOwnership 注解（环绕通知）
     */
    @Around("@annotation(checkOwnership)")
    public Object checkOwnership(ProceedingJoinPoint joinPoint, CheckOwnership checkOwnership) throws Throwable {
        Long currentUserId = UserContext.getCurrentUserId();
        if (currentUserId == null) {
            return Result.error(ResultCode.USER_NOT_EXIST,"用户不存在，请先登陆");
        }
        // 如果是管理员，直接放行
        if (UserContext.isAdmin()) {
            return joinPoint.proceed();
        }

        // 获取资源ID
        Object[] args = joinPoint.getArgs();
        int resourceIdIndex = checkOwnership.resourceIdIndex();
        if (resourceIdIndex >= args.length) {
            return Result.error(ResultCode.INTERNAL_ERROR,"资源ID参数索引超出范围");
        }
        Object resourceIdObj = args[resourceIdIndex];
        if (resourceIdObj == null) {
            return Result.error(ResultCode.NOT_FOUND,"资源ID不能为空");
        }
        Long resourceId;
        try {
            resourceId = Long.valueOf(resourceIdObj.toString());
        } catch (NumberFormatException e) {
            return Result.error(ResultCode.BAD_REQUEST,"资源ID格式错误");
        }

        // 根据资源类型获取拥有者ID
        Long ownerId = getOwnerId(checkOwnership.resourceType(), resourceId);
        if (ownerId == null) {
            return Result.error(ResultCode.NOT_FOUND,"资源不存在或无法获取所有者");
        }
        if (!currentUserId.equals(ownerId)) {
            return Result.error(ResultCode.UNAUTHORIZED,"无权操作，只有作者本人或管理员可以执行此操作");
        }

        return joinPoint.proceed();
    }

    private Long getOwnerId(String resourceType, Long resourceId) {
        switch (resourceType) {
            case "article":
                Article article = articleService.getById(resourceId);
                if (article == null) {
                    return null; // 返回 null，由上层处理为错误响应
                }
                return article.getUserId();
            case "comment":
                Comment comment = commentService.getById(resourceId);
                if (comment == null) {
                    return null;
                }
                return comment.getUserId();
            default:
                return null;
        }
    }
}
