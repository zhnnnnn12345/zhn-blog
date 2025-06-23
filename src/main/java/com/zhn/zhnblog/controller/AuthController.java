package com.zhn.zhnblog.controller;

import com.zhn.zhnblog.common.Result.R;
import com.zhn.zhnblog.entity.User;
import com.zhn.zhnblog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public String login(@RequestBody User user) {
        R r = new R();

    }

}
