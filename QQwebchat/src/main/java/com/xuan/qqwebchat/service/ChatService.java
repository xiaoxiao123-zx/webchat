package com.xuan.qqwebchat.service;

import jakarta.websocket.Session;

public interface ChatService {
    void login(String userId, Session session);
    void logout(String userId);
    void sendToUser(String toUserId, String message);
}
