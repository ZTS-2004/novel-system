package com.novel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novel.entity.AuthorIncome;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作者收益Mapper接口
 */
@Mapper
public interface AuthorIncomeMapper extends BaseMapper<AuthorIncome> {
    
    /**
     * 使用SQL聚合函数计算总收益，避免OOM
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM author_income " +
            "WHERE author_id = #{authorId} AND status = 1 AND type != 'WITHDRAWAL_DEDUCTION'")
    BigDecimal sumTotalIncome(@Param("authorId") Long authorId);
    
    /**
     * 使用SQL聚合函数计算月度收益
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM author_income " +
            "WHERE author_id = #{authorId} AND status = 1 AND type != 'WITHDRAWAL_DEDUCTION' " +
            "AND create_time >= #{monthStart}")
    BigDecimal sumMonthIncome(@Param("authorId") Long authorId, @Param("monthStart") LocalDateTime monthStart);
    
    /**
     * 使用SQL聚合函数计算待结算金额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM author_income " +
            "WHERE author_id = #{authorId} AND settle_status = 0 AND type != 'WITHDRAWAL_DEDUCTION'")
    BigDecimal sumPendingAmount(@Param("authorId") Long authorId);
}
