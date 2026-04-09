package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("recharge_package")
public class RechargePackage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private BigDecimal price;
    private Integer coins;
    private Integer bonusCoins;
    private Boolean isRecommended;
    private String packageName;
    private Integer sortOrder;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
