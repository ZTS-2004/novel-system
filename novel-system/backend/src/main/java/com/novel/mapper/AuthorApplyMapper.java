package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.AuthorApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface AuthorApplyMapper extends BaseMapper<AuthorApply> {

    @Update("UPDATE author_apply SET id = #{newId} WHERE id = #{oldId}")
    int updateAuthorApplyId(@Param("oldId") Long oldId, @Param("newId") Long newId);
}