package com.zhn.zhnblog.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.entity.Category;
import com.zhn.zhnblog.entity.relation.PostCategory;
import com.zhn.zhnblog.mapper.ArticleMapper;
import com.zhn.zhnblog.mapper.CategoryMapper;
import com.zhn.zhnblog.mapper.PostCategoryMapper;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.CategoryService;
import com.zhn.zhnblog.service.PostCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 分类服务实现
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final PostCategoryMapper postCategoryMapper;
    private final ArticleService articleService; // 仅用于获取文章详情（批量查询）
    private final ArticleMapper articleMapper;   // 新增：用于分页查询分类下的文章
    private final PostCategoryService postCategoryService;

    @Override
    public Page<Category> pageCategories(Page<Category> page, LambdaQueryWrapper<Category> wrapper) {
        return categoryMapper.selectPage(page, wrapper);
    }

    @Override
    public Category getCategoryWithArticles(Long id) {
        // 查询分类基本信息
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            return null;
        }

        // 查询该分类下的所有文章
        List<Long> articleIds = postCategoryMapper.selectPostIdsByCategoryId(id);
        if (!articleIds.isEmpty()) {
            List<Article> articles = articleService.listByIds(articleIds);
            // 如果需要按创建时间倒序，可以排序
            articles.sort((a1, a2) -> a2.getCreatedAt().compareTo(a1.getCreatedAt()));
            category.setArticles(articles);
        }
        return category;
    }

    @Override
    public boolean saveCategory(Category category) {
        return categoryMapper.insert(category) > 0;
    }

    @Override
    public boolean updateCategory(Category category) {
        return categoryMapper.updateById(category) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeCategory(Long id) {
        // 先删除关联表中的记录
        postCategoryMapper.deleteByCategoryId(id);
        // 再删除分类本身
        return categoryMapper.deleteById(id) > 0;
    }

    @Override
    public Page<Article> getArticlesByCategoryId(Long categoryId, Page<Article> page) {
        // 直接调用 ArticleMapper 的自定义分页方法，返回的 page 对象已包含 total 和 records
        return articleMapper.selectArticlesByCategoryId(page, categoryId);
    }

    @Override
    public long countArticlesByCategoryId(Long categoryId) {
        return articleMapper.countByCategoryId(categoryId);
    }

    public boolean existsByName(String name) {
        return lambdaQuery().eq(Category::getName, name).exists();
    }

    @Override
    public List<Category> listWithArticleCount() {
        // 1. 查询所有分类
        List<Category> categories = this.list();
        if (categories.isEmpty()) {
            return categories;
        }

        // 2. 批量获取每个分类下的文章数量
        List<Long> categoryIds = categories.stream()
                .map(Category::getId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<PostCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(PostCategory::getCategoryId, categoryIds);
        List<PostCategory> postCategories = postCategoryService.list(wrapper);

        Map<Long, Integer> countMap = postCategories.stream()
                .collect(Collectors.groupingBy(
                        PostCategory::getCategoryId,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        // 3. 填充文章数量到每个分类对象
        for (Category category : categories) {
            category.setArticleCount(countMap.getOrDefault(category.getId(), 0));
        }
        return categories;
    }
}