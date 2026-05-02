package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI客服代理实体
 */
@Data
@TableName("ai_agent")
public class AiAgent {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联用户ID */
    private Long userId;

    /** 代理名称 */
    private String agentName;

    /** 头像URL */
    private String avatar;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 最大并发会话数 */
    private Integer maxConversations;

    /** 当前会话数 */
    private Integer currentConversations;

    /** 累计服务次数 */
    private Integer totalServed;

    /** 平均评分 */
    private BigDecimal avgRating;

    /** 创建时间 */
    @com.baomidou.mybatisplus.annotation.TableField("created_time")
    private LocalDateTime createTime;

    /** 更新时间 */
    @com.baomidou.mybatisplus.annotation.TableField("updated_time")
    private LocalDateTime updateTime;
}