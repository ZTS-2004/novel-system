package com.novel.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ConversationVO {
    private Long id;
    private String sessionId;
    private Integer status;
    private String intentType;
    private String source;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer rating;
    private Integer messageCount;
}