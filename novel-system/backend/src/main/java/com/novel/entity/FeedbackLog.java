package com.novel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 反馈处理日志实体
 */
@Data
@TableName("feedback_log")
public class FeedbackLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联的反馈ID */
    private Long feedbackId;

    /** 操作人ID */
    private Long operatorId;

    /** 操作人姓名 */
    private String operatorName;

    /** 操作类型：处理/关闭/转交/备注等 */
    private String action;

    /** 操作内容/处理结果 */
    private String content;

    /** 操作前状态 */
    private String previousStatus;

    /** 操作后状态 */
    private String newStatus;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
