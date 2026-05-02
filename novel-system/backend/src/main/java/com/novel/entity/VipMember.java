package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * VIP会员实体
 */
@Data
@TableName("vip_member")
public class VipMember {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    private Long userId;
    
    /** 购买的套餐ID */
    private Long packageId;
    
    /** VIP开始时间 */
    private LocalDateTime startTime;
    
    /** VIP到期时间 */
    private LocalDateTime endTime;
    
    /** 状态：0-未激活，1-已激活，2-已过期 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
