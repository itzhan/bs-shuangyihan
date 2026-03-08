package com.eco.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.FeedbackDTO;
import com.eco.volunteer.entity.Feedback;

public interface FeedbackService extends IService<Feedback> {
    void createFeedback(FeedbackDTO dto, Long userId);
    PageResult<Feedback> getPage(Integer page, Integer size, Long activityId, Long userId);
    PageResult<Feedback> getByActivity(Integer page, Integer size, Long activityId);
    void deleteFeedback(Long id);
}
