package com.novel.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class FeedbackLogVO {
    private Long id;
    private Long feedbackId;
    private Long operatorId;
    private String operatorName;
    private String action;
    private String content;
    private String previousStatus;
    private String newStatus;
    private LocalDateTime createTime;
}
