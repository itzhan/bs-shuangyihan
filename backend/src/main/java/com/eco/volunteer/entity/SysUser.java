package com.eco.volunteer.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    private Integer gender;
    private Integer role;
    private Integer status;
    private String introduction;
    private BigDecimal totalHours;
    private Integer activityCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
