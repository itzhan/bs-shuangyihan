package com.eco.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.entity.ActivityCheckin;

public interface ActivityCheckinService extends IService<ActivityCheckin> {
    void checkin(Long activityId, Long userId);
    void checkout(Long activityId, Long userId);
    PageResult<ActivityCheckin> getPage(Integer page, Integer size, Long activityId, Long userId);
    PageResult<ActivityCheckin> getMyCheckins(Integer page, Integer size, Long userId);
}
