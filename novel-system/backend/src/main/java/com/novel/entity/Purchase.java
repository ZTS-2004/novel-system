package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("purchase")
public class Purchase {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long novelId;
    private Long chapterId;
    private BigDecimal amount;
    private BigDecimal rechargeAmount;
    private BigDecimal giftAmount;
    private Integer status;
    private String cancelReason;
    private Long operateId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}