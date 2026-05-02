package com.novel.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现申请实体
 */
@Data
@TableName("withdrawal")
public class Withdrawal {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    private Long userId;
    
    /** 提现金额 */
    private BigDecimal amount;
    
    /** 开户银行 */
    private String bankName;
    
    /** 银行卡号 */
    private String bankAccount;
    
    /** 真实姓名 */
    private String realName;
    
    /** 状态：0-待审核，1-审核通过，2-已打款，3-已拒绝 */
    private Integer status;
    
    /** 拒绝原因 */
    private String reason;
    
    /** 审核管理员ID */
    private Long adminId;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
