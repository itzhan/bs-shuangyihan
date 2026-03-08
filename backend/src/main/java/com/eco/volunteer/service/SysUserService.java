package com.eco.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eco.volunteer.common.PageResult;
import com.eco.volunteer.dto.LoginDTO;
import com.eco.volunteer.dto.PasswordUpdateDTO;
import com.eco.volunteer.dto.RegisterDTO;
import com.eco.volunteer.dto.UserUpdateDTO;
import com.eco.volunteer.entity.SysUser;
import com.eco.volunteer.vo.LoginVO;

public interface SysUserService extends IService<SysUser> {
    LoginVO login(LoginDTO dto);
    void register(RegisterDTO dto);
    SysUser getProfile(Long userId);
    void updateProfile(Long userId, UserUpdateDTO dto);
    void updatePassword(Long userId, PasswordUpdateDTO dto);
    PageResult<SysUser> getPage(Integer page, Integer size, String keyword, Integer role, Integer status);
    void updateStatus(Long userId, Integer status);
}
