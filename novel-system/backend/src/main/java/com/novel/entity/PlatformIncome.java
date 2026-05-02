package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 平台收入实体
 */
@Data
@TableName("platform_income")
public class PlatformIncome {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 订单号 */
    private String orderNo;
    
    /** 用户ID */
    private Long userId;
    
    /** 作者ID */
    private Long authorId;
    
    /** 小说ID */
    private Long novelId;
    
    /** 章节ID */
    private Long chapterId;
    
    /** 购买订单ID */
    private Long purchaseId;
    
    /** 收入金额 */
    private BigDecimal amount;
    
    /** 充值收入金额 */
    private BigDecimal rechargeAmount;
    
    /** 赠送金额 */
    private BigDecimal giftAmount;
    
    /** 收入类型：purchase-购买，recharge-充值 */
    private String type;
    
    /** 收入来源 */
    private String source;
    
    /** 状态：0-待结算，1-已结算 */
    private Integer status;
    
    /** 结算状态：0-未结算，1-已结算 */
    private Integer settleStatus;
    
    /** 结算月份（格式：2026-04） */
    private String settleMonth;
    
    /** 创建时间 */
    private LocalDateTime createTime;
}
