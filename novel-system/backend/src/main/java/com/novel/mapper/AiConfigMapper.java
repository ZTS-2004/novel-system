package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.AiConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface AiConfigMapper extends BaseMapper<AiConfig> {

    @Update("UPDATE ai_config SET id = #{newId} WHERE id = #{oldId}")
    int updateAiConfigId(@Param("oldId") Long oldId, @Param("newId") Long newId);
}
