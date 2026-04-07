package com.zhn.zhnblog.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhn.zhnblog.common.exception.BusinessException;
import com.zhn.zhnblog.entity.*;
import com.zhn.zhnblog.entity.relation.PostCategory;
import com.zhn.zhnblog.entity.relation.PostTag;
import com.zhn.zhnblog.mapper.*;
import com.zhn.zhnblog.service.*;
import com.zhn.zhnblog.vo.ArticleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    @Autowired
    private PostTagService postTagService;
    @Autowired
    private PostCategoryService postCategoryService;
    @Autowired
    private AuthService authService;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private TagMapper tagMapper;
    @Autowired
    private ArticleMapper articleMapper; // 用于自定义查询
    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleVO> listArticles(Page<Article> page, String keyword, Long categoryId, Long tagId) {
        // 构建查询条件
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Article::getTitle, keyword)
                    .or()
                    .like(Article::getContent, keyword));
        }

        // 注意：多对多筛选不能直接通过主表字段完成，需要借助子查询或联表
        // 使用 MyBatis-Plus 的嵌套查询或自定义 SQL
        // 这里采用自定义方法，在 Mapper 中实现联表查询
        Page<Article> articlePage = articleMapper.selectPageWithConditions(page, keyword, categoryId, tagId);
        if (articlePage.getRecords().isEmpty()) {
            return new Page<>(page.getCurrent(), page.getSize(), 0);
        }

        // 批量获取分类和标签信息
        List<Long> articleIds = articlePage.getRecords().stream().map(Article::getId).collect(Collectors.toList());

        // 查询文章的分类（多对多）
        List<PostCategory> postCategories = postCategoryService.list(
                new LambdaQueryWrapper<PostCategory>().in(PostCategory::getArticleId, articleIds)
        );
        Map<Long, List<Category>> articleCategoryMap = new HashMap<>();
        if (!postCategories.isEmpty()) {
            List<Long> categoryIds = postCategories.stream().map(PostCategory::getCategoryId).distinct().collect(Collectors.toList());
            List<Category> categories = categoryMapper.selectBatchIds(categoryIds);
            Map<Long, Category> categoryMap = categories.stream().collect(Collectors.toMap(Category::getId, c -> c));
            for (PostCategory pc : postCategories) {
                articleCategoryMap.computeIfAbsent(pc.getArticleId(), k -> new ArrayList<>())
                        .add(categoryMap.get(pc.getCategoryId()));
            }
        }

        // 查询文章的标签（多对多）
        List<PostTag> postTags = postTagService.list(
                new LambdaQueryWrapper<PostTag>().in(PostTag::getArticleId, articleIds)
        );
        Map<Long, List<Tag>> articleTagMap = new HashMap<>();
        if (!postTags.isEmpty()) {
            List<Long> tagIds = postTags.stream().map(PostTag::getTagId).distinct().collect(Collectors.toList());
            List<Tag> tags = tagMapper.selectBatchIds(tagIds);
            Map<Long, Tag> tagMap = tags.stream().collect(Collectors.toMap(Tag::getId, t -> t));
            for (PostTag pt : postTags) {
                articleTagMap.computeIfAbsent(pt.getArticleId(), k -> new ArrayList<>())
                        .add(tagMap.get(pt.getTagId()));
            }
        }

        // 转换为 VO
        List<ArticleVO> voList = articlePage.getRecords().stream()
                .map(article -> convertToArticleVo(article, articleCategoryMap.get(article.getId()), articleTagMap.get(article.getId())))
                .collect(Collectors.toList());

        Page<ArticleVO> voPage = new Page<>(articlePage.getCurrent(), articlePage.getSize(), articlePage.getTotal());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleVO saveArticle(Article article, List<Long> categoryIds, List<Long> tagIds) {
        // 参数校验
        if (article == null || !StringUtils.hasText(article.getTitle())) {
            throw new BusinessException("文章标题不能为空");
        }
        if (!StringUtils.hasText(article.getContent())) {
            throw new BusinessException("文章内容不能为空");
        }

        // 保存文章主体
        int insert = baseMapper.insert(article);
        if (insert <= 0) {
            throw new BusinessException("文章保存失败");
        }

        // 保存分类关联
        if (categoryIds != null && !categoryIds.isEmpty()) {
            List<PostCategory> postCategories = categoryIds.stream()
                    .map(cid -> new PostCategory(article.getId(), cid))
                    .collect(Collectors.toList());
            boolean success = postCategoryService.saveBatch(postCategories);
            if (!success) {
                throw new BusinessException("分类关联保存失败");
            }
        }

        // 保存标签关联
        if (tagIds != null && !tagIds.isEmpty()) {
            List<PostTag> postTags = tagIds.stream()
                    .map(tid -> new PostTag(article.getId(), tid))
                    .collect(Collectors.toList());
            boolean success = postTagService.saveBatch(postTags);
            if (!success) {
                throw new BusinessException("标签关联保存失败");
            }
        }

        // 返回详情
        return getArticleDetail(article.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ArticleVO updateArticle(Long id, Article article, List<Long> categoryIds, List<Long> tagIds) {
        if (id == null || article == null) {
            throw new BusinessException("文章ID和内容不能为空");
        }

        // 检查是否存在
        Article existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("文章不存在");
        }

        // 更新主体（注意：只更新非空字段）
        article.setId(id);
        int updated = baseMapper.updateById(article);
        if (updated <= 0) {
            throw new BusinessException("文章更新失败");
        }

        // 删除原有关联
        postCategoryService.remove(new LambdaQueryWrapper<PostCategory>().eq(PostCategory::getArticleId, id));
        postTagService.remove(new LambdaQueryWrapper<PostTag>().eq(PostTag::getArticleId, id));

        // 重新保存分类关联
        if (categoryIds != null && !categoryIds.isEmpty()) {
            List<PostCategory> postCategories = categoryIds.stream()
                    .map(cid -> new PostCategory(id, cid))
                    .collect(Collectors.toList());
            if (!postCategoryService.saveBatch(postCategories)) {
                throw new BusinessException("分类关联保存失败");
            }
        }

        // 重新保存标签关联
        if (tagIds != null && !tagIds.isEmpty()) {
            List<PostTag> postTags = tagIds.stream()
                    .map(tid -> new PostTag(id, tid))
                    .collect(Collectors.toList());
            if (!postTagService.saveBatch(postTags)) {
                throw new BusinessException("标签关联保存失败");
            }
        }

        return getArticleDetail(id);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticle(Long id) {
        // 检查是否存在
        Article article = baseMapper.selectById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }

        // 删除关联
        postCategoryService.remove(new LambdaQueryWrapper<PostCategory>().eq(PostCategory::getArticleId, id));
        postTagService.remove(new LambdaQueryWrapper<PostTag>().eq(PostTag::getArticleId, id));

        // 删除文章
        int deleted = baseMapper.deleteById(id);
        if (deleted <= 0) {
            throw new BusinessException("文章删除失败");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleVO getArticleDetail(Long id) {
        // 使用自定义方法一次性获取详情（避免 N+1）
        ArticleVO vo = articleMapper.selectArticleVoById(id);
        if (vo == null) {
            throw new BusinessException("文章不存在");
        }
        return vo;
    }

    @Override
    public Page<ArticleVO> listUserArticles(Long userId, Integer pagenum, Integer size) {
        Page<Article> page = new Page<>(pagenum, size);
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getUserId, userId)
                .orderByDesc(Article::getCreatedAt);
        Page<Article> articlePage = baseMapper.selectPage(page, wrapper);
        // 转换为 VO 并返回
        return convertToVOPage(articlePage);
    }

    private ArticleVO convertToArticleVo(Article article, List<Category> categories, List<Tag> tags) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);
        vo.setCreateTime(article.getCreatedAt());

        // 摘要生成
        String content = article.getContent();
        vo.setSummary(content != null && content.length() > 50 ? content.substring(0, 50) + "..." : content);

        // 作者信息
        User author = authService.getById(article.getUserId());
        if (author != null) {
            vo.setUserName(author.getUsername());
        }

        // 分类名称拼接
        if (categories != null && !categories.isEmpty()) {
            String categoryNames = categories.stream().map(Category::getName).collect(Collectors.joining(","));
            vo.setCategoryNames(categoryNames);
        } else {
            vo.setCategoryNames("无分类");
        }

        // 标签名称拼接
        if (tags != null && !tags.isEmpty()) {
            String tagNames = tags.stream().map(Tag::getName).collect(Collectors.joining(","));
            vo.setTagNames(tagNames);
        } else {
            vo.setTagNames("无标签");
        }

        return vo;
    }

    // ==================== 批量转换方法 ====================

    private Page<ArticleVO> convertToVOPage(Page<Article> articlePage) {
        List<Article> articles = articlePage.getRecords();
        // 如果没有文章数据，直接返回空分页结果
        if (articles.isEmpty()) {
            Page<ArticleVO> emptyPage = new Page<>(articlePage.getCurrent(), articlePage.getSize());
            emptyPage.setTotal(0);
            emptyPage.setRecords(Collections.emptyList());
            return emptyPage;
        }

        List<Long> articleIds = articles.stream()
                .map(Article::getId)
                .collect(Collectors.toList());

        // 1. 批量查询分类关联
        List<PostCategory> postCategories = postCategoryService.lambdaQuery()
                .in(PostCategory::getArticleId, articleIds)
                .list();
        Map<Long, List<String>> categoryNamesMap = buildCategoryNamesMap(postCategories);

        // 2. 批量查询标签关联
        List<PostTag> postTags = postTagService.lambdaQuery()
                .in(PostTag::getArticleId, articleIds)
                .list();
        Map<Long, List<String>> tagNamesMap = buildTagNamesMap(postTags);

        // 3. 批量查询用户信息（使用 userMapper 直接查询）
        List<Long> userIds = articles.stream()
                .map(Article::getUserId)
                .distinct()
                .collect(Collectors.toList());
        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, String> userNames = users.stream()
                .collect(Collectors.toMap(User::getId, User::getUsername, (v1, v2) -> v1));

        // 4. 转换为 ArticleVO
        List<ArticleVO> voList = articles.stream()
                .map(article -> {
                    ArticleVO vo = new ArticleVO();
                    BeanUtils.copyProperties(article, vo);
                    vo.setCreateTime(article.getCreatedAt());
                    vo.setUserName(userNames.get(article.getUserId()));

                    List<String> categoryNames = categoryNamesMap.getOrDefault(article.getId(), Collections.emptyList());
                    vo.setCategoryNames(String.join(",", categoryNames));

                    List<String> tagNames = tagNamesMap.getOrDefault(article.getId(), Collections.emptyList());
                    vo.setTagNames(String.join(",", tagNames));

                    String content = article.getContent();
                    if (StringUtils.hasText(content)) {
                        String plainText = content.replaceAll("<[^>]*>", "");
                        if (plainText.length() > 150) {
                            vo.setSummary(plainText.substring(0, 150) + "...");
                        } else {
                            vo.setSummary(plainText);
                        }
                    } else {
                        vo.setSummary("");
                    }
                    return vo;
                })
                .collect(Collectors.toList());

        Page<ArticleVO> resultPage = new Page<>(articlePage.getCurrent(), articlePage.getSize());
        resultPage.setTotal(articlePage.getTotal());
        resultPage.setRecords(voList);
        return resultPage;
    }

    private Map<Long, List<String>> buildCategoryNamesMap(List<PostCategory> postCategories) {
        if (postCategories.isEmpty()) return Collections.emptyMap();
        List<Long> categoryIds = postCategories.stream()
                .map(PostCategory::getCategoryId)
                .collect(Collectors.toList());
        List<Category> categories = categoryMapper.selectBatchIds(categoryIds);
        Map<Long, String> categoryIdToName = categories.stream()
                .filter(c -> c != null && c.getName() != null)
                .collect(Collectors.toMap(Category::getId, Category::getName, (v1, v2) -> v1));
        Map<Long, List<String>> result = new HashMap<>();
        for (PostCategory pc : postCategories) {
            String name = categoryIdToName.get(pc.getCategoryId());
            if (name != null) {
                result.computeIfAbsent(pc.getArticleId(), k -> new ArrayList<>()).add(name);
            }
        }
        return result;
    }

    private Map<Long, List<String>> buildTagNamesMap(List<PostTag> postTags) {
        if (postTags.isEmpty()) return Collections.emptyMap();
        List<Long> tagIds = postTags.stream()
                .map(PostTag::getTagId)
                .collect(Collectors.toList());
        List<Tag> tags = tagMapper.selectBatchIds(tagIds);
        Map<Long, String> tagIdToName = tags.stream()
                .filter(t -> t != null && t.getName() != null)
                .collect(Collectors.toMap(Tag::getId, Tag::getName, (v1, v2) -> v1));
        Map<Long, List<String>> result = new HashMap<>();
        for (PostTag pt : postTags) {
            String name = tagIdToName.get(pt.getTagId());
            if (name != null) {
                result.computeIfAbsent(pt.getArticleId(), k -> new ArrayList<>()).add(name);
            }
        }
        return result;
    }
}