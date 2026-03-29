package com.novel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("monthly_ticket")
public class MonthlyTicket {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long novelId;

    private String ticketMonth;

    private Integer ticketCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
