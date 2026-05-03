package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.ReadingHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 阅读历史Mapper接口
 */
@Mapper
public interface ReadingHistoryMapper extends BaseMapper<ReadingHistory> {
}
