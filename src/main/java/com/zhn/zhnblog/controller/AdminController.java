package com.zhn.zhnblog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.annotation.RequireRole;
import com.zhn.zhnblog.common.utils.UserContext;
import com.zhn.zhnblog.dto.*;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.entity.Category;
import com.zhn.zhnblog.entity.Comment;
import com.zhn.zhnblog.entity.Tag;
import com.zhn.zhnblog.service.*;
import com.zhn.zhnblog.vo.ArticleVO;
import com.zhn.zhnblog.vo.CommentVO;
import com.zhn.zhnblog.vo.DashboardVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final ArticleService articleService;
    private final CommentService commentService;
    private final CategoryService categoryService;   // 新增
    private final TagService tagService;             // 新增

    // ==================== 用户管理 ====================

    /**
     * 获取所有用户列表
     */
    @GetMapping("/users")
    @RequireRole("ROLE_ADMIN")
    public Result listAllUsers() {
        return Result.success(userService.listAllUsers());
    }

    /**
     * 修改用户角色
     */
    @PutMapping("/users/role")
    @RequireRole("ROLE_ADMIN")
    public Result updateUserRole(@RequestBody @Valid UserRoleUpdateDTO dto) {
        userService.updateUserRole(dto);
        return Result.success();  // 无数据返回时使用无参 success()
    }

    /**
     * 删除用户（物理删除，谨慎使用）
     */
    @DeleteMapping("/users/{userId}")
    @RequireRole("ROLE_ADMIN")
    public Result deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return Result.success();
    }

    // 可选：禁用/启用用户（需要表中有 enabled 字段）
    // @PutMapping("/users/{userId}/status")
    // @RequireRole("ADMIN")
    // public Result toggleUserStatus(@PathVariable Long userId, @RequestParam Boolean enabled) {
    //     userService.toggleUserStatus(userId, enabled);
    //     return Result.success();
    // }

    // ==================== 系统统计 ====================
    @GetMapping("/dashboard")
    @RequireRole("ROLE_ADMIN")
    public Result getDashboardStats() {
        DashboardVO vo = new DashboardVO();
        vo.setTotalUsers(userService.count());
        vo.setTotalArticles(articleService.count());
        vo.setTotalComments(commentService.count());
        vo.setTodayVisits(0L);
        return Result.success(vo);
    }

    // ==================== 文章管理 ====================
    /**
     * 分页获取所有文章（管理员视角，可查看所有用户的文章）
     */
    @GetMapping("/articles")
    @RequireRole("ROLE_ADMIN")
    public Result listAllArticles(@RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize,
                                  @RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) Long categoryId,
                                  @RequestParam(required = false) Long tagId) {
        Page<ArticleVO> page = articleService.listArticles(new Page<>(pageNum, pageSize), keyword, categoryId, tagId);
        return Result.success(page);
    }

    /**
     * 获取单篇文章详情（管理员视角）
     */
    @GetMapping("/articles/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result getArticleDetail(@PathVariable Long id) {
        ArticleVO articleVO = articleService.getArticleDetail(id);
        if (articleVO == null) {
            return Result.error(ResultCode.NOT_FOUND, "文章不存在");
        }
        return Result.success(articleVO);
    }

    /**
     * 管理员创建文章（可选，一般管理员也可直接使用普通用户的创建接口，但这里独立出来）
     */
    @PostMapping("/articles")
    @RequireRole("ROLE_ADMIN")
    public Result createArticle(@RequestBody @Valid ArticleDTO articleDTO) {
        // 管理员创建文章时可指定用户ID（如果有此需求，可在DTO中添加userId字段）
        // 假设默认使用当前管理员ID，或直接调用普通创建逻辑
        Article article = new Article();
        BeanUtils.copyProperties(articleDTO, article);
        article.setUserId(UserContext.getCurrentUserId()); // 需要获取当前管理员ID
        ArticleVO saved = articleService.saveArticle(article, articleDTO.getCategoryIds(), articleDTO.getTagIds());
        return Result.success(saved);
    }

    /**
     * 管理员更新任意文章
     */
    @PutMapping("/articles/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result updateArticle(@PathVariable Long id, @RequestBody @Valid ArticleDTO articleDTO) {
        Article article = new Article();
        BeanUtils.copyProperties(articleDTO, article);
        ArticleVO updated = articleService.updateArticle(id, article, articleDTO.getCategoryIds(), articleDTO.getTagIds());
        return Result.success(updated);
    }

    /**
     * 管理员删除任意文章
     */
    @DeleteMapping("/articles/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.success();
    }

    // ==================== 分类管理 ====================
    /**
     * 获取所有分类（不分页，供下拉框使用）
     */
    @GetMapping("/categories")
    @RequireRole("ROLE_ADMIN")
    public Result listAllCategories() {
        return Result.success(categoryService.listWithArticleCount());
    }

    /**
     * 创建分类
     */
    @PostMapping("/categories")
    @RequireRole("ROLE_ADMIN")
    public Result createCategory(@RequestBody @Valid Category category) {
        // 检查名称是否重复
        if (categoryService.existsByName(category.getName())) {
            return Result.error(ResultCode.BAD_REQUEST, "分类名称已存在");
        }
        boolean saved = categoryService.save(category);
        return saved ? Result.success(category) : Result.error(ResultCode.INTERNAL_ERROR, "创建失败");
    }

    /**
     * 更新分类
     */
    @PutMapping("/categories/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result updateCategory(@PathVariable Long id, @RequestBody @Valid Category category) {
        Category exist = categoryService.getById(id);
        if (exist == null) {
            return Result.error(ResultCode.NOT_FOUND, "分类不存在");
        }
        // 如果名称改变，检查新名称是否被占用
        if (!exist.getName().equals(category.getName()) && categoryService.existsByName(category.getName())) {
            return Result.error(ResultCode.BAD_REQUEST, "分类名称已存在");
        }
        category.setId(id);
        boolean updated = categoryService.updateById(category);
        return updated ? Result.success(category) : Result.error(ResultCode.INTERNAL_ERROR, "更新失败");
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/categories/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result deleteCategory(@PathVariable Long id) {
        Category exist = categoryService.getById(id);
        if (exist == null) {
            return Result.error(ResultCode.NOT_FOUND, "分类不存在");
        }
        // 检查该分类下是否还有文章
        long articleCount = categoryService.countArticlesByCategoryId(id);
        if (articleCount > 0) {
            return Result.error(ResultCode.BAD_REQUEST, "该分类下还有文章，无法删除");
        }
        boolean removed = categoryService.removeById(id);
        return removed ? Result.success() : Result.error(ResultCode.INTERNAL_ERROR, "删除失败");
    }

    // ==================== 标签管理 ====================
    /**
     * 获取所有标签（不分页）
     */
    @GetMapping("/tags")
    @RequireRole("ROLE_ADMIN")
    public Result listAllTags() {
        return Result.success(tagService.listWithArticleCount());
    }

    /**
     * 创建标签
     */
    @PostMapping("/tags")
    @RequireRole("ROLE_ADMIN")
    public Result createTag(@RequestBody @Valid Tag tag) {
        if (tagService.existsByName(tag.getName())) {
            return Result.error(ResultCode.BAD_REQUEST, "标签名称已存在");
        }
        boolean saved = tagService.save(tag);
        return saved ? Result.success(tag) : Result.error(ResultCode.INTERNAL_ERROR, "创建失败");
    }

    /**
     * 更新标签
     */
    @PutMapping("/tags/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result updateTag(@PathVariable Long id, @RequestBody @Valid Tag tag) {
        Tag exist = tagService.getById(id);
        if (exist == null) {
            return Result.error(ResultCode.NOT_FOUND, "标签不存在");
        }
        if (!exist.getName().equals(tag.getName()) && tagService.existsByName(tag.getName())) {
            return Result.error(ResultCode.BAD_REQUEST, "标签名称已存在");
        }
        tag.setId(id);
        boolean updated = tagService.updateById(tag);
        return updated ? Result.success(tag) : Result.error(ResultCode.INTERNAL_ERROR, "更新失败");
    }

    /**
     * 删除标签
     */
    @DeleteMapping("/tags/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result deleteTag(@PathVariable Long id) {
        Tag exist = tagService.getById(id);
        if (exist == null) {
            return Result.error(ResultCode.NOT_FOUND, "标签不存在");
        }
        long articleCount = tagService.countArticlesByTagId(id);
        if (articleCount > 0) {
            return Result.error(ResultCode.BAD_REQUEST, "该标签下还有文章，无法删除");
        }
        boolean removed = tagService.removeById(id);
        return removed ? Result.success() : Result.error(ResultCode.INTERNAL_ERROR, "删除失败");
    }

    // ==================== 评论管理 ====================
    /**
     * 分页获取所有评论（管理员视角）
     */
    @GetMapping("/comments")
    @RequireRole("ROLE_ADMIN")
    public Result listAllComments(@RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize,
                                  @RequestParam(required = false) Long articleId,
                                  @RequestParam(required = false) Long userId) {
        Page<Comment> page = new Page<>(pageNum, pageSize);
        Page<CommentVO> commentPage = commentService.listComments(page, articleId, userId);
        return Result.success(commentPage);
    }

    /**
     * 删除任意评论
     */
    @DeleteMapping("/comments/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success();
    }
}