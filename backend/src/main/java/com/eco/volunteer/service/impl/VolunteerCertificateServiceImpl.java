package com.eco.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.eco.volunteer.common.BusinessException;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.CertificateDTO;
import com.eco.volunteer.entity.SysUser;
import com.eco.volunteer.entity.VolunteerCertificate;
import com.eco.volunteer.mapper.VolunteerCertificateMapper;
import com.eco.volunteer.service.SysUserService;
import com.eco.volunteer.service.VolunteerCertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class VolunteerCertificateServiceImpl extends ServiceImpl<VolunteerCertificateMapper, VolunteerCertificate>
        implements VolunteerCertificateService {

    @Autowired
    private SysUserService userService;

    private void fillExtraFields(VolunteerCertificate cert) {
        if (cert.getUserId() != null) {
            SysUser user = userService.getById(cert.getUserId());
            if (user != null) cert.setUserName(user.getNickname());
        }
        if (cert.getIssuerId() != null) {
            SysUser issuer = userService.getById(cert.getIssuerId());
            if (issuer != null) cert.setIssuerName(issuer.getNickname());
        }
    }

    @Override
    public void createCertificate(CertificateDTO dto, Long issuerId) {
        // 检查证书编号唯一
        long count = this.count(new LambdaQueryWrapper<VolunteerCertificate>()
                .eq(VolunteerCertificate::getCertificateNo, dto.getCertificateNo()));
        if (count > 0) {
            throw new BusinessException(400, "证书编号已存在");
        }
        VolunteerCertificate cert = new VolunteerCertificate();
        cert.setUserId(dto.getUserId());
        cert.setTitle(dto.getTitle());
        cert.setDescription(dto.getDescription());
        cert.setCertificateNo(dto.getCertificateNo());
        cert.setIssueDate(dto.getIssueDate());
        cert.setIssuerId(issuerId);
        this.save(cert);
    }

    @Override
    public PageResult<VolunteerCertificate> getPage(Integer page, Integer size, Long userId, String keyword) {
        Page<VolunteerCertificate> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<VolunteerCertificate> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) wrapper.eq(VolunteerCertificate::getUserId, userId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(VolunteerCertificate::getTitle, keyword)
                    .or().like(VolunteerCertificate::getCertificateNo, keyword));
        }
        wrapper.orderByDesc(VolunteerCertificate::getCreatedAt);
        Page<VolunteerCertificate> result = this.page(pageParam, wrapper);
        result.getRecords().forEach(this::fillExtraFields);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<VolunteerCertificate> getMyCertificates(Integer page, Integer size, Long userId) {
        return getPage(page, size, userId, null);
    }

    @Override
    public void deleteCertificate(Long id) {
        this.removeById(id);
    }
}
