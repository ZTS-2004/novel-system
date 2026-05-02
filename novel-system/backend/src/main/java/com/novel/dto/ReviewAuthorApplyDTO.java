package com.novel.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 审核作者申请DTO
 */
@Data
public class ReviewAuthorApplyDTO {

    /**
     * 是否通过：true=通过，false=拒绝
     */
    @NotNull(message = "审核结果不能为空")
    private Boolean approved;

    /**
     * 拒绝理由（拒绝时必填，最大500字）
     */
    @Size(max = 500, message = "拒绝理由不能超过500字")
    private String rejectReason;
}
