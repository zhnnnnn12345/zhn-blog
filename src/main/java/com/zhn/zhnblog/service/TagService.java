package com.zhn.zhnblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.entity.Tag;

import java.util.List;

public interface TagService extends IService<Tag> {

    /**
     * 分页查询标签
     */
    Page<Tag> pageTags(Page<Tag> page, LambdaQueryWrapper<Tag> wrapper);

    /**
     * 根据 ID 获取标签，并填充其文章列表
     */
    Tag getTagWithArticles(Long id);

    /**
     * 保存标签
     */
    boolean saveTag(Tag tag);

    /**
     * 更新标签
     */
    boolean updateTag(Tag tag);

    /**
     * 删除标签（同时清理关联关系）
     */
    boolean removeTag(Long id);

    /**
     * 统计某标签下的文章数量
     */
    long countArticlesByTagId(Long tagId);

    /**
     * 分页获取某标签下的文章
     */
    Page<Article> getArticlesByTagId(Long tagId, Page<Article> page);

    boolean existsByName(String name);

    /**
     * 获取所有标签，并填充每个标签下的文章数量
     */
    List<Tag> listWithArticleCount();
}