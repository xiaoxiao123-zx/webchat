package com.xuan.qqwebchat.config;

import com.xuan.qqwebchat.utils.JwtUtil;
import com.xuan.qqwebchat.utils.TokenBlacklist;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * HTTP 请求 JWT 拦截器 —— 从 Authorization 头中提取 Token，校验黑名单，解析 userId
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(JwtInterceptor.class);

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private TokenBlacklist tokenBlacklist;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendError(response, 401, "缺少认证Token");
            return false;
        }

        String token = authHeader.substring(7);

        // 检查黑名单
        if (tokenBlacklist.isBlacklisted(token)) {
            log.warn("Token在黑名单中，已拒绝");
            sendError(response, 401, "Token已失效，请重新登录");
            return false;
        }

        try {
            Claims claims = jwtUtil.validateToken(token);
            request.setAttribute("userId", claims.getSubject());
            request.setAttribute("username", claims.get("username"));
            request.setAttribute("token", token);
            return true;
        } catch (Exception e) {
            log.warn("Token验证失败: {}", e.getMessage());
            sendError(response, 401, "Token无效或已过期");
            return false;
        }
    }

    private void sendError(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + message + "\",\"data\":null}");
    }
}
