package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 小说分类Mapper接口
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
