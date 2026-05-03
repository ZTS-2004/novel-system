package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.AbTestConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * A/B测试配置Mapper接口
 */
@Mapper
public interface AbTestConfigMapper extends BaseMapper<AbTestConfig> {
}
