package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.AiConversation;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI对话Mapper接口
 */
@Mapper
public interface AiConversationMapper extends BaseMapper<AiConversation> {
}