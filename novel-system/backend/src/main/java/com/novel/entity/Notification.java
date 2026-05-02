package com.novel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notification")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(exist = false)
    private Long adminId;

    private Long userId;

    private String type;

    private String title;

    private String content;

    private String coverImage;

    private Integer priority;

    private Integer status;

    private LocalDateTime publishTime;

    private LocalDateTime createTime;

    private LocalDateTime readTime;

    private Long relatedId;

    private String relatedType;

    private Integer isRead;

    private Integer retryCount;

    private String lastError;

    /** 已废弃，使用 relatedId + relatedType 替代 */
    @Deprecated
    @TableField(exist = false)
    private String targetType;

    /** 已废弃，使用 relatedId + relatedType 替代 */
    @Deprecated
    @TableField(exist = false)
    private String targetValue;

    /** 已废弃，使用 relatedId + relatedType 替代 */
    @Deprecated
    @TableField(exist = false)
    private Long novelId;

    /** 已废弃，使用 relatedId + relatedType 替代 */
    @Deprecated
    @TableField(exist = false)
    private Long chapterId;

    private String jumpPath;

    private String extParams;
}
