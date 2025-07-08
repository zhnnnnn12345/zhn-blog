package com.zhn.zhnblog.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhn.zhnblog.entity.Tag;
import com.zhn.zhnblog.mapper.TagMapper;
import com.zhn.zhnblog.service.TagService;
import org.springframework.stereotype.Service;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {
}
