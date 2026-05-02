package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评论点赞实体
 */
@Data
@TableName("comment_like")
public class CommentLike {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 评论ID */
    private Long commentId;
    
    /** 点赞用户ID */
    private Long userId;
    
    /** 创建时间 */
    private LocalDateTime createTime;
}
