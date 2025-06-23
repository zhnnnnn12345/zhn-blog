package com.zhn.zhnblog.controller;

import com.zhn.zhnblog.common.Constant.ResultCode;
import com.zhn.zhnblog.common.Result.R;
import com.zhn.zhnblog.dto.request.LoginRequestDto;
import com.zhn.zhnblog.dto.request.RegisterRequestDto;
import com.zhn.zhnblog.dto.response.AuthResponseDto;
import com.zhn.zhnblog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 登录
     * @param loginRequestDto
     * @return
     */
    @PostMapping("/login")
    public R login(@RequestBody LoginRequestDto loginRequestDto) {
        R r = new R();
        AuthResponseDto authResponseDto = userService.executeLogin(loginRequestDto);
        if (authResponseDto == null) {
            r.setResultCode(ResultCode.USER_NOT_EXIST);
        }else {
            r.setResultCode(ResultCode.SUCCESS);
            r.setData(authResponseDto);
        }
        return r;
    }

    /**
     * 注册
     * @param registerRequestDto
     * @return
     */
    @PostMapping("/register")
    public R register(@RequestBody RegisterRequestDto registerRequestDto) {
        R r = new R();
        AuthResponseDto authResponseDto = userService.executeRegister(registerRequestDto);
        if (authResponseDto == null) {
            r.setResultCode(ResultCode.USER_NOT_EXIST);
        }else {
            r.setResultCode(ResultCode.SUCCESS);
            r.setData(authResponseDto);
        }
        return r;
    }

}
