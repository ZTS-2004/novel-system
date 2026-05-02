package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * AI配置实体
 */
@Data
@TableName("ai_config")
public class AiConfig {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** AI服务提供商（如openai、qwen等） */
    private String provider;

    /** API密钥 */
    private String apiKey;

    /** API接口地址 */
    private String apiUrl;

    /** 使用的模型名称 */
    private String model;

    /** 是否为默认配置：0-否，1-是 */
    private Integer isDefault;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
