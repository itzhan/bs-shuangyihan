package com.eco.volunteer.controller;

import com.eco.volunteer.common.Result;
import com.eco.volunteer.dto.LoginDTO;
import com.eco.volunteer.dto.RegisterDTO;
import com.eco.volunteer.service.SysUserService;
import com.eco.volunteer.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功", null);
    }
}
