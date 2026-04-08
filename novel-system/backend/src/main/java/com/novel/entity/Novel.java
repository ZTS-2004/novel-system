package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("novel")
public class Novel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String cover;
    private String category;
    private String intro;
    private Long authorId;
    private String authorName;
    private BigDecimal price;
    private Integer wordCount;
    private Integer chapterCount;
    private Integer status;
    private Integer isSigned;
    private Integer isCompleted;
    private Integer isVip;
    private Integer readCount;
    private Integer collectCount;
    private Integer recommendCount;
    private Integer monthlyTicketCount;
    private BigDecimal rating;
    private Integer ratingCount;
    private String reviewReason;
    private Integer recommendLevel;
    private Integer recommendWeight;
    private Long lastChapterId;
    private String lastChapterTitle;
    private LocalDateTime lastUpdateTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
