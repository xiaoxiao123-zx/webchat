package com.xuan.qqwebchat.config;

import com.xuan.qqwebchat.utils.JwtUtil;
import com.xuan.qqwebchat.utils.SpringContextHolder;
import io.jsonwebtoken.Claims;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;

import java.util.List;
import java.util.Map;

/**
 * WebSocket 握手拦截器 —— 从 query 参数中提取 JWT Token 并验证
 */
public class WebSocketAuthConfigurator extends ServerEndpointConfig.Configurator {

    @Override
    public void modifyHandshake(ServerEndpointConfig sec, HandshakeRequest request, HandshakeResponse response) {
        Map<String, List<String>> params = request.getParameterMap();
        List<String> tokens = params.get("token");

        if (tokens == null || tokens.isEmpty()) {
            throw new RuntimeException("缺少认证 Token");
        }

        String token = tokens.get(0);

        try {
            JwtUtil jwtUtil = SpringContextHolder.getBean(JwtUtil.class);
            Claims claims = jwtUtil.validateToken(token);
            sec.getUserProperties().put("userId", claims.getSubject());
            sec.getUserProperties().put("username", claims.get("username", String.class));
        } catch (Exception e) {
            throw new RuntimeException("Token 验证失败: " + e.getMessage());
        }
    }
}
