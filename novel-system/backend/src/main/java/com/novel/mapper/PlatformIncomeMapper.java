package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.PlatformIncome;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.math.BigDecimal;
import java.util.List;

/**
 * 平台收入Mapper接口
 */
@Mapper
public interface PlatformIncomeMapper extends BaseMapper<PlatformIncome> {

    /**
     * 查询指定月份未结算的平台收入记录
     */
    @Select("SELECT * FROM platform_income WHERE settle_status = 0 AND settle_month = #{month}")
    List<PlatformIncome> selectUnsettledByMonth(@Param("month") String month);

    /**
     * 批量更新结算状态
     */
    @Update("<script>" +
            "UPDATE platform_income SET settle_status = 1, settle_month = #{settleMonth} " +
            "WHERE id IN " +
            "<foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    int batchUpdateSettleStatus(@Param("ids") List<Long> ids, @Param("settleMonth") String settleMonth);

    /**
     * 统计指定作者指定月份的充值收入总额
     */
    @Select("SELECT COALESCE(SUM(recharge_amount), 0) FROM platform_income " +
            "WHERE author_id = #{authorId} AND settle_month = #{month} AND type = 'recharge'")
    BigDecimal sumRechargeAmountByMonth(@Param("authorId") Long authorId, @Param("month") String month);

    /**
     * 统计指定作者指定月份的赠送金额总额
     */
    @Select("SELECT COALESCE(SUM(gift_amount), 0) FROM platform_income " +
            "WHERE author_id = #{authorId} AND settle_month = #{month} AND type = 'recharge'")
    BigDecimal sumGiftAmountByMonth(@Param("authorId") Long authorId, @Param("month") String month);
}
