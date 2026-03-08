package com.eco.volunteer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eco.volunteer.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {

    @Select("SELECT c.name as name, COUNT(a.id) as value FROM activity a " +
            "LEFT JOIN activity_category c ON a.category_id = c.id " +
            "GROUP BY a.category_id, c.name ORDER BY value DESC")
    List<Map<String, Object>> getCategoryStats();

    @Select("SELECT DATE_FORMAT(created_at, '%Y-%m') as month, COUNT(*) as count " +
            "FROM activity WHERE created_at >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
            "GROUP BY month ORDER BY month")
    List<Map<String, Object>> getMonthlyStats();
}
