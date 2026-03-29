package com.novel.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GrantMonthlyTicketDTO {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "发放数量不能为空")
    @Min(value = 1, message = "发放数量至少为1")
    private Integer grantCount;

    private String yearMonth;
}
