package com.zhn.zhnblog.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.entity.Tag;
import com.zhn.zhnblog.entity.relation.PostTag;
import com.zhn.zhnblog.mapper.ArticleMapper;
import com.zhn.zhnblog.mapper.PostTagMapper;
import com.zhn.zhnblog.mapper.TagMapper;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.PostTagService;
import com.zhn.zhnblog.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {

    private final TagMapper tagMapper;
    private final PostTagMapper postTagMapper;
    private final ArticleService articleService;
    private final ArticleMapper articleMapper;
    private final PostTagService postTagService;

    @Override
    public Page<Tag> pageTags(Page<Tag> page, LambdaQueryWrapper<Tag> wrapper) {
        return tagMapper.selectPage(page, wrapper);
    }

    @Override
    public Tag getTagWithArticles(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            return null;
        }
        // 查询该标签下的所有文章 ID
        List<Long> articleIds = postTagMapper.selectPostIdsByTagId(id);
        if (!articleIds.isEmpty()) {
            List<Article> articles = articleService.listByIds(articleIds);
            articles.sort((a1, a2) -> a2.getCreatedAt().compareTo(a1.getCreatedAt()));
            tag.setArticles(articles);
        }
        return tag;
    }

    @Override
    public boolean saveTag(Tag tag) {
        return tagMapper.insert(tag) > 0;
    }

    @Override
    public boolean updateTag(Tag tag) {
        return tagMapper.updateById(tag) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeTag(Long id) {
        // 先删除关联表中的记录
        postTagMapper.deleteByTagId(id);
        // 再删除标签本身
        return tagMapper.deleteById(id) > 0;
    }

    @Override
    public long countArticlesByTagId(Long tagId) {
        return articleMapper.countByTagId(tagId);
    }

    @Override
    public Page<Article> getArticlesByTagId(Long tagId, Page<Article> page) {
        return articleMapper.selectArticlesByTagId(page, tagId);
    }

    @Override
    public boolean existsByName(String name) {
        return lambdaQuery().eq(Tag::getName, name).exists();
    }

    @Override
    public List<Tag> listWithArticleCount() {
        // 1. 查询所有标签
        List<Tag> tags = this.list();
        if (tags.isEmpty()) {
            return tags;
        }

        // 2. 批量查询每个标签下的文章数量
        List<Long> tagIds = tags.stream().map(Tag::getId).collect(Collectors.toList());
        LambdaQueryWrapper<PostTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(PostTag::getTagId, tagIds);
        List<PostTag> postTags = postTagService.list(wrapper);

        Map<Long, Integer> countMap = postTags.stream()
                .collect(Collectors.groupingBy(
                        PostTag::getTagId,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        // 3. 填充文章数量
        for (Tag tag : tags) {
            tag.setArticleCount(countMap.getOrDefault(tag.getId(), 0));
        }
        return tags;
    }
}