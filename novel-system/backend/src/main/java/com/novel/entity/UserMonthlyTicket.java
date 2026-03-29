package com.novel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_monthly_ticket")
public class UserMonthlyTicket {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    @TableField("ym")
    private String yearMonth;

    private Integer balance;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
