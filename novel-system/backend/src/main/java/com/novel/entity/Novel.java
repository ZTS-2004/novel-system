package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 小说实体类
 * 存储小说基本信息，包括标题、作者、分类、价格、状态等
 * status: 0-待审核 1-已通过 2-已拒绝 3-已下架
 */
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
    private Integer status;
    private Integer readCount;
    private Integer wordCount;
    private Integer monthlyTicketCount;
    private String reviewReason;
    private BigDecimal rating;
    private Integer ratingCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}