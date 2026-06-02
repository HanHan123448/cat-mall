package com.catmall.service;

import com.catmall.vo.FootprintVO;
import java.util.List;

public interface FootprintService {

    /**
     * List footprints: recent first, deduplicate by product_id.
     */
    List<FootprintVO> listByUserId(Long userId);

    /**
     * Add footprint: insert or update create_time if exists.
     */
    void add(Long userId, Long productId);

    void clearAll(Long userId);
}
