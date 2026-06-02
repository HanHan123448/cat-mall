package com.catmall.service;

import com.catmall.dto.CartAddDTO;
import com.catmall.dto.CartUpdateDTO;
import com.catmall.vo.CartVO;
import java.util.List;

public interface CartService {

    /**
     * List cart items with product and SKU info, calculate availability.
     */
    List<CartVO> listByUserId(Long userId);

    /**
     * Add item to cart. If same userId+skuId exists, increment quantity; else insert.
     */
    void add(Long userId, CartAddDTO dto);

    void updateItem(Long id, Long userId, CartUpdateDTO dto);

    void deleteItem(Long id, Long userId);

    void clearCart(Long userId);

    /**
     * Select or deselect all cart items for the user.
     */
    void selectAll(Long userId, Boolean selected);
}
