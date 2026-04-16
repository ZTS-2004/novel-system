package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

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
    private BigDecimal price;
    private Integer isFree;
    private Integer isVip;
    private Integer status;
    private Integer wordCountStatus;
    private String reviewReason;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String offlineReason;
    private Long offlineOperatorId;
    private LocalDateTime offlineTime;
}
