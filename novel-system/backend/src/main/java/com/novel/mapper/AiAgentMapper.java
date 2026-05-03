package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.AiAgent;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI智能体Mapper接口
 */
@Mapper
public interface AiAgentMapper extends BaseMapper<AiAgent> {
}