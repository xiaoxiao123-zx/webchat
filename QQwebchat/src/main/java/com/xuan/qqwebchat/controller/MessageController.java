package com.xuan.qqwebchat.controller;

import com.xuan.qqwebchat.mapper.ChatMessageMapper;
import com.xuan.qqwebchat.mapper.UserMapper;
import com.xuan.qqwebchat.pojo.ChatMessage;
import com.xuan.qqwebchat.pojo.Result;
import com.xuan.qqwebchat.pojo.User;
import com.xuan.qqwebchat.vo.MessageVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Resource
    private ChatMessageMapper messageMapper;

    @Resource
    private UserMapper userMapper;

    /**
     * 获取与指定用户的历史消息
     * @param userId 当前用户（JWT 注入）
     * @param peerId 对方用户ID
     * @param offset 偏移量（默认0）
     * @param limit  每页条数（默认20）
     */
    @GetMapping("/history")
    public Result<List<MessageVO>> history(@RequestAttribute("userId") String userId,
                                            @RequestParam String peerId,
                                            @RequestParam(defaultValue = "0") int offset,
                                            @RequestParam(defaultValue = "20") int limit) {
        List<ChatMessage> messages = messageMapper.findHistory(userId, peerId, offset, limit);

        // 批量取用户名做映射
        User peer = userMapper.findById(peerId);
        User self = userMapper.findById(userId);
        String selfName = self != null ? self.getUsername() : userId;
        String peerName = peer != null ? peer.getUsername() : peerId;

        List<MessageVO> result = new ArrayList<>();
        for (ChatMessage msg : messages) {
            MessageVO vo = new MessageVO();
            vo.setId(msg.getId());
            vo.setFromUserId(msg.getFromUserId());
            vo.setFromUsername(msg.getFromUserId().equals(userId) ? selfName : peerName);
            vo.setToUserId(msg.getToUserId());
            vo.setContent(msg.getContent());
            vo.setMsgType(msg.getMsgType());
            vo.setDelivered(msg.isDelivered());
            vo.setCreateTime(msg.getCreateTime());
            result.add(vo);
        }
        return Result.success(result);
    }
}
