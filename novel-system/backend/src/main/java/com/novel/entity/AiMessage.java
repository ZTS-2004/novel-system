package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI会话消息实体
 */
@Data
@TableName("ai_message")
public class AiMessage {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属会话ID */
    private Long conversationId;

    /** 发送者类型：user-用户，ai-AI客服，human-人工客服 */
    private String senderType;

    /** 消息内容 */
    private String content;

    /** 是否加密：0-否，1-是 */
    private Integer encrypted;

    /** 消息类型：text-文本，image-图片，card-卡片 */
    private String messageType;

    /** 附加元数据（JSON格式） */
    private String metadata;

    /** 创建时间 */
    @com.baomidou.mybatisplus.annotation.TableField("created_time")
    private LocalDateTime createTime;
}