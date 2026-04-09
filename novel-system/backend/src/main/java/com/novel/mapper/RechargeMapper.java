package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.Recharge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.math.BigDecimal;

@Mapper
public interface RechargeMapper extends BaseMapper<Recharge> {

    @Select("SELECT COALESCE(SUM(amount), 0) FROM recharge WHERE status = 1")
    BigDecimal selectSumOfAmount();

    @Select("SELECT COALESCE(SUM(amount), 0) FROM recharge WHERE status = 1 AND create_time >= #{startTime}")
    BigDecimal selectTodayRechargeSum(String startTime);
}