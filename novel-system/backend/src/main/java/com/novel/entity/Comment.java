package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评论表实体类
 */
@Data
@TableName("comment")
public class Comment {
    /** 评论ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 小说ID */
    private Long novelId;
    
    /** 用户ID */
    private Long userId;
    
    /** 父评论ID（用于回复） */
    private Long parentId;
    
    /** 评论内容 */
    private String content;
    
    /** 点赞数 */
    private Integer likeCount;
    
    /** 状态: 0-待审核, 1-已通过, 2-已驳回, 3-已删除 */
    private Integer status;
    
    /** 是否被举报: 0-否, 1-是 */
    private Integer reported;
    
    /** 逻辑删除: 0-正常, 1-已删除 */
    @TableLogic
    private Integer deleted;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
