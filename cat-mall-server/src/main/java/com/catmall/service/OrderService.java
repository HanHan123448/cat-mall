package com.catmall.service;

import com.catmall.common.PageResult;
import com.catmall.dto.OrderCreateDTO;
import com.catmall.entity.Order;
import com.catmall.vo.OrderDetailVO;
import com.catmall.vo.OrderVO;

public interface OrderService {

    /**
     * Create order: validate stock, snapshot address, calculate totals,
     * create order + items + log, deduct stock, clear cart selected items.
     */
    Order create(Long userId, OrderCreateDTO dto);

    PageResult<OrderVO> listByUserId(Long userId, Integer status, int page, int pageSize);

    OrderDetailVO getDetail(Long orderId, Long userId);

    /**
     * Cancel order: only status=PENDING_PAY, restore stock, refund balance if used.
     */
    void cancel(Long orderId, Long userId);

    /**
     * Confirm receipt: status=PENDING_RECEIVE -> PENDING_COMMENT.
     */
    void confirmReceive(Long orderId, Long userId);
}
