package com.novel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("author_monthly_settlement")
public class AuthorMonthlySettlement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long novelId;

    private Long authorId;

    private String yearMonth;

    private Integer ticketCount;

    private BigDecimal settlementAmount;

    private Integer status;

    private LocalDateTime settleTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
