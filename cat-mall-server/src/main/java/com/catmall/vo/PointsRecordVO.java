package com.catmall.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PointsRecordVO {
    private Long id;
    private Long userId;
    private String type;
    private Integer amount;
    private Integer balance;
    private Long orderId;
    private String remark;
    private LocalDateTime createTime;
}
