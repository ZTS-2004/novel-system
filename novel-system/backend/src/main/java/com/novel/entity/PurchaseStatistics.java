package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("purchase_statistics")
public class PurchaseStatistics {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate statDate;
    private Long novelId;
    private Long chapterId;
    private Integer purchaseType;
    private Integer purchaseCount;
    private BigDecimal totalAmount;
    private Integer uniqueUsers;
    private BigDecimal conversionRate;
    private BigDecimal avgPrice;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
