package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.VipMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * VIP会员Mapper接口
 */
@Mapper
public interface VipMemberMapper extends BaseMapper<VipMember> {
}
