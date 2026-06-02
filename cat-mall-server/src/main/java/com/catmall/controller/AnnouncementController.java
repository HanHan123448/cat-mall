package com.catmall.controller;

import com.catmall.common.Result;
import com.catmall.service.AnnouncementService;
import com.catmall.vo.AnnouncementVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    /**
     * List all visible announcements ordered by sort.
     */
    @GetMapping
    public Result<List<AnnouncementVO>> listAll() {
        log.info("Query all announcements");
        List<AnnouncementVO> announcements = announcementService.listAll();
        return Result.ok(announcements);
    }
}
