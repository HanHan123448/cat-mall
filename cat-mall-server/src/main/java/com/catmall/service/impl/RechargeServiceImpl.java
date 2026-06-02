package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catmall.common.BusinessException;
import com.catmall.common.constant.PointsTypeEnum;
import com.catmall.dto.RechargeApplyDTO;
import com.catmall.entity.PointsRecord;
import com.catmall.entity.Recharge;
import com.catmall.entity.User;
import com.catmall.mapper.PointsRecordMapper;
import com.catmall.mapper.RechargeMapper;
import com.catmall.mapper.UserMapper;
import com.catmall.service.RechargeService;
import com.catmall.vo.RechargeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RechargeServiceImpl implements RechargeService {

    private final RechargeMapper rechargeMapper;
    private final UserMapper userMapper;
    private final PointsRecordMapper pointsRecordMapper;

    @Override
    public RechargeVO apply(Long userId, RechargeApplyDTO dto) {
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于0");
        }

        // Create recharge record
        Recharge recharge = new Recharge();
        recharge.setRechargeNo("R" + IdUtil.fastSimpleUUID().toUpperCase().substring(0, 16));
        recharge.setUserId(userId);
        recharge.setAmount(dto.getAmount());
        recharge.setStatus(1); // 1=success, mock approved
        recharge.setRemark("余额充值");
        rechargeMapper.insert(recharge);

        // Add balance to user
        User user = userMapper.selectById(userId);
        user.setBalance(user.getBalance() != null ? user.getBalance().add(dto.getAmount()) : dto.getAmount());
        userMapper.updateById(user);

        // Bonus points: 1 yuan = 1 point
        int bonusPoints = dto.getAmount().intValue();
        recharge.setBonusPoints(bonusPoints);
        rechargeMapper.updateById(recharge);

        if (bonusPoints > 0) {
            user.setPoints(user.getPoints() != null ? user.getPoints() + bonusPoints : bonusPoints);
            user.setTotalPointsEarned(user.getTotalPointsEarned() != null ? user.getTotalPointsEarned() + bonusPoints : bonusPoints);
            userMapper.updateById(user);

            PointsRecord pointsRecord = new PointsRecord();
            pointsRecord.setUserId(userId);
            pointsRecord.setType(PointsTypeEnum.RECHARGE);
            pointsRecord.setAmount(bonusPoints);
            pointsRecord.setBalance(user.getPoints());
            pointsRecord.setRemark("充值赠送积分");
            pointsRecordMapper.insert(pointsRecord);
        }

        log.info("Recharge: userId={}, amount={}, bonusPoints={}", userId, dto.getAmount(), bonusPoints);

        RechargeVO vo = new RechargeVO();
        BeanUtil.copyProperties(recharge, vo);
        return vo;
    }

    @Override
    public List<RechargeVO> listRecords(Long userId) {
        List<Recharge> recharges = rechargeMapper.selectList(
                new LambdaQueryWrapper<Recharge>()
                        .eq(Recharge::getUserId, userId)
                        .orderByDesc(Recharge::getCreateTime));
        return recharges.stream().map(r -> {
            RechargeVO vo = new RechargeVO();
            BeanUtil.copyProperties(r, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}
