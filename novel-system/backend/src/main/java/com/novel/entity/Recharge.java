package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值订单表实体类
 */
@Data
@TableName("recharge")
public class Recharge {
    /** 充值订单ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 订单号 */
    private String orderNo;
    
    /** 用户ID */
    private Long userId;
    
    /** 充值套餐ID */
    private Long packageId;
    
    /** 充值金额（单位：元） */
    private BigDecimal amount;
    
    /** 实际到账金额（单位：元） */
    private BigDecimal rechargeAmount;
    
    /** 赠送金额（单位：元） */
    private BigDecimal giftAmount;
    
    /** 实际支付金额（单位：元） */
    private BigDecimal actualAmount;
    
    /** 额外奖励金额 */
    private BigDecimal bonus;
    
    /** 支付方式: alipay/wechat */
    private String paymentMethod;
    
    /** 支付渠道 */
    private String paymentChannel;
    
    /** 第三方订单号 */
    private String thirdPartyOrderNo;
    
    /** 状态: 0-待支付, 1-已支付, 2-已取消, 3-已退款 */
    private Integer status;
    
    /** 逻辑删除: 0-正常, 1-已删除 */
    @TableLogic
    private Integer deleted;
    
    /** 支付时间 */
    private LocalDateTime paymentTime;
    
    /** 过期时间 */
    private LocalDateTime expireTime;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
