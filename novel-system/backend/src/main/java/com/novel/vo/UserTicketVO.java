package com.novel.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserTicketVO {

    private Integer totalTickets;

    private Integer remainingTickets;

    private Integer usedTickets;
}
