package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户表实体类
 */
@Data
@TableName("user")
public class User {
    /** 用户ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户名（唯一） */
    private String username;
    
    /** 密码（BCrypt加密） */
    private String password;
    
    /** 手机号 */
    private String phone;
    
    /** 邮箱 */
    private String email;
    
    /** 角色: 0-普通用户, 1-作者, 2-管理员 */
    private Integer role;
    
    /** 总余额（单位：元） */
    private BigDecimal balance;
    
    /** 充值余额（单位：元） */
    private BigDecimal rechargeBalance;
    
    /** 礼金余额（单位：元） */
    private BigDecimal giftBalance;
    
    /** 状态: 1-正常, 0-禁用 */
    private Integer status;
    
    /** 性别: 0-保密, 1-男, 2-女 */
    private Integer gender;
    
    /** 头像URL */
    private String avatar;
    
    /** 作者笔名 */
    private String penName;
    
    /** 个人签名 */
    private String signature;
    
    /** 最后登录时间 */
    private LocalDateTime lastLoginTime;
    
    /** 最后登录IP */
    private String lastLoginIp;
    
    /** 登录次数 */
    private Integer loginCount;
    
    /** 逻辑删除: 0-正常, 1-已删除 */
    @TableLogic
    private Integer deleted;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
