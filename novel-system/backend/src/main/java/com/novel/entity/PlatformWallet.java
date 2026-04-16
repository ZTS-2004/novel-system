package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("platform_wallet")
public class PlatformWallet {
    @TableId(type = IdType.AUTO)
    private Long id;
    private BigDecimal balance;
    private BigDecimal totalIncome;
    private BigDecimal rechargeIncome;
    private BigDecimal giftIncome;
    private BigDecimal totalRefund;
    private BigDecimal totalSubsidy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
