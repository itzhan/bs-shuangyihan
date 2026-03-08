package com.eco.volunteer.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {
    private Long totalUsers;
    private Long totalActivities;
    private Long totalRegistrations;
    private Double totalVolunteerHours;
    private Long activeActivities;
    private Long completedActivities;
    private List<Map<String, Object>> categoryStats;
    private List<Map<String, Object>> monthlyActivityStats;
    private List<Map<String, Object>> topVolunteers;
    private List<Map<String, Object>> recentActivities;
}
