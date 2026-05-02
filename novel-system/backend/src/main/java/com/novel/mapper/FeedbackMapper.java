package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.Feedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface FeedbackMapper extends BaseMapper<Feedback> {

    @Update("UPDATE feedback SET id = #{newId} WHERE id = #{oldId}")
    int updateFeedbackId(@Param("oldId") Long oldId, @Param("newId") Long newId);
}
