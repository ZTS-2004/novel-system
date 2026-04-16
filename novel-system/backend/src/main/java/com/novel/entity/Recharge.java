package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("recharge")
public class Recharge {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long packageId;
    private BigDecimal amount;
    private BigDecimal rechargeAmount;
    private BigDecimal giftAmount;
    private BigDecimal actualAmount;
    private BigDecimal bonus;
    private String paymentMethod;
    private String paymentChannel;
    private String thirdPartyOrderNo;
    private Integer status;
    private LocalDateTime paymentTime;
    private LocalDateTime expireTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
