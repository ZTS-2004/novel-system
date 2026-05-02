package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.News;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface NewsMapper extends BaseMapper<News> {

    @Update("UPDATE news SET id = #{newId} WHERE id = #{oldId}")
    int updateNewsId(@Param("oldId") Long oldId, @Param("newId") Long newId);
}