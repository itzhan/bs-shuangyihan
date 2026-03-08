package com.eco.volunteer.controller;

import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.common.Result;
import com.eco.volunteer.dto.CertificateDTO;
import com.eco.volunteer.entity.VolunteerCertificate;
import com.eco.volunteer.service.VolunteerCertificateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/certificates")
public class VolunteerCertificateController {

    @Autowired
    private VolunteerCertificateService certificateService;

    @PostMapping
    public Result<Void> create(HttpServletRequest request, @Valid @RequestBody CertificateDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        certificateService.createCertificate(dto, userId);
        return Result.success();
    }

    @GetMapping
    public Result<PageResult<VolunteerCertificate>> getPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String keyword) {
        return Result.success(certificateService.getPage(page, size, userId, keyword));
    }

    @GetMapping("/my")
    public Result<PageResult<VolunteerCertificate>> getMyCertificates(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(certificateService.getMyCertificates(page, size, userId));
    }

    @GetMapping("/{id}")
    public Result<VolunteerCertificate> getById(@PathVariable Long id) {
        return Result.success(certificateService.getById(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        certificateService.deleteCertificate(id);
        return Result.success();
    }
}
