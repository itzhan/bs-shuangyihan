package com.eco.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.ActivityDTO;
import com.eco.volunteer.entity.Activity;

public interface ActivityService extends IService<Activity> {
    PageResult<Activity> getPage(Integer page, Integer size, String keyword, Long categoryId, Integer status);
    PageResult<Activity> getPublicPage(Integer page, Integer size, String keyword, Long categoryId);
    Activity getDetail(Long id);
    void createActivity(ActivityDTO dto, Long organizerId);
    void updateActivity(Long id, ActivityDTO dto);
    void deleteActivity(Long id);
    void updateStatus(Long id, Integer status);
}
