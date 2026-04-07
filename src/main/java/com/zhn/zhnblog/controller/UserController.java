package com.zhn.zhnblog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.annotation.RequireLogin;
import com.zhn.zhnblog.common.utils.UserContext;
import com.zhn.zhnblog.dto.PasswordDTO;
import com.zhn.zhnblog.dto.UserProfileDTO;
import com.zhn.zhnblog.entity.User;
import com.zhn.zhnblog.service.ArticleService;
import com.zhn.zhnblog.service.AuthService;
import com.zhn.zhnblog.service.UserService;
import com.zhn.zhnblog.vo.ArticleVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private AuthService authService;
    @Autowired
    private UserService userService;

    // 获取当前用户信息
    @GetMapping("/info")
    public Result getProfile() {
        Long userId = UserContext.getCurrentUserId();
        User user = authService.getById(userId);
        return userService.getCurrentProfile(user);
    }

    // 更新用户信息
    @PutMapping("/profile")
    public Result updateProfile(@Valid @RequestBody UserProfileDTO userProfileDTO) {
        return userService.updateProfile(userProfileDTO);
    }

    @PutMapping("/password")
    public Result updatePassword(@RequestBody PasswordDTO passwordDTO) {
        Long userId = UserContext.getCurrentUserId();
        return userService.updatePassword(userId, passwordDTO);
    }

    @PutMapping("/avatar")
    public Result updateAvatar(@RequestParam("file")MultipartFile avatar) {
        Long userId = authService.getCurrentUserId();
        return userService.updateAvatar(userId, avatar);
    }

}
