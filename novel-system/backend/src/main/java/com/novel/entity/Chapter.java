package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 章节表实体类
 */
@Data
@TableName("chapter")
public class Chapter {
    /** 章节ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 小说ID */
    private Long novelId;
    
    /** 章节标题 */
    private String title;
    
    /** 章节内容 */
    private String content;
    
    /** 章节排序 */
    private Integer chapterOrder;
    
    /** 卷名 */
    private String volumeName;
    
    /** 字数 */
    private Integer wordCount;
    
    /** 价格（单位：元） */
    private BigDecimal price;
    
    /** 是否免费: 0-收费, 1-免费 */
    private Integer isFree;
    
    /** 是否VIP: 0-普通, 1-VIP */
    private Integer isVip;
    
    /** 状态: 0-草稿, 1-待审核, 2-审核通过, 3-审核驳回, 4-已下架 */
    private Integer status;
    
    /** 字数状态: 0-不达标, 1-达标 */
    private Integer wordCountStatus;
    
    /** 审核驳回原因 */
    private String reviewReason;
    
    /** 发布时间 */
    private LocalDateTime publishTime;
    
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
    
    /** 下架原因 */
    private String offlineReason;
    
    /** 下架操作人ID */
    private Long offlineOperatorId;
    
    /** 下架时间 */
    private LocalDateTime offlineTime;
}
