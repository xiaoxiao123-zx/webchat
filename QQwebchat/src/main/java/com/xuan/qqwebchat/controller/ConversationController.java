package com.xuan.qqwebchat.controller;

import com.xuan.qqwebchat.mapper.ChatMessageMapper;
import com.xuan.qqwebchat.mapper.UserMapper;
import com.xuan.qqwebchat.pojo.ChatMessage;
import com.xuan.qqwebchat.pojo.Result;
import com.xuan.qqwebchat.pojo.User;
import com.xuan.qqwebchat.vo.ConversationVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    @Resource
    private ChatMessageMapper messageMapper;

    @Resource
    private UserMapper userMapper;

    /**
     * 会话列表 —— 按最后一条消息时间倒序，附带未读数
     */
    @GetMapping
    public Result<List<ConversationVO>> list(@RequestAttribute("userId") String userId) {
        List<String> peerIds = messageMapper.findPeerIds(userId);
        List<ConversationVO> result = new ArrayList<>();

        for (String peerId : peerIds) {
            User peer = userMapper.findById(peerId);
            if (peer == null) continue;

            ChatMessage lastMsg = messageMapper.findLastMessage(userId, peerId);
            if (lastMsg == null) continue;

            int unread = messageMapper.countUnread(userId, peerId);

            ConversationVO vo = new ConversationVO();
            vo.setPeerId(peer.getId());
            vo.setPeerName(peer.getUsername());
            vo.setLastContent(lastMsg.getContent());
            vo.setLastMsgType(lastMsg.getMsgType());
            vo.setLastTime(lastMsg.getCreateTime());
            vo.setUnreadCount(unread);
            result.add(vo);
        }

        // 按最后消息时间倒序
        result.sort((a, b) -> b.getLastTime().compareTo(a.getLastTime()));

        return Result.success(result);
    }
}
