package com.zhn.zhnblog.service;

import com.zhn.zhnblog.dto.request.LoginRequestDto;
import com.zhn.zhnblog.dto.request.RegisterRequestDto;
import com.zhn.zhnblog.dto.response.AuthResponseDto;
import com.zhn.zhnblog.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserService {

    List<User> findAll();
    User findByUsername(String username);
    User findUserByEmail(String email);
    User findUserById(Long id);
    Long saveUser(User user);
    Long updateUser(User user);
    void deleteUserById(Long id);

    AuthResponseDto executeLogin(LoginRequestDto loginRequestDto);
    AuthResponseDto executeRegister(RegisterRequestDto registerRequestDto);
}
