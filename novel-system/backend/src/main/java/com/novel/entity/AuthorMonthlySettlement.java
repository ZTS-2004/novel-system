package com.novel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作者月度结算实体
 */
@Data
@TableName("author_monthly_settlement")
public class AuthorMonthlySettlement {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 作者用户ID */
    private Long authorId;

    /** 作者昵称 */
    private String authorName;

    /** 结算月份，格式"2026-04" */
    private String settlementMonth;

    /** 充值订阅收入（用户充值余额支付部分） */
    private BigDecimal rechargeIncome;

    /** 赠送补贴收入（平台月末补贴70%部分） */
    private BigDecimal giftSubsidy;

    /** 平台抽成（30%平台收益） */
    private BigDecimal platformDeduction;

    /** 当月总收入 */
    private BigDecimal totalIncome;

    /** 订阅收入 */
    private BigDecimal subscribeIncome;

    /** 打赏收入 */
    private BigDecimal rewardIncome;

    /** 其他收入 */
    private BigDecimal otherIncome;

    /** 结算作品数 */
    private Integer novelCount;

    /** 订单数量 */
    private Integer orderCount;

    /** 状态 0-待结算 1-已结算 2-已打款 */
    private Integer status;

    /** 结算时间 */
    private LocalDateTime settleTime;

    /** 打款时间 */
    private LocalDateTime payTime;

    /** 备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
