package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 定价配置实体
 */
@Data
@TableName("pricing_config")
public class PricingConfig {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 配置键名 */
    private String configKey;
    
    /** 配置值 */
    private String configValue;
    
    /** 配置描述 */
    private String description;
    
    /** 状态：0-禁用，1-启用 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
