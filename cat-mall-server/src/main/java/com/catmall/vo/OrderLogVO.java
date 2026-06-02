package com.catmall.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OrderLogVO {
    private Long id;
    private Integer fromStatus;
    private Integer toStatus;
    private String fromStatusName;
    private String toStatusName;
    private String operator;
    private String remark;
    private LocalDateTime createTime;
}
