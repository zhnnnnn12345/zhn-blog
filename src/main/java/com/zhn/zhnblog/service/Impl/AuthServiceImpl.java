package com.zhn.zhnblog.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhn.zhnblog.common.Result.Result;
import com.zhn.zhnblog.common.utils.JWTUtils;
import com.zhn.zhnblog.common.utils.PasswordUtils;
import com.zhn.zhnblog.dto.request.LoginRequestDTO;
import com.zhn.zhnblog.dto.request.RegisterRequestDTO;
import com.zhn.zhnblog.dto.response.AuthResponseDTO;
import com.zhn.zhnblog.entity.User;
import com.zhn.zhnblog.mapper.UserMapper;
import com.zhn.zhnblog.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import static com.zhn.zhnblog.common.Constant.ResultCode.*;

@Service
public class AuthServiceImpl extends ServiceImpl<UserMapper, User> implements AuthService {

    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private JWTUtils jwtUtils;
    @Autowired
    private HttpServletRequest request;

    /**
     * 执行登录，返回认证响应对象。
     *
     * @param loginRequestDto
     * @return
     */
    @Override
    public void executeLogin(LoginRequestDTO loginRequestDto, Result result) {
        AuthResponseDTO authResponseDto = new AuthResponseDTO();
        // 根据用户名/邮箱查询用户
        User user = findUserByAccount(loginRequestDto.getUsername());
        if (user.toString() == null) {
            result.setResultCode(USER_NOT_EXIST);
            return;
        }
        // 校验密码
        String pwd = loginRequestDto.getPassword();
        if (PasswordUtils.matches(pwd, user.getPassword())) {
            authResponseDto.setUsername(user.getUsername());    // 设置用户名
            authResponseDto.setEmail(user.getEmail());          // 设置邮箱
            authResponseDto.setBio(user.getBio());              // 设置简介
            authResponseDto.setRole(user.getRole().toString()); // 设置角色
            authResponseDto.setToken(jwtUtils.createToken(user.getId(),user.getRole().toString()));    // 设置token
            authResponseDto.setExpireTime(LocalDateTime.now().plusHours(1));            // 设置过期时间
            result.setResultCode(SUCCESS);
            result.setData(authResponseDto);
        } else {

            result.setResultCode(LOGIN_FAILED);
        }
    }

    /**
     * 执行注册，返回认证响应对象。
     *
     * @param registerRequestDto
     * @return
     */
    @Override
    @Transactional
    public void executeRegister(RegisterRequestDTO registerRequestDto, Result result) {
        // 1. 校验用户名和邮箱是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, registerRequestDto.getUsername())
                .or()
                .eq(User::getEmail, registerRequestDto.getEmail());
        if (this.count(wrapper) > 0) {
            result.setResultCode(DUPLICATE_USERNAME);
            return;
        }

        // 2. 构建用户实体并加密密码
        User user = new User();
        user.setUsername(registerRequestDto.getUsername());
        user.setPassword(PasswordUtils.encryptPassword(registerRequestDto.getPassword())); // 密码加密
        user.setEmail(registerRequestDto.getEmail());
        user.setPhone(registerRequestDto.getPhone());
        user.setCreatedAt(LocalDateTime.now());

        // 3. 保存到数据库
        this.save(user);

        // 4. 返回响应
        AuthResponseDTO response = new AuthResponseDTO();
        response.setUsername(user.getUsername());
        response.setPhone(user.getPhone());
        response.setEmail(user.getEmail());
        response.setExpireTime(LocalDateTime.now().plusHours(1));
        result.setData(response);
        result.setResultCode(SUCCESS);
    }

    /**
     * 执行登出，返回认证响应对象。
     *
     * @param token
     * @return
     */
    @Override
    public void executeLogout(String token, Result result) {
        try {
            if (token == null || token.isEmpty()) {
                result.setResultCode(TOKEN_NOT_FOUND);
                result.setMsg("Token未找到");
                return;
            }

            // 直接将Token加入黑名单，无需验证有效性
            // 这里使用JWT的默认过期时间作为黑名单有效期
            long defaultExpiration = 86400; // 默认24小时，单位秒
            redisTemplate.opsForValue().set("blacklist:" + token, "revoked", defaultExpiration, TimeUnit.SECONDS);

            // 设置响应结果
            result.setResultCode(SUCCESS);
            result.setMsg("登出成功，Token已加入黑名单");
        } catch (Exception e) {
            // 处理异常情况
            result.setResultCode(LOGOUT_FAILED);
            result.setMsg("登出失败：" + e.getMessage());
        }
    }

    /**
     * 根据账号查找用户（支持用户名或邮箱）
     */
    public User findUserByAccount(String account) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, account)
                .or()
                .eq(User::getEmail, account);

        return this.getOne(wrapper);
    }

    @Override
    public Long getCurrentUserId() {
        try{
            // 获取token
            String token = jwtUtils.getTokenFromHeader(request) ;
            // 获取用户Id
            Long userid = jwtUtils.getUserIdFromToken(token);
            return userid;
        }catch (Exception e){
            return null;
        }
    }
}