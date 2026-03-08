package com.eco.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.CategoryDTO;
import com.eco.volunteer.entity.ActivityCategory;

import java.util.List;

public interface ActivityCategoryService extends IService<ActivityCategory> {
    PageResult<ActivityCategory> getPage(Integer page, Integer size, String keyword);
    List<ActivityCategory> getAll();
    void createCategory(CategoryDTO dto);
    void updateCategory(Long id, CategoryDTO dto);
    void deleteCategory(Long id);
}
