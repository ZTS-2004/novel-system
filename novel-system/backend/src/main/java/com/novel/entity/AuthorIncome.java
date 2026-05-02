package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作者收入实体
 */
@Data
@TableName("author_income")
public class AuthorIncome {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 作者用户ID */
    private Long authorId;
    
    /** 小说ID */
    private Long novelId;
    
    /** 关联订单ID */
    private Long orderId;
    
    /** 收入金额 */
    private BigDecimal amount;
    
    /** 平台分成金额 */
    private BigDecimal platformAmount;
    
    /** 收入类型：chapter-章节收入，novel-整本收入，reward-打赏 */
    private String type;
    
    /** 状态：0-待结算，1-已结算 */
    private Integer status;
    
    /** 购买用户ID */
    private Long userId;
    
    /** 小说标题 */
    private String novelTitle;
    
    /** 章节ID */
    private Long chapterId;
    
    /** 收入来源 */
    private String source;
    
    /** 结算状态：0-未结算，1-已结算 */
    private Integer settleStatus;
    
    /** 结算月份（格式：2026-04） */
    private String settleMonth;
    
    /** 逻辑删除：0-正常，1-已删除 */
    @TableLogic
    private Integer deleted;
    
    /** 创建时间 */
    private LocalDateTime createTime;
}
