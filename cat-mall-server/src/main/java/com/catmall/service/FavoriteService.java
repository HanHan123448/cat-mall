package com.catmall.service;

import com.catmall.vo.FavoriteVO;
import java.util.List;

public interface FavoriteService {

    List<FavoriteVO> listByUserId(Long userId);

    /**
     * Add favorite if not already exists.
     */
    void add(Long userId, Long productId);

    void remove(Long userId, Long productId);
}
