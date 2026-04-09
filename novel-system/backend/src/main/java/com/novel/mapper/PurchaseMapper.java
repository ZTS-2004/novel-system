package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.Purchase;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.math.BigDecimal;

@Mapper
public interface PurchaseMapper extends BaseMapper<Purchase> {

    @Select("SELECT COALESCE(SUM(amount), 0) FROM purchase WHERE status = 1")
    BigDecimal selectSumOfAmount();
}