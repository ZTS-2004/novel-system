package com.novel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("feedback_log")
public class FeedbackLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long feedbackId;
    private Long operatorId;
    private String operatorName;
    private String operatorRole;
    private String action;
    private Integer beforeStatus;
    private Integer afterStatus;
    private String content;
    private LocalDateTime createdTime;
}
