package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 购买统计实体
 */
@Data
@TableName("purchase_statistics")
public class PurchaseStatistics {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 统计日期 */
    private LocalDate statDate;
    
    /** 小说ID */
    private Long novelId;
    
    /** 章节ID */
    private Long chapterId;
    
    /** 购买类型：1-整本购买，2-单章购买 */
    private Integer purchaseType;
    
    /** 购买次数 */
    private Integer purchaseCount;
    
    /** 总金额 */
    private BigDecimal totalAmount;
    
    /** 独立购买用户数 */
    private Integer uniqueUsers;
    
    /** 转化率（0-1之间的小数） */
    private BigDecimal conversionRate;
    
    /** 平均价格 */
    private BigDecimal avgPrice;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
