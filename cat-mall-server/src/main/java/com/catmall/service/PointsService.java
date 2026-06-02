package com.catmall.service;

import com.catmall.common.PageResult;
import com.catmall.dto.PointsExchangeDTO;
import com.catmall.vo.PointsProductVO;
import com.catmall.vo.PointsRecordVO;
import java.util.List;

public interface PointsService {

    PageResult<PointsProductVO> listProducts(int page, int pageSize);

    PointsProductVO getProductDetail(Long id);

    /**
     * Exchange points product: validate points and stock, deduct points,
     * create order for cash portion, deduct stock, create points record.
     */
    void exchange(Long userId, PointsExchangeDTO dto);

    List<PointsRecordVO> listRecords(Long userId);
}
