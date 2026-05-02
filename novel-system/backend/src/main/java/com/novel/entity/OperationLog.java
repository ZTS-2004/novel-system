package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作日志实体
 */
@Data
@TableName("operation_log")
public class OperationLog {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 操作人ID */
    private Long operatorId;
    
    /** 操作人姓名 */
    private String operatorName;
    
    /** 操作人角色 */
    private String operatorRole;
    
    /** 操作类型（如：新增、修改、删除、审核等） */
    private String action;
    
    /** 目标类型（如：novel、chapter、user等） */
    private String targetType;
    
    /** 目标ID */
    private Long targetId;
    
    /** 操作详情（JSON格式） */
    private String detail;
    
    /** 操作IP地址 */
    private String ip;
    
    /** 用户代理信息 */
    private String userAgent;
    
    /** 操作状态：0-失败，1-成功 */
    private Integer status;
    
    /** 错误信息（失败时记录） */
    private String errorMessage;
    
    /** 创建时间 */
    @com.baomidou.mybatisplus.annotation.TableField("created_time")
    private LocalDateTime createTime;
}
