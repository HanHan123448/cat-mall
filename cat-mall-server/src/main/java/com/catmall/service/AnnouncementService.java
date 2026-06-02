package com.catmall.service;

import com.catmall.vo.AnnouncementVO;
import java.util.List;

public interface AnnouncementService {

    /**
     * List all visible announcements ordered by sort.
     */
    List<AnnouncementVO> listAll();
}
