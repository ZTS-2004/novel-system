package com.novel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("feedback")
public class Feedback {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String userNickname;
    private String type;
    private String category;
    private Long targetId;
    private String targetTitle;
    private Integer priority;
    private String content;
    private String images;
    private Integer status;
    private Long handlerId;
    private String handlerName;
    private String department;
    private String handleResult;
    private Boolean userSatisfied;
    private String userComment;
    private LocalDateTime userConfirmTime;
    private LocalDateTime handleTime;
    @TableField("create_time")
    private LocalDateTime createdTime;
    @TableField("update_time")
    private LocalDateTime updatedTime;
    @TableLogic
    private Integer deleted;
}
