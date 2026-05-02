package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.Chapter;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ChapterMapper extends BaseMapper<Chapter> {

    @Update("UPDATE chapter SET id = #{newId} WHERE id = #{oldId}")
    int updateChapterId(@Param("oldId") Long oldId, @Param("newId") Long newId);
}