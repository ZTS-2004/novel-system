package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI会话实体
 */
@Data
@TableName("ai_conversation")
public class AiConversation {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 会话ID（唯一标识） */
    private String sessionId;

    /** 会话状态：0-进行中，1-已结束，2-已转人工 */
    private Integer status;

    /** 意图类型 */
    private String intentType;

    /** 会话来源 */
    private String source;

    /** 接待的AI代理ID */
    private Long agentId;

    /** 会话开始时间 */
    private LocalDateTime startTime;

    /** 会话结束时间 */
    private LocalDateTime endTime;

    /** 用户评分 */
    private Integer rating;

    /** 创建时间 */
    @com.baomidou.mybatisplus.annotation.TableField("created_time")
    private LocalDateTime createTime;

    /** 更新时间 */
    @com.baomidou.mybatisplus.annotation.TableField("updated_time")
    private LocalDateTime updateTime;
}