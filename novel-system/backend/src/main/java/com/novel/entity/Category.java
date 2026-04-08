package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 小说分类实体类
 */
@Data
@TableName("category")
public class Category {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类名称（唯一） */
    private String name;

    /** 分类描述 */
    private String description;

    /** 排序序号，默认0 */
    private Integer sortOrder;

    /** 状态 1-启用 0-禁用，默认1 */
    private Integer status;

    /** 分类图标URL */
    private String icon;

    /** 关联小说数量（非数据库字段，用于展示） */
    @TableField(exist = false)
    private Integer novelCount;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
