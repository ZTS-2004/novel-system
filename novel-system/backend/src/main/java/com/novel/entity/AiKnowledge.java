package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ai_knowledge")
public class AiKnowledge {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long categoryId;

    private String question;

    private String questionKeywords;

    private String answer;

    private String similarQuestions;

    private Integer priority;

    private Integer hitCount;

    private Integer status;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}