package com.zhn.zhnblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.entity.Category;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public interface CategoryService extends IService<Category> {

    /**
     * 分页查询分类
     */
    Page<Category> pageCategories(Page<Category> page, LambdaQueryWrapper<Category> wrapper);

    /**
     * 根据 ID 获取分类，并填充其文章列表
     */
    Category getCategoryWithArticles(Long id);

    /**
     * 保存分类
     */
    boolean saveCategory(Category category);

    /**
     * 更新分类
     */
    boolean updateCategory(Category category);

    /**
     * 删除分类（同时清理关联关系）
     */
    boolean removeCategory(Long id);

    /**
     * 根据分类 ID 分页获取文章列表
     */
    Page<Article> getArticlesByCategoryId(Long categoryId, Page<Article> page);

    /**
     * 统计某分类下的文章数量
     */
    long countArticlesByCategoryId(Long categoryId);

    boolean existsByName(String name);

    /**
     * 获取所有分类，并填充每个分类下的文章数量
     */
    List<Category> listWithArticleCount();
}
