package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI知识库实体
 */
@Data
@TableName("ai_knowledge")
public class AiKnowledge {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类ID */
    private Long categoryId;

    /** 问题内容 */
    private String question;

    /** 问题关键词（逗号分隔） */
    private String questionKeywords;

    /** 答案内容 */
    private String answer;

    /** 相似问题（JSON数组） */
    private String similarQuestions;

    /** 优先级（数值越高越优先） */
    private Integer priority;

    /** 命中次数 */
    private Integer hitCount;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @com.baomidou.mybatisplus.annotation.TableField("created_time")
    private LocalDateTime createTime;

    /** 更新时间 */
    @com.baomidou.mybatisplus.annotation.TableField("updated_time")
    private LocalDateTime updateTime;
}