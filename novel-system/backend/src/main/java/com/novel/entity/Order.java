package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单表实体类
 * 注意：order 是 MySQL 保留字，使用反引号包裹
 */
@Data
@TableName("`order`")
public class Order {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单编号（唯一） */
    private String orderNo;

    /** 用户ID */
    private Long userId;

    /** 小说ID（整本购买时有值） */
    private Long novelId;

    /** 章节ID（单章购买时有值） */
    private Long chapterId;

    /**
     * 订单类型
     * 1-整本购买
     * 2-单章购买
     * 3-充值
     */
    private Integer orderType;

    /** 订单总金额 */
    private BigDecimal totalAmount;

    /** 实付金额 */
    private BigDecimal payAmount;

    /** 充值金额部分 */
    private BigDecimal rechargeAmount;

    /** 赠送金额部分 */
    private BigDecimal giftAmount;

    /** 支付方式 balance/alipay/wechat */
    private String paymentMethod;

    /** 第三方订单号 */
    private String thirdPartyOrderNo;

    /**
     * 订单状态
     * 0-待支付
     * 1-已支付
     * 2-已取消
     * 3-已退款
     * 4-退款中
     */
    private Integer status;

    /** 取消/退款原因 */
    private String cancelReason;

    /** 操作人ID（管理员操作时记录） */
    private Long operateId;

    /** 逻辑删除: 0-正常, 1-已删除 */
    @TableLogic
    private Integer deleted;

    /** 支付时间 */
    private LocalDateTime paymentTime;

    /** 订单过期时间 */
    private LocalDateTime expireTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
