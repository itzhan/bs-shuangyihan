package com.eco.volunteer.controller;

import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.common.Result;
import com.eco.volunteer.dto.RegistrationDTO;
import com.eco.volunteer.dto.ReviewDTO;
import com.eco.volunteer.entity.ActivityRegistration;
import com.eco.volunteer.service.ActivityRegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/registrations")
public class ActivityRegistrationController {

    @Autowired
    private ActivityRegistrationService registrationService;

    @PostMapping
    public Result<Void> register(HttpServletRequest request, @Valid @RequestBody RegistrationDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        registrationService.register(dto, userId);
        return Result.success("报名成功", null);
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        registrationService.cancel(id, userId);
        return Result.success("取消报名成功", null);
    }

    @PutMapping("/{id}/review")
    public Result<Void> review(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody ReviewDTO dto) {
        Long reviewerId = (Long) request.getAttribute("userId");
        registrationService.review(id, dto, reviewerId);
        return Result.success("审核完成", null);
    }

    @GetMapping
    public Result<PageResult<ActivityRegistration>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        return Result.success(registrationService.getPage(page, size, activityId, userId, status));
    }

    @GetMapping("/my")
    public Result<PageResult<ActivityRegistration>> getMyRegistrations(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(registrationService.getMyRegistrations(page, size, userId, status));
    }
}
