package com.zhn.zhnblog.common.interceptor;

import com.zhn.zhnblog.common.utils.JWTUtils;
import com.zhn.zhnblog.common.utils.UserContext;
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

        // 验证Token并获取用户信息
        try {
            if (!jwtUtils.validateToken(token)) {
                setResponseError(response, HttpServletResponse.SC_UNAUTHORIZED, "Token无效或已过期");
                return false;
            }

            Long userId = jwtUtils.getUserIdFromToken(token);
            String role = jwtUtils.getRoleFromToken(token);

            // 存入UserContext（ThreadLocal）
            UserContext.setCurrentUser(userId, role);
            return true;
        } catch (Exception e) {
            setResponseError(response, HttpServletResponse.SC_FORBIDDEN, "认证失败：" + e.getMessage());
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 请求结束后清除ThreadLocal，防止内存泄漏
        UserContext.clear();
    }


    private void setResponseError(HttpServletResponse response, int status, String message) {
        try {
            response.setStatus(status);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":" + status + ",\"message\":\"" + message + "\"}");
        } catch (Exception e) {
            // 日志记录错误处理
            e.printStackTrace();
        }
    }


}