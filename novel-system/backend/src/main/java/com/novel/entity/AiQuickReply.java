package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI快捷回复实体
 */
@Data
@TableName("ai_quick_reply")
public class AiQuickReply {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 触发关键词 */
    private String keyword;

    /** 回复内容 */
    private String content;

    /** 分类 */
    private String category;

    /** 排序序号（数值越小越靠前） */
    private Integer sortOrder;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @com.baomidou.mybatisplus.annotation.TableField("created_time")
    private LocalDateTime createTime;

    /** 更新时间 */
    @com.baomidou.mybatisplus.annotation.TableField("updated_time")
    private LocalDateTime updateTime;
}