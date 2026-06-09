package com.xuan.qqwebchat.utils;


import com.xuan.qqwebchat.service.impl.ChatServiceImpl;
import jakarta.websocket.Session;
public class WebSocketUtil {

    public static void saveOfflineMessage(String userId, String msg) {
        ChatServiceImpl.OFFLINE_MSG.put(userId, msg);
    }

    public static void sendOfflineMessage(String userId) {
        String msg = ChatServiceImpl.OFFLINE_MSG.get(userId);
        if (msg != null) {
            Session session = ChatServiceImpl.ONLINE_USERS.get(userId);
            if (session != null) {
                session.getAsyncRemote().sendText(msg);
                ChatServiceImpl.OFFLINE_MSG.remove(userId);
            }
        }
    }
}