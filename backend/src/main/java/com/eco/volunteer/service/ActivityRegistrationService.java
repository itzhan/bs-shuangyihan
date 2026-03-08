package com.eco.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.RegistrationDTO;
import com.eco.volunteer.dto.ReviewDTO;
import com.eco.volunteer.entity.ActivityRegistration;

public interface ActivityRegistrationService extends IService<ActivityRegistration> {
    void register(RegistrationDTO dto, Long userId);
    void cancel(Long id, Long userId);
    void review(Long id, ReviewDTO dto, Long reviewerId);
    PageResult<ActivityRegistration> getPage(Integer page, Integer size, Long activityId, Long userId, Integer status);
    PageResult<ActivityRegistration> getMyRegistrations(Integer page, Integer size, Long userId, Integer status);
}
