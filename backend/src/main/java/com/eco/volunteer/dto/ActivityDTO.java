package com.eco.volunteer.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class ActivityDTO {
    @NotBlank(message = "活动标题不能为空")
    private String title;
    @NotNull(message = "活动分类不能为空")
    private Long categoryId;
    private String description;
    private String coverImage;
    @NotBlank(message = "活动地点不能为空")
    private String location;
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
    @NotNull(message = "报名截止时间不能为空")
    private LocalDateTime registrationDeadline;
    private Integer maxParticipants;
    private Integer status;
    private String contactPhone;
    private String requirements;
    private String addressDetail;
}
