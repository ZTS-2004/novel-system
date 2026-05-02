package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * VIP套餐实体
 */
@Data
@TableName("vip_package")
public class VipPackage {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 套餐名称 */
    private String name;
    
    /** 有效期天数 */
    private Integer durationDays;
    
    /** 套餐价格 */
    private BigDecimal price;
    
    /** 折扣率（0-1之间的小数） */
    private BigDecimal discount;
    
    /** 套餐描述 */
    private String description;
    
    /** 排序序号（数值越小越靠前） */
    private Integer sortOrder;
    
    /** 状态：0-下架，1-上架 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
