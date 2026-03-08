package com.eco.volunteer.controller;

import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.common.Result;
import com.eco.volunteer.dto.FeedbackDTO;
import com.eco.volunteer.entity.Feedback;
import com.eco.volunteer.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping
    public Result<Void> create(HttpServletRequest request, @Valid @RequestBody FeedbackDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        feedbackService.createFeedback(dto, userId);
        return Result.success("评价成功", null);
    }

    @GetMapping
    public Result<PageResult<Feedback>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) Long userId) {
        return Result.success(feedbackService.getPage(page, size, activityId, userId));
    }

    @GetMapping("/activity/{activityId}")
    public Result<PageResult<Feedback>> getByActivity(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(feedbackService.getByActivity(page, size, activityId));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        feedbackService.deleteFeedback(id);
        return Result.success();
    }
}
