package com.eco.volunteer.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eco.volunteer.common.Result;
import com.eco.volunteer.entity.*;
import com.eco.volunteer.mapper.ActivityMapper;
import com.eco.volunteer.service.*;
import com.eco.volunteer.vo.DashboardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private SysUserService userService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private ActivityRegistrationService registrationService;
    @Autowired
    private ActivityCheckinService checkinService;
    @Autowired
    private ActivityMapper activityMapper;

    @GetMapping("/public/stats")
    public Result<DashboardVO> getPublicStats() {
        return Result.success(buildDashboard());
    }

    @GetMapping("/stats")
    public Result<DashboardVO> getStats() {
        return Result.success(buildDashboard());
    }

    private DashboardVO buildDashboard() {
        DashboardVO vo = new DashboardVO();

        // 基础统计
        vo.setTotalUsers(userService.count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, 1)));
        vo.setTotalActivities((long) activityService.count());
        vo.setTotalRegistrations((long) registrationService.count());

        // 累计志愿时长
        List<SysUser> allVolunteers = userService.list(new LambdaQueryWrapper<SysUser>().eq(SysUser::getRole, 1));
        double totalHours = allVolunteers.stream()
                .map(SysUser::getTotalHours)
                .filter(Objects::nonNull)
                .mapToDouble(BigDecimal::doubleValue)
                .sum();
        vo.setTotalVolunteerHours(totalHours);

        // 活动状态统计
        vo.setActiveActivities(activityService.count(new LambdaQueryWrapper<Activity>()
                .in(Activity::getStatus, 1, 2)));
        vo.setCompletedActivities(activityService.count(new LambdaQueryWrapper<Activity>()
                .eq(Activity::getStatus, 3)));

        // 分类统计
        vo.setCategoryStats(activityMapper.getCategoryStats());

        // 月度统计
        vo.setMonthlyActivityStats(activityMapper.getMonthlyStats());

        // Top志愿者
        List<Map<String, Object>> topVolunteers = allVolunteers.stream()
                .sorted((a, b) -> b.getTotalHours().compareTo(a.getTotalHours()))
                .limit(10)
                .map(u -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", u.getId());
                    map.put("nickname", u.getNickname());
                    map.put("avatar", u.getAvatar());
                    map.put("totalHours", u.getTotalHours());
                    map.put("activityCount", u.getActivityCount());
                    return map;
                })
                .collect(Collectors.toList());
        vo.setTopVolunteers(topVolunteers);

        // 最近活动
        List<Activity> recentActivities = activityService.list(
                new LambdaQueryWrapper<Activity>()
                        .orderByDesc(Activity::getCreatedAt)
                        .last("LIMIT 5"));
        List<Map<String, Object>> recentList = recentActivities.stream()
                .map(a -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", a.getId());
                    map.put("title", a.getTitle());
                    map.put("status", a.getStatus());
                    map.put("startTime", a.getStartTime());
                    map.put("currentParticipants", a.getCurrentParticipants());
                    map.put("maxParticipants", a.getMaxParticipants());
                    return map;
                })
                .collect(Collectors.toList());
        vo.setRecentActivities(recentList);

        return vo;
    }
}
