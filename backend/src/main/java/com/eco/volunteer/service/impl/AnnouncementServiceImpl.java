package com.eco.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eco.volunteer.common.BusinessException;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.AnnouncementDTO;
import com.eco.volunteer.entity.Announcement;
import com.eco.volunteer.entity.SysUser;
import com.eco.volunteer.mapper.AnnouncementMapper;
import com.eco.volunteer.service.AnnouncementService;
import com.eco.volunteer.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement>
        implements AnnouncementService {

    @Autowired
    private SysUserService userService;

    private void fillExtraFields(Announcement announcement) {
        if (announcement.getPublisherId() != null) {
            SysUser user = userService.getById(announcement.getPublisherId());
            if (user != null) announcement.setPublisherName(user.getNickname());
        }
    }

    @Override
    public PageResult<Announcement> getPage(Integer page, Integer size, String keyword, Integer type) {
        Page<Announcement> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Announcement::getTitle, keyword);
        }
        if (type != null) wrapper.eq(Announcement::getType, type);
        wrapper.orderByDesc(Announcement::getIsTop).orderByDesc(Announcement::getCreatedAt);
        Page<Announcement> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillExtraFields);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<Announcement> getPublicPage(Integer page, Integer size) {
        Page<Announcement> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Announcement::getStatus, 1);
        wrapper.orderByDesc(Announcement::getIsTop).orderByDesc(Announcement::getCreatedAt);
        Page<Announcement> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillExtraFields);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public Announcement getDetail(Long id) {
        Announcement announcement = this.getById(id);
        if (announcement == null) {
            throw new BusinessException(404, "公告不存在");
        }
        fillExtraFields(announcement);
        return announcement;
    }

    @Override
    public void createAnnouncement(AnnouncementDTO dto, Long publisherId) {
        Announcement announcement = new Announcement();
        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        announcement.setType(dto.getType());
        announcement.setPublisherId(publisherId);
        announcement.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        announcement.setIsTop(dto.getIsTop() != null ? dto.getIsTop() : 0);
        this.save(announcement);
    }

    @Override
    public void updateAnnouncement(Long id, AnnouncementDTO dto) {
        Announcement announcement = this.getById(id);
        if (announcement == null) {
            throw new BusinessException(404, "公告不存在");
        }
        if (dto.getTitle() != null) announcement.setTitle(dto.getTitle());
        if (dto.getContent() != null) announcement.setContent(dto.getContent());
        if (dto.getType() != null) announcement.setType(dto.getType());
        if (dto.getStatus() != null) announcement.setStatus(dto.getStatus());
        if (dto.getIsTop() != null) announcement.setIsTop(dto.getIsTop());
        this.updateById(announcement);
    }

    @Override
    public void deleteAnnouncement(Long id) {
        this.removeById(id);
    }
}
