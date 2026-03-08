package com.eco.volunteer.controller;

import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.common.Result;
import com.eco.volunteer.entity.ActivityCheckin;
import com.eco.volunteer.service.ActivityCheckinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/checkins")
public class ActivityCheckinController {

    @Autowired
    private ActivityCheckinService checkinService;

    @PostMapping("/{activityId}")
    public Result<Void> checkin(HttpServletRequest request, @PathVariable Long activityId) {
        Long userId = (Long) request.getAttribute("userId");
        checkinService.checkin(activityId, userId);
        return Result.success("签到成功", null);
    }

    @PutMapping("/{activityId}/checkout")
    public Result<Void> checkout(HttpServletRequest request, @PathVariable Long activityId) {
        Long userId = (Long) request.getAttribute("userId");
        checkinService.checkout(activityId, userId);
        return Result.success("签退成功", null);
    }

    @GetMapping
    public Result<PageResult<ActivityCheckin>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) Long userId) {
        return Result.success(checkinService.getPage(page, size, activityId, userId));
    }

    @GetMapping("/my")
    public Result<PageResult<ActivityCheckin>> getMyCheckins(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(checkinService.getMyCheckins(page, size, userId));
    }
}
