package com.eco.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eco.volunteer.common.BusinessException;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.entity.Activity;
import com.eco.volunteer.entity.ActivityCheckin;
import com.eco.volunteer.entity.ActivityRegistration;
import com.eco.volunteer.entity.SysUser;
import com.eco.volunteer.mapper.ActivityCheckinMapper;
import com.eco.volunteer.service.ActivityCheckinService;
import com.eco.volunteer.service.ActivityRegistrationService;
import com.eco.volunteer.service.ActivityService;
import com.eco.volunteer.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class ActivityCheckinServiceImpl extends ServiceImpl<ActivityCheckinMapper, ActivityCheckin>
        implements ActivityCheckinService {

    @Autowired
    private ActivityService activityService;
    @Autowired
    private ActivityRegistrationService registrationService;
    @Autowired
    private SysUserService userService;

    private void fillExtraFields(ActivityCheckin checkin) {
        if (checkin.getActivityId() != null) {
            Activity activity = activityService.getById(checkin.getActivityId());
            if (activity != null) checkin.setActivityTitle(activity.getTitle());
        }
        if (checkin.getUserId() != null) {
            SysUser user = userService.getById(checkin.getUserId());
            if (user != null) checkin.setUserName(user.getNickname());
        }
    }

    @Override
    @Transactional
    public void checkin(Long activityId, Long userId) {
        // 验证报名状态
        long regCount = registrationService.count(new LambdaQueryWrapper<ActivityRegistration>()
                .eq(ActivityRegistration::getActivityId, activityId)
                .eq(ActivityRegistration::getUserId, userId)
                .eq(ActivityRegistration::getStatus, 1)); // 已通过
        if (regCount == 0) {
            throw new BusinessException(400, "您未通过该活动的报名审核");
        }
        // 检查是否已签到
        long checkinCount = this.count(new LambdaQueryWrapper<ActivityCheckin>()
                .eq(ActivityCheckin::getActivityId, activityId)
                .eq(ActivityCheckin::getUserId, userId));
        if (checkinCount > 0) {
            throw new BusinessException(400, "您已签到过该活动");
        }
        ActivityCheckin checkin = new ActivityCheckin();
        checkin.setActivityId(activityId);
        checkin.setUserId(userId);
        checkin.setCheckinTime(LocalDateTime.now());
        checkin.setStatus(0);
        checkin.setDurationHours(BigDecimal.ZERO);
        this.save(checkin);
    }

    @Override
    @Transactional
    public void checkout(Long activityId, Long userId) {
        ActivityCheckin checkin = this.getOne(new LambdaQueryWrapper<ActivityCheckin>()
                .eq(ActivityCheckin::getActivityId, activityId)
                .eq(ActivityCheckin::getUserId, userId));
        if (checkin == null) {
            throw new BusinessException(400, "您未签到该活动");
        }
        if (checkin.getStatus() == 1) {
            throw new BusinessException(400, "您已签退");
        }
        checkin.setCheckoutTime(LocalDateTime.now());
        checkin.setStatus(1);
        // 计算时长
        Duration duration = Duration.between(checkin.getCheckinTime(), checkin.getCheckoutTime());
        BigDecimal hours = BigDecimal.valueOf(duration.toMinutes())
                .divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP);
        checkin.setDurationHours(hours);
        this.updateById(checkin);

        // 更新用户累计时长和活动次数
        SysUser user = userService.getById(userId);
        if (user != null) {
            user.setTotalHours(user.getTotalHours().add(hours));
            user.setActivityCount(user.getActivityCount() + 1);
            userService.updateById(user);
        }
    }

    @Override
    public PageResult<ActivityCheckin> getPage(Integer page, Integer size, Long activityId, Long userId) {
        Page<ActivityCheckin> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ActivityCheckin> wrapper = new LambdaQueryWrapper<>();
        if (activityId != null) wrapper.eq(ActivityCheckin::getActivityId, activityId);
        if (userId != null) wrapper.eq(ActivityCheckin::getUserId, userId);
        wrapper.orderByDesc(ActivityCheckin::getCreatedAt);
        Page<ActivityCheckin> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillExtraFields);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<ActivityCheckin> getMyCheckins(Integer page, Integer size, Long userId) {
        return getPage(page, size, null, userId);
    }
}
