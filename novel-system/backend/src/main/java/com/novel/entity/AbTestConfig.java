package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * A/B测试配置实体
 */
@Data
@TableName("ab_test_config")
public class AbTestConfig {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 测试名称 */
    private String testName;
    
    /** 测试编码（唯一标识） */
    private String testCode;
    
    /** 测试类型 */
    private String testType;
    
    /** 对照组配置（JSON格式） */
    private String controlGroupConfig;
    
    /** 实验组配置（JSON格式） */
    private String experimentGroupConfig;
    
    /** 流量分配比例（0-1之间的小数） */
    private BigDecimal trafficSplit;
    
    /** 测试开始时间 */
    private LocalDateTime startTime;
    
    /** 测试结束时间 */
    private LocalDateTime endTime;
    
    /** 状态：0-未开始，1-进行中，2-已结束 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
