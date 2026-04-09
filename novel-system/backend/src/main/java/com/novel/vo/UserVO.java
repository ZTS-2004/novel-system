package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String role;
    private BigDecimal balance;
    private BigDecimal rechargeBalance;
    private BigDecimal giftBalance;
    private Integer status;
    private Integer gender;
    private String email;
    private String avatar;
    private String penName;
    private LocalDateTime createTime;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginTime;
    private Integer novelCount;
    private Integer commentCount;
}