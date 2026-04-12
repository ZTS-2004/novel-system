package com.novel.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuthorApplyEnhancedDTO {
    @NotBlank(message = "笔名不能为空")
    private String penName;
    private String reason;
    @NotBlank(message = "真实姓名不能为空")
    private String realName;
    @NotBlank(message = "身份证号不能为空")
    private String idCard;
    private String idCardFront;
    private String idCardBack;
    private String qualificationDocs;
    private String writingSample;
    private String category;
}
