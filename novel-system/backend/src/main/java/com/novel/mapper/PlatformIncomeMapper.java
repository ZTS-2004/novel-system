package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.PlatformIncome;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface PlatformIncomeMapper extends BaseMapper<PlatformIncome> {

    List<PlatformIncome> selectUnsettledByMonth(@Param("month") String month);

    int batchUpdateSettleStatus(@Param("ids") List<Long> ids, @Param("settleMonth") String settleMonth);

    BigDecimal sumRechargeAmountByMonth(@Param("authorId") Long authorId, @Param("month") String month);

    BigDecimal sumGiftAmountByMonth(@Param("authorId") Long authorId, @Param("month") String month);
}
