package com.eco.volunteer.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class CertificateDTO {
    @NotNull(message = "志愿者ID不能为空")
    private Long userId;
    @NotBlank(message = "证书标题不能为空")
    private String title;
    private String description;
    @NotBlank(message = "证书编号不能为空")
    private String certificateNo;
    @NotNull(message = "颁发日期不能为空")
    private LocalDate issueDate;
}
