package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ai_agent")
public class AiAgent {

    @TableId(type = IdType.AUTO)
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

    private LocalDateTime updatedTime;
}