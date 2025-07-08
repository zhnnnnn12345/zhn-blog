package com.zhn.zhnblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhn.zhnblog.entity.relation.PostTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PostTagMapper extends BaseMapper<PostTag> {
}
