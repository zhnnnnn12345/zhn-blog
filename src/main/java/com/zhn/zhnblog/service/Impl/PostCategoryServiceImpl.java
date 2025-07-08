package com.zhn.zhnblog.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhn.zhnblog.entity.relation.PostCategory;
import com.zhn.zhnblog.mapper.PostCategoryMapper;
import com.zhn.zhnblog.service.PostCategoryService;
import org.springframework.stereotype.Service;

@Service
public class PostCategoryServiceImpl extends ServiceImpl<PostCategoryMapper, PostCategory> implements PostCategoryService {

}
