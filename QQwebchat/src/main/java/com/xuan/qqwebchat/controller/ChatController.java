package com.xuan.qqwebchat.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xuan.qqwebchat.config.WebSocketAuthConfigurator;
import com.xuan.qqwebchat.service.ChatService;
import jakarta.annotation.Resource;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint(value = "/ws", configurator = WebSocketAuthConfigurator.class)
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private static ChatService chatService;

    private static final ConcurrentHashMap<Session, String> SESSION_USER_MAP = new ConcurrentHashMap<>();

    @Resource
    public void setChatService(ChatService chatService) {
        ChatController.chatService = chatService;
    }

    // 连接成功
    @OnOpen
    public void onOpen(Session session) {
        String userId = (String) session.getUserProperties().get("userId");
        String username = (String) session.getUserProperties().get("username");
        if (userId != null) {
            SESSION_USER_MAP.put(session, userId);
            chatService.login(userId, session);
            log.info("用户连接: {} ({})", username, userId);
        } else {
            log.warn("未认证连接: {}", session.getId());
        }
    }

    // 接收消息
    @OnMessage
    public void onMessage(String message, Session session) {
        String userId = SESSION_USER_MAP.get(session);
        if (userId == null) {
            log.warn("未认证用户发送消息，忽略");
            return;
        }

        JSONObject msg = JSON.parseObject(message);
        String type = msg.getString("type");

        if ("chat".equals(type)) {
            String toUserId = msg.getString("to");
            String content = msg.getString("content");
            String msgType = msg.getString("msgType");
            chatService.sendMessage(userId, toUserId, content, msgType);
        }
    }

    // 关闭连接
    @OnClose
    public void onClose(Session session) {
        String userId = SESSION_USER_MAP.remove(session);
        if (userId != null) {
            chatService.logout(userId);
            log.info("用户登出: {}", userId);
        }
    }
}
