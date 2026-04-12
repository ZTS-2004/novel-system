package com.novel.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AgentVO {
    private Long id;
    private Long userId;
    private String agentName;
    private String avatar;
    private Integer status;
    private Integer maxConversations;
    private Integer currentConversations;
    private Integer totalServed;
    private BigDecimal avgRating;
    private LocalDateTime createdTime;
}
