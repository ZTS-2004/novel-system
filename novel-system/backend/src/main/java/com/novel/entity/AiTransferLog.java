package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ai_transfer_log")
public class AiTransferLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long conversationId;

    private String fromSource;

    private String toSource;

    private String transferReason;

    private Long agentId;

    private LocalDateTime transferTime;
}