package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购买订单表实体类
 */
@Data
@TableName("purchase")
public class Purchase {
    /** 购买订单ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 订单号 */
    private String orderNo;
    
    /** 用户ID */
    private Long userId;
    
    /** 小说ID */
    private Long novelId;
    
    /** 章节ID */
    private Long chapterId;
    
    /** 购买类型: 1-整本购买, 2-单章购买 */
    private Integer purchaseType;
    
    /** 支付金额（单位：元） */
    private BigDecimal amount;
    
    /** 充值金额（单位：元） */
    private BigDecimal rechargeAmount;
    
    /** 礼金金额（单位：元） */
    private BigDecimal giftAmount;
    
    /** 支付方式: alipay/wechat/balance */
    private String paymentMethod;
    
    /** 第三方订单号 */
    private String thirdPartyOrderNo;
    
    /** 状态: 0-待支付, 1-已支付, 2-已取消, 3-已退款 */
    private Integer status;
    
    /** 是否豁免: 0-否, 1-是 */
    private Integer isWaived;
    
    /** 豁免ID */
    private Long waiveId;
    
    /** 取消原因 */
    private String cancelReason;
    
    /** 操作人ID */
    private Long operateId;
    
    /** 逻辑删除: 0-正常, 1-已删除 */
    @TableLogic
    private Integer deleted;
    
    /** 支付时间 */
    private LocalDateTime paymentTime;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
