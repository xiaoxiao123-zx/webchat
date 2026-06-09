package com.xuan.qqwebchat.service.impl;



import com.xuan.qqwebchat.service.ChatService;

import com.xuan.qqwebchat.utils.WebSocketUtil;
import jakarta.websocket.Session;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatServiceImpl implements ChatService {
    //private static final String USER_ID = "userId";
    // 在线用户
    public static final Map<String, Session> ONLINE_USERS = new ConcurrentHashMap<>();
    // 离线消息
    public static final Map<String, String> OFFLINE_MSG = new ConcurrentHashMap<>();

    @Override
    public void login(String userId, Session session) {
        ONLINE_USERS.put(userId, session);
        System.out.println("用户登录：" + userId);
        WebSocketUtil.sendOfflineMessage(userId); // 登录后发送离线消息
    }

    @Override
    public void logout(String userId) {
        ONLINE_USERS.remove(userId);
    }

    @Override
    public void sendToUser(String toUserId, String message) {
        Session session = ONLINE_USERS.get(toUserId);
        if (session != null && session.isOpen()) {
            session.getAsyncRemote().sendText(message);
        } else {
            WebSocketUtil.saveOfflineMessage(toUserId, message); // 存离线
        }
    }
}