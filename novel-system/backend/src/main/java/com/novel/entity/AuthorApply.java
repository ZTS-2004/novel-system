package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("author_apply")
public class AuthorApply {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer status;
    private String penName;
    private String reason;
    private String rejectReason;
    private Long adminId;
    private LocalDateTime handleTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
    private String realName;
    private String idCard;
    private String idCardFront;
    private String idCardBack;
    private String qualificationDocs;
    private Integer identityVerified;
    private String writingSample;
    private Integer writingScore;
    private String writingComment;
    private String category;
    private String contractNo;
    private LocalDateTime contractDate;
}
