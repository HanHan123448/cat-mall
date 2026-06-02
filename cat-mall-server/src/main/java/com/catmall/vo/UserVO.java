package com.catmall.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String openid;
    private String nickname;
    private String avatar;
    private String phone;
    private Integer gender;
    private Integer status;
    private Integer vipLevel;
    private LocalDateTime vipExpireTime;
    private BigDecimal balance;
    private Integer points;
    private Integer totalPointsEarned;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createTime;
}
