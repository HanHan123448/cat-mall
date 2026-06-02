package com.catmall.vo;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CheckinVO {
    private Boolean isCheckedIn;
    private Integer consecutiveDays;
    private Integer todayPoints;
    private LocalDate checkinDate;
    private Integer pointsEarned;
}
