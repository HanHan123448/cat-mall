package com.catmall.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AnnouncementVO {
    private Long id;
    private String title;
    private String content;
    private String type;
    private Integer sort;
    private LocalDateTime createTime;
}
