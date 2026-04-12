package com.novel.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FeedbackVO {
    private Long id;
    private Long userId;
    private String userNickname;
    private String type;
    private String typeDescription;
    private Long targetId;
    private String targetTitle;
    private Integer priority;
    private String priorityDescription;
    private String content;
    private String images;
    private Integer status;
    private String statusDescription;
    private Long handlerId;
    private String handlerName;
    private String handleResult;
    private LocalDateTime handleTime;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private String department;
    private String category;
    private Boolean userSatisfied;
    private String userComment;
    private LocalDateTime userConfirmTime;
}
