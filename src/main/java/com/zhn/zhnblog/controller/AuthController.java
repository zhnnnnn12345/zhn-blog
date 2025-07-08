package com.zhn.zhnblog.controller;

import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.dto.request.LoginRequestDTO;
import com.zhn.zhnblog.dto.request.RegisterRequestDTO;
import com.zhn.zhnblog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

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
    public Result login(@RequestBody LoginRequestDTO loginRequestDto) {
        Result result = new Result();
        userService.executeLogin(loginRequestDto, result);
        return result;
    }

    /**
     * 注册
     * @param registerRequestDto
     * @return
     */
    @PostMapping(path = "/register", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result register(@RequestBody RegisterRequestDTO registerRequestDto) {
        Result result = new Result();
        userService.executeRegister(registerRequestDto, result);
        return result;
    }

    @PostMapping("/logout")
    public Result logout(@RequestHeader("Authorization") String token) {
        Result result = new Result();
        userService.executeLogout(token, result);
        return result;
    }

}
