package com.eco.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.CertificateDTO;
import com.eco.volunteer.entity.VolunteerCertificate;

public interface VolunteerCertificateService extends IService<VolunteerCertificate> {
    void createCertificate(CertificateDTO dto, Long issuerId);
    PageResult<VolunteerCertificate> getPage(Integer page, Integer size, Long userId, String keyword);
    PageResult<VolunteerCertificate> getMyCertificates(Integer page, Integer size, Long userId);
    void deleteCertificate(Long id);
}
