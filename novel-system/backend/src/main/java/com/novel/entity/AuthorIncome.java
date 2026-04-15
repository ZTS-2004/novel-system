package com.novel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("author_income")
public class AuthorIncome {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long authorId;
    private Long novelId;
    private Long orderId;
    private BigDecimal amount;
    private String type;
    private Integer status;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
}
