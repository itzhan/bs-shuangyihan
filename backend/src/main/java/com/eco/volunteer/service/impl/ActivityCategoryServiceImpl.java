package com.eco.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eco.volunteer.common.BusinessException;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.CategoryDTO;
import com.eco.volunteer.entity.ActivityCategory;
import com.eco.volunteer.mapper.ActivityCategoryMapper;
import com.eco.volunteer.service.ActivityCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ActivityCategoryServiceImpl extends ServiceImpl<ActivityCategoryMapper, ActivityCategory>
        implements ActivityCategoryService {

    @Override
    public PageResult<ActivityCategory> getPage(Integer page, Integer size, String keyword) {
        Page<ActivityCategory> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<ActivityCategory> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ActivityCategory::getName, keyword);
        }
        wrapper.orderByAsc(ActivityCategory::getSortOrder);
        Page<ActivityCategory> result = this.page(pageParam, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public List<ActivityCategory> getAll() {
        return this.list(new LambdaQueryWrapper<ActivityCategory>()
                .eq(ActivityCategory::getStatus, 1)
                .orderByAsc(ActivityCategory::getSortOrder));
    }

    @Override
    public void createCategory(CategoryDTO dto) {
        long count = this.count(new LambdaQueryWrapper<ActivityCategory>()
                .eq(ActivityCategory::getName, dto.getName()));
        if (count > 0) {
            throw new BusinessException(400, "分类名称已存在");
        }
        ActivityCategory category = new ActivityCategory();
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setIcon(dto.getIcon());
        category.setSortOrder(dto.getSortOrder() != null ? dto.getSortOrder() : 0);
        category.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        this.save(category);
    }

    @Override
    public void updateCategory(Long id, CategoryDTO dto) {
        ActivityCategory category = this.getById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        if (dto.getName() != null) {
            long count = this.count(new LambdaQueryWrapper<ActivityCategory>()
                    .eq(ActivityCategory::getName, dto.getName())
                    .ne(ActivityCategory::getId, id));
            if (count > 0) {
                throw new BusinessException(400, "分类名称已存在");
            }
            category.setName(dto.getName());
        }
        if (dto.getDescription() != null) category.setDescription(dto.getDescription());
        if (dto.getIcon() != null) category.setIcon(dto.getIcon());
        if (dto.getSortOrder() != null) category.setSortOrder(dto.getSortOrder());
        if (dto.getStatus() != null) category.setStatus(dto.getStatus());
        this.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        this.removeById(id);
    }
}
