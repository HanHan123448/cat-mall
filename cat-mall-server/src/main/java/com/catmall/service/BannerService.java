package com.catmall.service;

import com.catmall.vo.BannerVO;
import java.util.List;

public interface BannerService {

    /**
     * List all visible banners ordered by sort.
     */
    List<BannerVO> listAll();
}
