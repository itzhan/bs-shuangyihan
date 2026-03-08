package com.eco.volunteer.controller;

import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.common.Result;
import com.eco.volunteer.dto.AnnouncementDTO;
import com.eco.volunteer.entity.Announcement;
import com.eco.volunteer.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    // ======== 公开接口 ========
    @GetMapping("/public/list")
    public Result<PageResult<Announcement>> getPublicList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(announcementService.getPublicPage(page, size));
    }

    @GetMapping("/public/{id}")
    public Result<Announcement> getPublicDetail(@PathVariable Long id) {
        return Result.success(announcementService.getDetail(id));
    }

    // ======== 管理接口 ========
    @GetMapping
    public Result<PageResult<Announcement>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer type) {
        return Result.success(announcementService.getPage(page, size, keyword, type));
    }

    @GetMapping("/{id}")
    public Result<Announcement> getDetail(@PathVariable Long id) {
        return Result.success(announcementService.getDetail(id));
    }

    @PostMapping
    public Result<Void> create(HttpServletRequest request, @Valid @RequestBody AnnouncementDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        announcementService.createAnnouncement(dto, userId);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody AnnouncementDTO dto) {
        announcementService.updateAnnouncement(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        announcementService.deleteAnnouncement(id);
        return Result.success();
    }
}
