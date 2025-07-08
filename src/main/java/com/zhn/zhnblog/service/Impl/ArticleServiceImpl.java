package com.zhn.zhnblog.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.entity.Category;
import com.zhn.zhnblog.entity.Tag;
import com.zhn.zhnblog.entity.User;
import com.zhn.zhnblog.entity.relation.PostCategory;
import com.zhn.zhnblog.entity.relation.PostTag;
import com.zhn.zhnblog.mapper.ArticleMapper;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.PostCategoryService;
import com.zhn.zhnblog.service.PostTagService;
import com.zhn.zhnblog.service.UserService;
import com.zhn.zhnblog.vo.ArticleVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    @Autowired
    private PostTagService postTagService;
    @Autowired
    private PostCategoryService postCategoryService;
    @Autowired
    private UserService userService;
    @Autowired
    private CategoryServiceImpl categoryService;
    @Autowired
    private TagServiceImpl tagService;


    @Override
    @Transactional
    public Result saveArticle(Article article, List<Long> categoryIds, List<Long> tagIds) {
        // 1. 参数校验
        if (article == null || StringUtils.isBlank(article.getTitle())) {
            throw new IllegalArgumentException("文章标题不能为空"); // 抛异常而非返回
        }
        if (StringUtils.isBlank(article.getContent())) {
            throw new IllegalArgumentException("文章内容不能为空");
        }

        // 2. 保存文章主体
        int insertResult = baseMapper.insert(article);
        if (insertResult <= 0) {
            throw new RuntimeException("文章保存失败");
        }
        System.out.println("保存后文章ID: " + article.getId()); // 如果为 null，说明回填失败
        Long articleId = article.getId();

        // 3. 处理分类关联
        if (CollectionUtils.isNotEmpty(categoryIds)) {
            List<PostCategory> categoryList = categoryIds.stream()
                    .map(cid -> new PostCategory(articleId, cid))
                    .collect(Collectors.toList());
            // 直接调用，失败则抛异常
            boolean success_c = postCategoryService.saveBatch(categoryList);
            if (!success_c) {
                throw new RuntimeException("分类关联保存不完整");
            }
        }

        // 4. 处理标签关联
        if (CollectionUtils.isNotEmpty(tagIds)) {
            List<PostTag> tagList = tagIds.stream()
                    .map(tid -> new PostTag(articleId, tid))
                    .collect(Collectors.toList());
            // 直接调用，失败则抛异常
            boolean success_t = postTagService.saveBatch(tagList);
            if (!success_t) {
                throw new RuntimeException("标签关联保存不完整");
            }
        }

        // 5. 返回成功响应
        ArticleVo savedArticle = getArticleDetail(articleId);
        if (savedArticle == null) {
            throw new RuntimeException("获取文章详情失败");
        }
        return Result.success(savedArticle);
    }

    @Override
    @Transactional
    public Result updateArticle(Long id, Article article, List<Long> categoryIds, List<Long> tagIds) {
        // 参数校验
        if (id == null || article == null) {
            throw new IllegalArgumentException("文章ID和内容不能为空");
        }

        // 检查文章是否存在
        Article existingArticle = baseMapper.selectById(id);
        if (existingArticle == null) {
            return Result.error(ResultCode.NOT_FOUND, "文章不存在");
        }

        // 更新文章主体
        article.setId(id);
        int updateResult = baseMapper.updateById(article);
        if (updateResult <= 0) {
            return Result.error(ResultCode.INTERNAL_ERROR, "文章更新失败");
        }

        // 删除原有关联
        postCategoryService.remove(new QueryWrapper<PostCategory>().eq("post_id", id));
        postTagService.remove(new QueryWrapper<PostTag>().eq("post_id", id));

        // 重新保存分类关联
        if (CollectionUtils.isNotEmpty(categoryIds)) {
            List<PostCategory> categoryList = categoryIds.stream()
                    .map(cid -> new PostCategory(id, cid))
                    .collect(Collectors.toList());
            postCategoryService.saveBatch(categoryList);
        }

        // 重新保存标签关联
        if (CollectionUtils.isNotEmpty(tagIds)) {
            List<PostTag> postTagList = tagIds.stream()
                    .map(tid -> new PostTag(id, tid))
                    .collect(Collectors.toList());
            postTagService.saveBatch(postTagList);
        }

        return Result.success(getArticleDetail(id));
    }

    @Override
    @Transactional
    public ArticleVo getArticleDetail(Long id) {
        Article article = baseMapper.selectById(id);
        ArticleVo articleVo = new ArticleVo();
        BeanUtils.copyProperties(article, articleVo);

        return baseMapper.selectArticleVoById(id);
    }

    @Override
    @Transactional
    public Result deleteArticle(Long id) {

        try {
            // 先删除关联表
            postCategoryService.remove(new QueryWrapper<PostCategory>().eq("post_id", id));
            postTagService.remove(new QueryWrapper<PostTag>().eq("post_id", id));
            // 再删除文章
            baseMapper.deleteById(id);
            return Result.success("删除成功");
        }catch (Exception e) {
            return Result.error(ResultCode.INTERNAL_ERROR, e.getMessage());
        }
    }

    /**
     * 分页查询
     * @param page
     * @param keyword
     * @param categoryId
     * @return
     */
    @Override
    public Result listArticles(Page<Article> page, String keyword, Long categoryId) {
        // 构建查询条件
        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        // 添加关键词查询条件
        if (StringUtils.isNotBlank(keyword)) {
            queryWrapper.like("title", keyword).or().like("content", keyword);
        }
        // 添加分类查询条件
        if (categoryId != null) {
            queryWrapper.eq("category_id", categoryId);
        }
        // 分页查询
        Page<Article> articlePage = baseMapper.selectPage(page, queryWrapper);
        // 将查询结果转换为ArticleVo
        List<ArticleVo> articleVoList = articlePage.getRecords().stream()
               .map(this::convertToArticleVo)
               .collect(Collectors.toList());

        // 创建分页结果对象
        Page<ArticleVo> articleVoPage = new Page<>(
                articlePage.getCurrent(),
                articlePage.getSize(),
                articlePage.getTotal());
        articleVoPage.setRecords(articleVoList);

        // 返回分页结果
        return Result.success(articleVoPage);
    }

    private ArticleVo convertToArticleVo(Article article) {
        ArticleVo articleVo = new ArticleVo();
        // 复制基本属性
        BeanUtils.copyProperties(article, articleVo);
        // 处理摘要
        articleVo.setSummary(generateSummary(article.getContent()));
        // 填充作者信息
        User author = userService.getById(article.getUserId());
        if (author != null) {
            articleVo.setAuthorName(author.getUsername());
        }
        // 处理多分类名称
        if (article.getCategories() != null && !article.getCategories().isEmpty()) {
            String categoryNames = article.getCategories().stream()
                    .map(Category::getName)
                    .collect(Collectors.joining(","));
            articleVo.setCategoryNames(categoryNames);
        } else {
            articleVo.setCategoryNames("未分类");
        }

        // 处理多标签名称
        if (article.getTags()!= null &&!article.getTags().isEmpty()) {
            String tagNames = article.getTags().stream()
                   .map(Tag::getName)
                   .collect(Collectors.joining(","));
            articleVo.setTagNames(tagNames);
        } else {
            articleVo.setTagNames("无标签");
        }

        // 返回转换后的ArticleVo
        return articleVo;
    }

    // 生成摘要的方法（示例）
    private String generateSummary(String content) {
        // 简单实现：截取前20个字符作为摘要
        if (content == null) return "";
        return content.length() > 20 ? content.substring(0, 20) + "..." : content;
    }
}
