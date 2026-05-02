package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 审核记录实体
 */
@Data
@TableName("review")
public class Review {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 目标类型：novel-小说，chapter-章节 */
    private String targetType;
    
    /** 目标ID */
    private Long targetId;
    
    /** 审核人ID */
    private Long reviewerId;
    
    /** 审核结果：0-拒绝，1-通过 */
    private Integer result;
    
    /** 审核原因/备注 */
    private String reason;
    
    /** 创建时间 */
    private LocalDateTime createTime;
}