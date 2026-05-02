package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 小说表实体类
 */
@Data
@TableName("novel")
public class Novel {
    /** 小说ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 小说标题 */
    private String title;
    
    /** 封面URL */
    private String cover;
    
    /** 分类 */
    private String category;
    
    /** 简介 */
    private String intro;
    
    /** 作者ID */
    private Long authorId;
    
    /** 作者笔名 */
    private String authorName;
    
    /** 价格（单位：阅币） */
    private BigDecimal price;
    
    /** 总字数 */
    private Integer wordCount;
    
    /** 章节数 */
    private Integer chapterCount;
    
    /** 状态: 0-草稿, 1-待审核, 2-审核通过, 3-审核驳回, 4-已下架 */
    private Integer status;
    
    /** 是否签约: 0-未签约, 1-已签约 */
    private Integer isSigned;
    
    /** 是否完结: 0-连载中, 1-已完结 */
    private Integer isCompleted;
    
    /** 是否VIP: 0-免费, 1-VIP */
    private Integer isVip;
    
    /** 阅读量 */
    private Integer readCount;
    
    /** 收藏数 */
    private Integer collectCount;
    
    /** 推荐数 */
    private Integer recommendCount;
    
    /** 月票数 */
    private Integer monthlyTicketCount;
    
    /** 评分（1-5分） */
    private BigDecimal rating;
    
    /** 评分人数 */
    private Integer ratingCount;
    
    /** 审核驳回原因 */
    private String reviewReason;
    
    /** 推荐等级: 0-无, 1-普通推荐, 2-热门推荐, 3-首页推荐 */
    private Integer recommendLevel;
    
    /** 推荐权重（数值越大越靠前） */
    private Integer recommendWeight;
    
    /** 最新章节ID */
    private Long lastChapterId;
    
    /** 最新章节标题 */
    private String lastChapterTitle;
    
    /** 最后更新时间 */
    private LocalDateTime lastUpdateTime;
    
    /** 创建人ID */
    private Long createBy;
    
    /** 更新人ID */
    private Long updateBy;
    
    /** 逻辑删除: 0-正常, 1-已删除 */
    @TableLogic
    private Integer deleted;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
