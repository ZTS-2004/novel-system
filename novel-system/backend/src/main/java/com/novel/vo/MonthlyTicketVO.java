package com.novel.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MonthlyTicketVO {

    private Long novelId;

    private Integer totalTickets;

    private Boolean hasVotedThisMonth;

    private Integer userRemainingTickets;
}
