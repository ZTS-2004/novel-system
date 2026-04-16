package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("platform_income")
public class PlatformIncome {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long authorId;
    private Long novelId;
    private Long chapterId;
    private Long purchaseId;
    private BigDecimal amount;
    private BigDecimal rechargeAmount;
    private BigDecimal giftAmount;
    private String type;
    private String source;
    private Integer status;
    private Integer settleStatus;
    private String settleMonth;
    private LocalDateTime createTime;
}
