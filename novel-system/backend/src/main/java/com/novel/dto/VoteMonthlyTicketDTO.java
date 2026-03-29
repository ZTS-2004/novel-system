package com.novel.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VoteMonthlyTicketDTO {

    @NotNull(message = "小说ID不能为空")
    private Long novelId;

    @Min(value = 1, message = "投票数量至少为1")
    private Integer ticketCount = 1;
}
