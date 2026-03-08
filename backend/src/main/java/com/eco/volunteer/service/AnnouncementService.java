package com.eco.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.AnnouncementDTO;
import com.eco.volunteer.entity.Announcement;

public interface AnnouncementService extends IService<Announcement> {
    PageResult<Announcement> getPage(Integer page, Integer size, String keyword, Integer type);
    PageResult<Announcement> getPublicPage(Integer page, Integer size);
    Announcement getDetail(Long id);
    void createAnnouncement(AnnouncementDTO dto, Long publisherId);
    void updateAnnouncement(Long id, AnnouncementDTO dto);
    void deleteAnnouncement(Long id);
}
