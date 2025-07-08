package com.zhn.zhnblog.controller;

import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.entity.User;
import com.zhn.zhnblog.service.UserService;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    // 获取当前用户信息
//    @GetMapping("/profile")
//    public Result getProfile() {
//        Long userId = userService.getCurrentUserId();
//        User user = userService.getById(userId);
//        return Result.success(convertToProfileVO(user));
//    }

}
