package com.xuan.qqwebchat.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xuan.qqwebchat.service.ChatService;
import jakarta.annotation.Resource;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/ws")
public class ChatController {

    private static ChatService chatService;

    private static final ConcurrentHashMap<Session, String> SESSION_USER_MAP = new ConcurrentHashMap<>();

    @Resource
    public void setChatService(ChatService chatService) {
        ChatController.chatService = chatService;
    }

    // 连接成功
    @OnOpen
    public void onOpen(Session session) {
        System.out.println("新连接: " + session.getId());
    }

    // 接收消息
    @OnMessage
    public void onMessage(String message, Session session) {
        JSONObject msg = JSON.parseObject(message);
        String type = msg.getString("type");

        if ("login".equals(type)) {
            String userId = msg.getString("userId");
            SESSION_USER_MAP.put(session, userId);
            chatService.login(userId, session);
        }

        if ("chat".equals(type)) {
            String to = msg.getString("to");
            chatService.sendToUser(to, message);
        }
    }

    // 关闭连接
    @OnClose
    public void onClose(Session session) {
        String userId = SESSION_USER_MAP.remove(session);
        if (userId != null) {
            chatService.logout(userId);
            System.out.println("用户登出: " + userId);
        }
    }
}
