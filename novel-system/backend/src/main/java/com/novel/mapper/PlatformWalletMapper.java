package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.PlatformWallet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.math.BigDecimal;

/**
 * 平台钱包Mapper接口
 */
@Mapper
public interface PlatformWalletMapper extends BaseMapper<PlatformWallet> {

    /**
     * 查询钱包记录并加行锁（用于并发扣款场景）
     */
    @Select("SELECT * FROM platform_wallet WHERE id = #{id} FOR UPDATE")
    PlatformWallet selectForUpdate(@Param("id") Long id);

    /**
     * 增加收入：更新余额和累计总收入
     */
    @Update("UPDATE platform_wallet SET balance = balance + #{amount}, total_income = total_income + #{amount} WHERE id = #{id}")
    int addIncome(@Param("id") Long id, @Param("amount") BigDecimal amount);

    /**
     * 增加补贴：更新累计补贴金额和余额
     */
    @Update("UPDATE platform_wallet SET total_subsidy = total_subsidy + #{amount}, balance = balance - #{amount} WHERE id = #{id}")
    int addSubsidy(@Param("id") Long id, @Param("amount") BigDecimal amount);

    /**
     * 增加退款：更新累计退款金额和余额
     */
    @Update("UPDATE platform_wallet SET total_refund = total_refund + #{amount}, balance = balance - #{amount} WHERE id = #{id}")
    int addRefund(@Param("id") Long id, @Param("amount") BigDecimal amount);

    /**
     * 扣减余额
     */
    @Update("UPDATE platform_wallet SET balance = balance - #{amount} WHERE id = #{id}")
    int deductBalance(@Param("id") Long id, @Param("amount") BigDecimal amount);
}
