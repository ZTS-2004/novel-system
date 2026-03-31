package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("news")
public class News {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    
    private String content;
    
    private String summary;
    
    private String coverImage;
    
    private String category;
    
    private LocalDateTime publishTime;
    
    private Integer viewCount;
    
    private Integer status;
    
    private Integer isCarousel;
    
    private Integer carouselOrder;
    
    private String redirectUrl;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}