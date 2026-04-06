package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 章节实体类
 * 存储小说章节内容，包括标题、内容、字数、排序等
 * status: 0-待审核 1-已通过 2-已拒绝 3-已下架
 */
@Data
@TableName("chapter")
public class Chapter {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long novelId;
    private String title;
    private String content;
    private Integer chapterOrder;
    private Integer wordCount;
    private Integer status;
    private String reviewReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String offlineReason;
    private Long offlineOperatorId;
    private LocalDateTime offlineTime;
}