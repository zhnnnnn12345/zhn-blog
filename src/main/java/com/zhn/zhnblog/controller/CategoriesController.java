package com.zhn.zhnblog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.annotation.RequireRole;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.entity.Category;
import com.zhn.zhnblog.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoriesController {

    private final CategoryService categoryService;

    /**
     * 分页获取分类列表
     */
    @GetMapping
    public Result listCategories(@RequestParam(defaultValue = "1") Integer pageNum,
                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Category> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Category::getId);  // 按ID倒序
        Page<Category> categoryPage = categoryService.pageCategories(page, wrapper);
        return Result.success(categoryPage);
    }

    /**
     * 获取单个分类详情（包含其下的文章列表）
     */
    @GetMapping("/{id}")
    public Result getCategory(@PathVariable Long id) {
        Category category = categoryService.getCategoryWithArticles(id);
        if (category == null) {
            return Result.error(ResultCode.NOT_FOUND, "分类不存在");
        }
        return Result.success(category);
    }

    /**
     * 创建分类
     */
    @PostMapping
    @RequireRole("ROLE_ADMIN")
    public Result createCategory(@Valid @RequestBody Category category) {
        // 检查名称是否重复
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getName, category.getName());
        if (categoryService.count(wrapper) > 0) {
            return Result.error(ResultCode.BAD_REQUEST, "分类名称已存在");
        }
        boolean saved = categoryService.saveCategory(category);
        if (saved) {
            return Result.success(category);
        } else {
            return Result.error(ResultCode.INTERNAL_ERROR, "创建失败");
        }
    }

    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result updateCategory(@PathVariable Long id,
                                 @Valid @RequestBody Category category) {
        Category existCategory = categoryService.getById(id);
        if (existCategory == null) {
            return Result.error(ResultCode.NOT_FOUND, "分类不存在");
        }
        // 如果修改了名称，检查新名称是否已被其他分类占用
        if (!existCategory.getName().equals(category.getName())) {
            LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Category::getName, category.getName());
            if (categoryService.count(wrapper) > 0) {
                return Result.error(ResultCode.BAD_REQUEST, "分类名称已存在");
            }
        }
        category.setId(id);
        boolean updated = categoryService.updateCategory(category);
        if (updated) {
            return Result.success(category);
        } else {
            return Result.error(ResultCode.INTERNAL_ERROR, "更新失败");
        }
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result deleteCategory(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        if (category == null) {
            return Result.error(ResultCode.NOT_FOUND, "分类不存在");
        }
        // 检查该分类下是否还有文章
        long articleCount = categoryService.countArticlesByCategoryId(id); // 需在 Service 中添加此方法
        if (articleCount > 0) {
            return Result.error(ResultCode.BAD_REQUEST, "该分类下还有文章，请先移除文章关联");
        }
        boolean removed = categoryService.removeCategory(id);
        if (removed) {
            return Result.success();
        } else {
            return Result.error(ResultCode.NOT_FOUND, "删除失败");
        }
    }

    /**
     * 获取某分类下的所有文章（分页）
     */
    @GetMapping("/{id}/articles")
    public Result getCategoryArticles(@PathVariable Long id,
                                      @RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize) {
        Category category = categoryService.getById(id);
        if (category == null) {
            return Result.error(ResultCode.NOT_FOUND, "分类不存在");
        }
        Page<Article> page = new Page<>(pageNum, pageSize);
        Page<Article> articlePage = categoryService.getArticlesByCategoryId(id, page);
        return Result.success(articlePage);
    }
}