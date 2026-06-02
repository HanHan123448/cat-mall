package com.catmall.service;

import com.catmall.dto.RechargeApplyDTO;
import com.catmall.vo.RechargeVO;
import java.util.List;

public interface RechargeService {

    /**
     * Apply recharge: create recharge record.
     */
    RechargeVO apply(Long userId, RechargeApplyDTO dto);

    List<RechargeVO> listRecords(Long userId);
}
