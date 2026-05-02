package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI转人工日志实体
 */
@Data
@TableName("ai_transfer_log")
public class AiTransferLog {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属会话ID */
    private Long conversationId;

    /** 转接前来源 */
    private String fromSource;

    /** 转接后目标 */
    private String toSource;

    /** 转接原因 */
    private String transferReason;

    /** 接收的AI代理ID或人工客服ID */
    private Long agentId;

    /** 转接时间 */
    private LocalDateTime transferTime;
}