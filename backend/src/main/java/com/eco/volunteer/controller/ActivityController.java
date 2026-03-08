package com.eco.volunteer.controller;

import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.common.Result;
import com.eco.volunteer.dto.ActivityDTO;
import com.eco.volunteer.entity.Activity;
import com.eco.volunteer.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    // ======== 公开接口（无需登录）========

    @GetMapping("/public/list")
    public Result<PageResult<Activity>> getPublicList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        return Result.success(activityService.getPublicPage(page, size, keyword, categoryId));
    }

    @GetMapping("/public/{id}")
    public Result<Activity> getPublicDetail(@PathVariable Long id) {
        return Result.success(activityService.getDetail(id));
    }

    // ======== 管理接口（需登录）========

    @GetMapping
    public Result<PageResult<Activity>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        return Result.success(activityService.getPage(page, size, keyword, categoryId, status));
    }

    @GetMapping("/{id}")
    public Result<Activity> getDetail(@PathVariable Long id) {
        return Result.success(activityService.getDetail(id));
    }

    @PostMapping
    public Result<Void> create(HttpServletRequest request, @Valid @RequestBody ActivityDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        activityService.createActivity(dto, userId);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ActivityDTO dto) {
        activityService.updateActivity(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        activityService.updateStatus(id, status);
        return Result.success();
    }
}
