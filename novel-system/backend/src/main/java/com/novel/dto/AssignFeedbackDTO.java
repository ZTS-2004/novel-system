package com.novel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 分配反馈处理人DTO
 */
@Data
public class AssignFeedbackDTO {
    /**
     * 处理人ID
     */
    @NotNull(message = "处理人ID不能为空")
    private Long handlerId;
    
    /**
     * 处理人姓名
     */
    @NotBlank(message = "处理人姓名不能为空")
    private String handlerName;
    
    /**
     * 所属部门
     */
    private String department;
    
    /**
     * 分配备注
     */
    private String assignNote;
}
