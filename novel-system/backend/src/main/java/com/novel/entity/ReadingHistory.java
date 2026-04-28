package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 阅读历史表实体类
 */
@Data
@TableName("reading_history")
public class ReadingHistory {
    /** 历史记录ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    private Long userId;
    
    /** 小说ID */
    private Long novelId;
    
    /** 章节ID */
    private Long chapterId;
    
    /** 章节排序 */
    private Integer chapterOrder;
    
    /** 阅读进度（百分比） */
    private Integer progress;
    
    /** 逻辑删除: 0-正常, 1-已删除 */
    @TableLogic
    private Integer deleted;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
