package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 存储用户基本信息，包括用户名、密码、角色、余额等
 * role: ADMIN-管理员 AUTHOR-作者 USER-普通用户
 * status: 0-禁用 1-正常
 */
@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String role;
    private BigDecimal rechargeBalance;
    private BigDecimal giftBalance;
    private Integer status;
    private Integer gender;
    private String email;
    private String avatar;
    private String penName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}