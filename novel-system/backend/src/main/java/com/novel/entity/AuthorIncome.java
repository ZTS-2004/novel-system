package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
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
    private BigDecimal platformAmount;
    private String type;
    private Integer status;
    private Long userId;
    private String novelTitle;
    private Long chapterId;
    private String source;
    private Integer settleStatus;
    private String settleMonth;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
}
