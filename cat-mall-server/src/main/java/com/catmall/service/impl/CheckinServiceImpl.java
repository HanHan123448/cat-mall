package com.catmall.service.impl;

import com.catmall.common.BusinessException;
import com.catmall.common.constant.PointsTypeEnum;
import com.catmall.entity.Checkin;
import com.catmall.entity.PointsRecord;
import com.catmall.entity.User;
import com.catmall.mapper.CheckinMapper;
import com.catmall.mapper.PointsRecordMapper;
import com.catmall.mapper.UserMapper;
import com.catmall.service.CheckinService;
import com.catmall.vo.CheckinVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinServiceImpl implements CheckinService {

    private final CheckinMapper checkinMapper;
    private final UserMapper userMapper;
    private final PointsRecordMapper pointsRecordMapper;

    @Override
    public CheckinVO checkin(Long userId) {
        LocalDate today = LocalDate.now();

        // Check if already checked in today
        Checkin todayCheckin = checkinMapper.selectByUserIdAndDate(userId, today);
        if (todayCheckin != null) {
            throw new BusinessException("今日已签到");
        }

        // Calculate consecutive days
        LocalDate yesterday = today.minusDays(1);
        Checkin yesterdayCheckin = checkinMapper.selectByUserIdAndDate(userId, yesterday);
        int consecutiveDays = (yesterdayCheckin != null ? yesterdayCheckin.getConsecutiveDays() : 0) + 1;

        // Calculate points: 5 base + 10 bonus if consecutive 7 days
        int pointsEarned = 5;
        if (consecutiveDays % 7 == 0) {
            pointsEarned += 10;
        }

        // Save checkin record
        Checkin checkin = new Checkin();
        checkin.setUserId(userId);
        checkin.setCheckinDate(today);
        checkin.setPointsEarned(pointsEarned);
        checkin.setConsecutiveDays(consecutiveDays);
        checkinMapper.insert(checkin);

        // Update user points
        User user = userMapper.selectById(userId);
        user.setPoints(user.getPoints() != null ? user.getPoints() + pointsEarned : pointsEarned);
        user.setTotalPointsEarned(user.getTotalPointsEarned() != null ? user.getTotalPointsEarned() + pointsEarned : pointsEarned);
        userMapper.updateById(user);

        // Save points record
        PointsRecord pointsRecord = new PointsRecord();
        pointsRecord.setUserId(userId);
        pointsRecord.setType(PointsTypeEnum.CHECKIN);
        pointsRecord.setAmount(pointsEarned);
        pointsRecord.setBalance(user.getPoints());
        pointsRecord.setRemark("每日签到" + (consecutiveDays % 7 == 0 ? "（连续7天额外奖励）" : ""));
        pointsRecordMapper.insert(pointsRecord);

        log.info("User {} checked in: day={}, consecutive={}, points={}", userId, today, consecutiveDays, pointsEarned);

        CheckinVO vo = new CheckinVO();
        vo.setIsCheckedIn(true);
        vo.setConsecutiveDays(consecutiveDays);
        vo.setPointsEarned(pointsEarned);
        vo.setTodayPoints(pointsEarned);
        vo.setCheckinDate(today);
        return vo;
    }

    @Override
    public CheckinVO getStatus(Long userId) {
        LocalDate today = LocalDate.now();
        Checkin todayCheckin = checkinMapper.selectByUserIdAndDate(userId, today);

        CheckinVO vo = new CheckinVO();
        if (todayCheckin != null) {
            vo.setIsCheckedIn(true);
            vo.setConsecutiveDays(todayCheckin.getConsecutiveDays());
            vo.setPointsEarned(todayCheckin.getPointsEarned());
            vo.setTodayPoints(todayCheckin.getPointsEarned());
            vo.setCheckinDate(today);
        } else {
            vo.setIsCheckedIn(false);
            // Calculate would-be consecutive days
            LocalDate yesterday = today.minusDays(1);
            Checkin yesterdayCheckin = checkinMapper.selectByUserIdAndDate(userId, yesterday);
            vo.setConsecutiveDays(yesterdayCheckin != null ? yesterdayCheckin.getConsecutiveDays() : 0);
            vo.setPointsEarned(0);
            vo.setTodayPoints(0);
            vo.setCheckinDate(null);
        }
        return vo;
    }
}
