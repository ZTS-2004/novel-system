package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 平台钱包实体
 */
@Data
@TableName("platform_wallet")
public class PlatformWallet {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 当前余额 */
    private BigDecimal balance;
    
    /** 累计总收入 */
    private BigDecimal totalIncome;
    
    /** 充值收入累计 */
    private BigDecimal rechargeIncome;
    
    /** 赠送收入累计 */
    private BigDecimal giftIncome;
    
    /** 累计退款金额 */
    private BigDecimal totalRefund;
    
    /** 累计补贴金额 */
    private BigDecimal totalSubsidy;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
