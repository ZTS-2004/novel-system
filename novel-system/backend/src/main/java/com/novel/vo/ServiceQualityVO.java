package com.novel.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ServiceQualityVO {
    private long totalConversations;
    private long aiConversations;
    private long agentConversations;
    private double aiResolutionRate;
    private double transferRate;
    private BigDecimal avgAiRating;
    private BigDecimal avgAgentRating;
    private BigDecimal overallRating;
    private double avgResponseTime;
    private long totalSatisfaction;
}
