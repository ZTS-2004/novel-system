package com.novel.vo;

import com.novel.common.PageResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 充值订单列表响应VO（包含分页数据和统计信息）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RechargeListVO {
    /** 分页数据 */
    private PageResult<RechargeVO> pageResult;
    /** 总充值金额 */
    private BigDecimal totalAmount;
    /** 已完成订单数 */
    private Long completedCount;
    /** 待处理订单数 */
    private Long pendingCount;
}
