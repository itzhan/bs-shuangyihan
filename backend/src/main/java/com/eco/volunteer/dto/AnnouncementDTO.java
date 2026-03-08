package com.eco.volunteer.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AnnouncementDTO {
    @NotBlank(message = "公告标题不能为空")
    private String title;
    @NotBlank(message = "公告内容不能为空")
    private String content;
    @NotNull(message = "公告类型不能为空")
    private Integer type;
    private Integer status;
    private Integer isTop;
}
