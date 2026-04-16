package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.PlatformWallet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;

@Mapper
public interface PlatformWalletMapper extends BaseMapper<PlatformWallet> {

    PlatformWallet selectForUpdate(@Param("id") Long id);

    int addIncome(@Param("id") Long id, @Param("amount") BigDecimal amount);

    int addSubsidy(@Param("id") Long id, @Param("amount") BigDecimal amount);

    int addRefund(@Param("id") Long id, @Param("amount") BigDecimal amount);

    int deductBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);
}
