package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.Novel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface NovelMapper extends BaseMapper<Novel> {

    @Update("UPDATE novel SET id = #{newId} WHERE id = #{oldId}")
    int updateNovelId(@Param("oldId") Long oldId, @Param("newId") Long newId);
}