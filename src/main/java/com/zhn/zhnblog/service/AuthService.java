package com.zhn.zhnblog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.dto.request.LoginRequestDTO;
import com.zhn.zhnblog.dto.request.RegisterRequestDTO;
import com.zhn.zhnblog.entity.User;
import org.springframework.stereotype.Service;

@Service
public interface AuthService extends IService<User> {

    User findUserByAccount(String account);
    Long getCurrentUserId();

    void executeLogin(LoginRequestDTO loginRequestDto, Result result);
    void executeRegister(RegisterRequestDTO registerRequestDto, Result result);
    void executeLogout(String token, Result result);
}
