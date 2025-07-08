package com.zhn.zhnblog.common.interceptor;

import com.zhn.zhnblog.common.utils.JWTUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT认证拦截器
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JWTUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 放行OPTIONS请求
        if (HttpMethod.OPTIONS.name().equals(request.getMethod())) {
            return true;
        }

        // 从Header获取Token
        String token = jwtUtils.getTokenFromHeader(request);
        if (token == null) {
            setResponseError(response, HttpServletResponse.SC_UNAUTHORIZED, "缺少认证信息");
            return false;
        }

        // 验证Token
        try {
            Long userId = jwtUtils.getUserIdFromToken(token);
            request.setAttribute("userId", userId);
            return true;
        } catch (IllegalArgumentException e) {
            setResponseError(response, HttpServletResponse.SC_BAD_REQUEST, "无效的Token格式");
        } catch (Exception e) {
            setResponseError(response, HttpServletResponse.SC_FORBIDDEN, "认证失败：" + e.getMessage());
        }
        return false;
    }


    private void setResponseError(HttpServletResponse response, int status, String message) {
        try {
            response.setStatus(status);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":" + status + ",\"message\":\"" + message + "\"}");
        } catch (Exception e) {
            // 日志记录错误处理
        }
    }
}