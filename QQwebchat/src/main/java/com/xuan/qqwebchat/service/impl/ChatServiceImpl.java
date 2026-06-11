package com.xuan.qqwebchat.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.xuan.qqwebchat.mapper.ChatMessageMapper;
import com.xuan.qqwebchat.pojo.ChatMessage;
import com.xuan.qqwebchat.service.ChatService;
import jakarta.annotation.Resource;
import jakarta.websocket.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatServiceImpl implements ChatService {
    private static final Logger log = LoggerFactory.getLogger(ChatServiceImpl.class);

    /** 在线用户 */
    public static final Map<String, Session> ONLINE_USERS = new ConcurrentHashMap<>();

    @Resource
    private ChatMessageMapper messageMapper;

    @Override
    public void login(String userId, Session session) {
        ONLINE_USERS.put(userId, session);
        log.info("用户上线: {}", userId);

        // 推送离线消息
        List<ChatMessage> undelivered = messageMapper.findUndelivered(userId);
        if (!undelivered.isEmpty()) {
            log.info("推送 {} 条离线消息给用户 {}", undelivered.size(), userId);
            for (ChatMessage msg : undelivered) {
                JSONObject json = new JSONObject();
                json.put("type", "chat");
                json.put("from", msg.getFromUserId());
                json.put("to", msg.getToUserId());
                json.put("content", msg.getContent());
                json.put("msgType", msg.getMsgType());
                json.put("time", msg.getCreateTime().toString());
                json.put("id", msg.getId());
                session.getAsyncRemote().sendText(json.toJSONString());
                messageMapper.markDelivered(msg.getId());
            }
        }
    }

    @Override
    public void logout(String userId) {
        ONLINE_USERS.remove(userId);
    }

    @Override
    public void sendMessage(String fromUserId, String toUserId, String content, String msgType) {
        // 1. 持久化到数据库
        ChatMessage msg = new ChatMessage();
        msg.setFromUserId(fromUserId);
        msg.setToUserId(toUserId);
        msg.setContent(content);
        msg.setMsgType(msgType != null ? msgType : "text");
        msg.setDelivered(false);
        msg.setCreateTime(LocalDateTime.now());
        messageMapper.insert(msg);

        // 2. 构造 WebSocket 消息
        JSONObject json = new JSONObject();
        json.put("type", "chat");
        json.put("from", fromUserId);
        json.put("to", toUserId);
        json.put("content", content);
        json.put("msgType", msg.getMsgType());
        json.put("time", msg.getCreateTime().toString());
        json.put("id", msg.getId());
        String message = json.toJSONString();

        // 3. 如果对方在线，直接推送
        Session session = ONLINE_USERS.get(toUserId);
        if (session != null && session.isOpen()) {
            session.getAsyncRemote().sendText(message);
            messageMapper.markDelivered(msg.getId());
            log.info("消息已送达: {} -> {}", fromUserId, toUserId);
        } else {
            log.info("用户 {} 离线，消息已持久化待推送", toUserId);
        }
    }
}
