package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 新闻公告表实体类
 */
@Data
@TableName("news")
public class News {
    /** 新闻ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 标题 */
    private String title;
    
    /** 内容 */
    private String content;
    
    /** 摘要 */
    private String summary;
    
    /** 封面图片URL */
    private String coverImage;
    
    /** 分类 */
    private String category;
    
    /** 发布时间 */
    private LocalDateTime publishTime;
    
    /** 浏览量 */
    private Integer viewCount;
    
    /** 状态: 0-草稿, 1-已发布, 2-已下架 */
    private Integer status;
    
    /** 是否轮播图: 0-否, 1-是 */
    private Integer isCarousel;
    
    /** 轮播排序（数值越小越靠前） */
    private Integer carouselOrder;
    
    /** 跳转链接 */
    private String redirectUrl;
    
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
