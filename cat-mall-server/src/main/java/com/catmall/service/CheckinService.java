package com.catmall.service;

import com.catmall.vo.CheckinVO;

public interface CheckinService {

    /**
     * Daily checkin: check if already checked in today, calculate consecutive days,
     * give 5 base + 10 bonus if 7 consecutive days, save checkin + points record,
     * update user.points.
     */
    CheckinVO checkin(Long userId);

    /**
     * Get today's checkin status.
     */
    CheckinVO getStatus(Long userId);
}
