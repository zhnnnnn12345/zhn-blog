package com.zhn.zhnblog.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhn.zhnblog.entity.relation.PostTag;
import com.zhn.zhnblog.mapper.PostTagMapper;
import com.zhn.zhnblog.service.PostTagService;
import org.springframework.stereotype.Service;

@Service
public class PostTagServiceImpl extends ServiceImpl<PostTagMapper, PostTag> implements PostTagService {
}
