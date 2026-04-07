package com.zhn.zhnblog.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.annotation.RequireRole;
import com.zhn.zhnblog.entity.Article;
import com.zhn.zhnblog.entity.Tag;
import com.zhn.zhnblog.service.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    /**
     * 分页获取标签列表
     */
    @GetMapping
    public Result listTags(@RequestParam(defaultValue = "1") Integer pageNum,
                           @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Tag> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Tag::getId);
        Page<Tag> tagPage = tagService.pageTags(page, wrapper);
        return Result.success(tagPage);
    }

    /**
     * 获取单个标签详情（包含其下的文章列表）
     */
    @GetMapping("/{id}")
    public Result getTag(@PathVariable Long id) {
        Tag tag = tagService.getTagWithArticles(id);
        if (tag == null) {
            return Result.error(ResultCode.NOT_FOUND, "标签不存在");
        }
        return Result.success(tag);
    }

    /**
     * 创建标签
     */
    @PostMapping
    @RequireRole("ROLE_ADMIN")
    public Result createTag(@Valid @RequestBody Tag tag) {
        // 检查名称是否重复
        LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Tag::getName, tag.getName());
        if (tagService.count(wrapper) > 0) {
            return Result.error(ResultCode.BAD_REQUEST, "标签名称已存在");
        }
        boolean saved = tagService.saveTag(tag);
        if (saved) {
            return Result.success(tag);
        } else {
            return Result.error(ResultCode.INTERNAL_ERROR, "创建失败");
        }
    }

    /**
     * 更新标签
     */
    @PutMapping("/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result updateTag(@PathVariable Long id,
                            @Valid @RequestBody Tag tag) {
        Tag existTag = tagService.getById(id);
        if (existTag == null) {
            return Result.error(ResultCode.NOT_FOUND, "标签不存在");
        }
        // 如果修改了名称，检查新名称是否已被其他标签占用
        if (!existTag.getName().equals(tag.getName())) {
            LambdaQueryWrapper<Tag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Tag::getName, tag.getName());
            if (tagService.count(wrapper) > 0) {
                return Result.error(ResultCode.BAD_REQUEST, "标签名称已存在");
            }
        }
        tag.setId(id);
        boolean updated = tagService.updateTag(tag);
        if (updated) {
            return Result.success(tag);
        } else {
            return Result.error(ResultCode.INTERNAL_ERROR, "更新失败");
        }
    }

    /**
     * 删除标签
     */
    @DeleteMapping("/{id}")
    @RequireRole("ROLE_ADMIN")
    public Result deleteTag(@PathVariable Long id) {
        Tag tag = tagService.getById(id);
        if (tag == null) {
            return Result.error(ResultCode.NOT_FOUND, "标签不存在");
        }
        // 检查该标签下是否还有文章
        long articleCount = tagService.countArticlesByTagId(id);
        if (articleCount > 0) {
            return Result.error(ResultCode.BAD_REQUEST, "该标签下还有文章，请先移除文章关联");
        }
        boolean removed = tagService.removeTag(id);
        if (removed) {
            return Result.success();
        } else {
            return Result.error(ResultCode.NOT_FOUND, "删除失败");
        }
    }

    /**
     * 获取某标签下的所有文章（分页）
     */
    @GetMapping("/{id}/articles")
    public Result getTagArticles(@PathVariable Long id,
                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        Tag tag = tagService.getById(id);
        if (tag == null) {
            return Result.error(ResultCode.NOT_FOUND, "标签不存在");
        }
        Page<Article> page = new Page<>(pageNum, pageSize);
        Page<Article> articlePage = tagService.getArticlesByTagId(id, page);
        return Result.success(articlePage);
    }
}