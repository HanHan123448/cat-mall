package com.catmall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_checkin")
public class Checkin {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private LocalDate checkinDate;
    private Integer pointsEarned;
    private Integer consecutiveDays;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
