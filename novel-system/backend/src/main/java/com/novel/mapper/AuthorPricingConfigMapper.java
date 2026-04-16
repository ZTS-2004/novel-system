package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.AuthorPricingConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AuthorPricingConfigMapper extends BaseMapper<AuthorPricingConfig> {

    AuthorPricingConfig selectByAuthorId(@Param("authorId") Long authorId);
}
