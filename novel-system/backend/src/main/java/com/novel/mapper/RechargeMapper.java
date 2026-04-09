package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.Recharge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.math.BigDecimal;

@Mapper
public interface RechargeMapper extends BaseMapper<Recharge> {

    @Select("SELECT COALESCE(SUM(amount), 0) FROM recharge WHERE status = 1")
    BigDecimal selectSumOfAmount();

    default BigDecimal selectSumOfAmountByWrapper(LambdaQueryWrapper<Recharge> wrapper) {
        return selectMaps(wrapper).stream()
                .map(map -> {
                    Object amount = map.get("amount");
                    if (amount instanceof BigDecimal) {
                        return (BigDecimal) amount;
                    } else if (amount instanceof Number) {
                        return new BigDecimal(amount.toString());
                    }
                    return BigDecimal.ZERO;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}