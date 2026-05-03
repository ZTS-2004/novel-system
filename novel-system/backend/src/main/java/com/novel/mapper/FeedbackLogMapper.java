package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.FeedbackLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 反馈日志Mapper接口
 */
@Mapper
public interface FeedbackLogMapper extends BaseMapper<FeedbackLog> {
}
