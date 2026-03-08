package com.eco.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eco.volunteer.common.BusinessException;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.ActivityDTO;
import com.eco.volunteer.entity.Activity;
import com.eco.volunteer.entity.ActivityCategory;
import com.eco.volunteer.entity.SysUser;
import com.eco.volunteer.mapper.ActivityMapper;
import com.eco.volunteer.service.ActivityCategoryService;
import com.eco.volunteer.service.ActivityService;
import com.eco.volunteer.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {

    @Autowired
    private ActivityCategoryService categoryService;
    @Autowired
    private SysUserService userService;

    private void fillExtraFields(Activity activity) {
        if (activity.getCategoryId() != null) {
            ActivityCategory category = categoryService.getById(activity.getCategoryId());
            if (category != null) activity.setCategoryName(category.getName());
        }
        if (activity.getOrganizerId() != null) {
            SysUser user = userService.getById(activity.getOrganizerId());
            if (user != null) activity.setOrganizerName(user.getNickname());
        }
    }

    @Override
    public PageResult<Activity> getPage(Integer page, Integer size, String keyword, Long categoryId, Integer status) {
        Page<Activity> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Activity::getTitle, keyword);
        }
        if (categoryId != null) wrapper.eq(Activity::getCategoryId, categoryId);
        if (status != null) wrapper.eq(Activity::getStatus, status);
        wrapper.orderByDesc(Activity::getCreatedAt);
        Page<Activity> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillExtraFields);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<Activity> getPublicPage(Integer page, Integer size, String keyword, Long categoryId) {
        Page<Activity> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Activity::getStatus, 1, 2, 3); // 招募中、进行中、已完成
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Activity::getTitle, keyword);
        }
        if (categoryId != null) wrapper.eq(Activity::getCategoryId, categoryId);
        wrapper.orderByDesc(Activity::getCreatedAt);
        Page<Activity> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillExtraFields);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public Activity getDetail(Long id) {
        Activity activity = this.getById(id);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        fillExtraFields(activity);
        return activity;
    }

    @Override
    public void createActivity(ActivityDTO dto, Long organizerId) {
        Activity activity = new Activity();
        activity.setTitle(dto.getTitle());
        activity.setCategoryId(dto.getCategoryId());
        activity.setDescription(dto.getDescription());
        activity.setCoverImage(dto.getCoverImage());
        activity.setLocation(dto.getLocation());
        activity.setStartTime(dto.getStartTime());
        activity.setEndTime(dto.getEndTime());
        activity.setRegistrationDeadline(dto.getRegistrationDeadline());
        activity.setMaxParticipants(dto.getMaxParticipants() != null ? dto.getMaxParticipants() : 50);
        activity.setCurrentParticipants(0);
        activity.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
        activity.setOrganizerId(organizerId);
        activity.setContactPhone(dto.getContactPhone());
        activity.setRequirements(dto.getRequirements());
        activity.setAddressDetail(dto.getAddressDetail());
        this.save(activity);
    }

    @Override
    public void updateActivity(Long id, ActivityDTO dto) {
        Activity activity = this.getById(id);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        if (dto.getTitle() != null) activity.setTitle(dto.getTitle());
        if (dto.getCategoryId() != null) activity.setCategoryId(dto.getCategoryId());
        if (dto.getDescription() != null) activity.setDescription(dto.getDescription());
        if (dto.getCoverImage() != null) activity.setCoverImage(dto.getCoverImage());
        if (dto.getLocation() != null) activity.setLocation(dto.getLocation());
        if (dto.getStartTime() != null) activity.setStartTime(dto.getStartTime());
        if (dto.getEndTime() != null) activity.setEndTime(dto.getEndTime());
        if (dto.getRegistrationDeadline() != null) activity.setRegistrationDeadline(dto.getRegistrationDeadline());
        if (dto.getMaxParticipants() != null) activity.setMaxParticipants(dto.getMaxParticipants());
        if (dto.getStatus() != null) activity.setStatus(dto.getStatus());
        if (dto.getContactPhone() != null) activity.setContactPhone(dto.getContactPhone());
        if (dto.getRequirements() != null) activity.setRequirements(dto.getRequirements());
        if (dto.getAddressDetail() != null) activity.setAddressDetail(dto.getAddressDetail());
        this.updateById(activity);
    }

    @Override
    public void deleteActivity(Long id) {
        this.removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Activity activity = this.getById(id);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        activity.setStatus(status);
        this.updateById(activity);
    }
}
