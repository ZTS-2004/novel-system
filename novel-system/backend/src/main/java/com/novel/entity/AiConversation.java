package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ai_conversation")
public class AiConversation {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String sessionId;

    private Integer status;

    private String intentType;

    private String source;

    private Long agentId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer rating;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}