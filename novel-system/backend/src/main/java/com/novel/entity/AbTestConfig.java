package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ab_test_config")
public class AbTestConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String testName;
    private String testCode;
    private String testType;
    private String controlGroupConfig;
    private String experimentGroupConfig;
    private BigDecimal trafficSplit;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
