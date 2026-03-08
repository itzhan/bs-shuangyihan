package com.eco.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eco.volunteer.common.BusinessException;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.FeedbackDTO;
import com.eco.volunteer.entity.Activity;
import com.eco.volunteer.entity.Feedback;
import com.eco.volunteer.entity.SysUser;
import com.eco.volunteer.mapper.FeedbackMapper;
import com.eco.volunteer.service.ActivityService;
import com.eco.volunteer.service.FeedbackService;
import com.eco.volunteer.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements FeedbackService {

    @Autowired
    private ActivityService activityService;
    @Autowired
    private SysUserService userService;

    private void fillExtraFields(Feedback feedback) {
        if (feedback.getActivityId() != null) {
            Activity activity = activityService.getById(feedback.getActivityId());
            if (activity != null) feedback.setActivityTitle(activity.getTitle());
        }
        if (feedback.getUserId() != null) {
            SysUser user = userService.getById(feedback.getUserId());
            if (user != null) {
                feedback.setUserName(user.getNickname());
                feedback.setUserAvatar(user.getAvatar());
            }
        }
    }

    @Override
    public void createFeedback(FeedbackDTO dto, Long userId) {
        // 检查是否已评价
        long count = this.count(new LambdaQueryWrapper<Feedback>()
                .eq(Feedback::getActivityId, dto.getActivityId())
                .eq(Feedback::getUserId, userId));
        if (count > 0) {
            throw new BusinessException(400, "您已评价过该活动");
        }
        Feedback feedback = new Feedback();
        feedback.setActivityId(dto.getActivityId());
        feedback.setUserId(userId);
        feedback.setRating(dto.getRating());
        feedback.setContent(dto.getContent());
        this.save(feedback);
    }

    @Override
    public PageResult<Feedback> getPage(Integer page, Integer size, Long activityId, Long userId) {
        Page<Feedback> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        if (activityId != null) wrapper.eq(Feedback::getActivityId, activityId);
        if (userId != null) wrapper.eq(Feedback::getUserId, userId);
        wrapper.orderByDesc(Feedback::getCreatedAt);
        Page<Feedback> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillExtraFields);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<Feedback> getByActivity(Integer page, Integer size, Long activityId) {
        return getPage(page, size, activityId, null);
    }

    @Override
    public void deleteFeedback(Long id) {
        this.removeById(id);
    }
}
