package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.Withdrawal;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提现Mapper接口
 */
@Mapper
public interface WithdrawalMapper extends BaseMapper<Withdrawal> {
}
