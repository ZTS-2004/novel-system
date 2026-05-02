package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值套餐实体
 */
@Data
@TableName("recharge_package")
public class RechargePackage {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 套餐价格（元） */
    private BigDecimal price;
    
    /** 到账书币数 */
    private Integer coins;
    
    /** 额外赠送书币数 */
    private Integer bonusCoins;
    
    /** 是否推荐：true-推荐，false-不推荐 */
    private Boolean isRecommended;
    
    /** 套餐名称 */
    private String packageName;
    
    /** 排序序号（数值越小越靠前） */
    private Integer sortOrder;
    
    /** 状态：0-下架，1-上架 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
