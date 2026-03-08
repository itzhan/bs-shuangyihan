package com.eco.volunteer.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
public class ReviewDTO {
    @NotNull(message = "审核状态不能为空")
    private Integer status;
    private String reviewRemark;
}
