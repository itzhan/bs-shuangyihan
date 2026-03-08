package com.eco.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eco.volunteer.common.BusinessException;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.RegistrationDTO;
import com.eco.volunteer.dto.ReviewDTO;
import com.eco.volunteer.entity.Activity;
import com.eco.volunteer.entity.ActivityRegistration;
import com.eco.volunteer.entity.SysUser;
import com.eco.volunteer.mapper.ActivityRegistrationMapper;
import com.eco.volunteer.service.ActivityRegistrationService;
import com.eco.volunteer.service.ActivityService;
import com.eco.volunteer.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ActivityRegistrationServiceImpl extends ServiceImpl<ActivityRegistrationMapper, ActivityRegistration>
        implements ActivityRegistrationService {

    @Autowired
    private ActivityService activityService;
    @Autowired
    private SysUserService userService;

    private void fillExtraFields(ActivityRegistration reg) {
        if (reg.getActivityId() != null) {
            Activity activity = activityService.getById(reg.getActivityId());
            if (activity != null) reg.setActivityTitle(activity.getTitle());
        }
        if (reg.getUserId() != null) {
            SysUser user = userService.getById(reg.getUserId());
            if (user != null) {
                reg.setUserName(user.getNickname());
                reg.setUserPhone(user.getPhone());
            }
        }
    }

    @Override
    @Transactional
    public void register(RegistrationDTO dto, Long userId) {
        Activity activity = activityService.getById(dto.getActivityId());
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        if (activity.getStatus() != 1) {
            throw new BusinessException(400, "活动当前不在招募阶段");
        }
        if (LocalDateTime.now().isAfter(activity.getRegistrationDeadline())) {
            throw new BusinessException(400, "报名已截止");
        }
        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new BusinessException(400, "活动名额已满");
        }
        // 检查是否已报名
        long count = this.count(new LambdaQueryWrapper<ActivityRegistration>()
                .eq(ActivityRegistration::getActivityId, dto.getActivityId())
                .eq(ActivityRegistration::getUserId, userId)
                .ne(ActivityRegistration::getStatus, 3)); // 非已取消
        if (count > 0) {
            throw new BusinessException(400, "您已报名该活动");
        }
        ActivityRegistration reg = new ActivityRegistration();
        reg.setActivityId(dto.getActivityId());
        reg.setUserId(userId);
        reg.setStatus(0); // 待审核
        reg.setRemark(dto.getRemark());
        this.save(reg);
        // 更新活动报名人数
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        activityService.updateById(activity);
    }

    @Override
    @Transactional
    public void cancel(Long id, Long userId) {
        ActivityRegistration reg = this.getById(id);
        if (reg == null) {
            throw new BusinessException(404, "报名记录不存在");
        }
        if (!reg.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权操作");
        }
        if (reg.getStatus() == 3) {
            throw new BusinessException(400, "报名已取消");
        }
        reg.setStatus(3);
        this.updateById(reg);
        // 更新活动报名人数
        Activity activity = activityService.getById(reg.getActivityId());
        if (activity != null && activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            activityService.updateById(activity);
        }
    }

    @Override
    public void review(Long id, ReviewDTO dto, Long reviewerId) {
        ActivityRegistration reg = this.getById(id);
        if (reg == null) {
            throw new BusinessException(404, "报名记录不存在");
        }
        if (reg.getStatus() != 0) {
            throw new BusinessException(400, "该报名已审核");
        }
        reg.setStatus(dto.getStatus());
        reg.setReviewRemark(dto.getReviewRemark());
        reg.setReviewedBy(reviewerId);
        reg.setReviewedAt(LocalDateTime.now());
        this.updateById(reg);
    }

    @Override
    public PageResult<ActivityRegistration> getPage(Integer page, Integer size, Long activityId, Long userId, Integer status) {
        Page<ActivityRegistration> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ActivityRegistration> wrapper = new LambdaQueryWrapper<>();
        if (activityId != null) wrapper.eq(ActivityRegistration::getActivityId, activityId);
        if (userId != null) wrapper.eq(ActivityRegistration::getUserId, userId);
        if (status != null) wrapper.eq(ActivityRegistration::getStatus, status);
        wrapper.orderByDesc(ActivityRegistration::getCreatedAt);
        Page<ActivityRegistration> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillExtraFields);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<ActivityRegistration> getMyRegistrations(Integer page, Integer size, Long userId, Integer status) {
        return getPage(page, size, null, userId, status);
    }
}
