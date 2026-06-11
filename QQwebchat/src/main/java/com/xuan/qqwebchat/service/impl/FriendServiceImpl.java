package com.xuan.qqwebchat.service.impl;

import com.xuan.qqwebchat.exception.BusinessException;
import com.xuan.qqwebchat.mapper.FriendMapper;
import com.xuan.qqwebchat.mapper.UserMapper;
import com.xuan.qqwebchat.pojo.Friend;
import com.xuan.qqwebchat.pojo.User;
import com.xuan.qqwebchat.service.FriendService;
import com.xuan.qqwebchat.vo.FriendVO;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class FriendServiceImpl implements FriendService {

    private static final Logger log = LoggerFactory.getLogger(FriendServiceImpl.class);

    @Resource
    private FriendMapper friendMapper;

    @Resource
    private UserMapper userMapper;

    @Override
    public void sendRequest(String userId, String friendName) {
        User target = userMapper.findByUsername(friendName);
        if (target == null) {
            throw new BusinessException(404, "用户不存在");
        }
        String friendId = target.getId();

        if (userId.equals(friendId)) {
            throw new BusinessException(400, "不能添加自己为好友");
        }

        // 检查是否已存在关系
        Friend existing = friendMapper.findByUserAndFriend(userId, friendId);
        if (existing != null) {
            switch (existing.getStatus()) {
                case "ACCEPTED":
                    throw new BusinessException(409, "已经是好友了");
                case "PENDING":
                    throw new BusinessException(409, "已发送过好友申请，请等待对方处理");
                case "REJECTED":
                    // 拒绝过的可以重新申请，更新状态
                    existing.setStatus("PENDING");
                    existing.setUpdateTime(LocalDateTime.now());
                    friendMapper.updateStatus(existing);
                    log.info("重新发送好友申请: {} -> {}", userId, friendId);
                    return;
            }
        }

        Friend friend = new Friend();
        friend.setUserId(userId);
        friend.setFriendId(friendId);
        friend.setStatus("PENDING");
        friend.setCreateTime(LocalDateTime.now());
        friend.setUpdateTime(LocalDateTime.now());
        friendMapper.insert(friend);
        log.info("发送好友申请: {} -> {}", userId, friendId);
    }

    @Override
    public void acceptRequest(String userId, Long requestId) {
        Friend request = friendMapper.findById(requestId);
        if (request == null) {
            throw new BusinessException(404, "申请不存在");
        }
        if (!request.getFriendId().equals(userId)) {
            throw new BusinessException(403, "无权操作此申请");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new BusinessException(400, "该申请已被处理");
        }

        request.setStatus("ACCEPTED");
        request.setUpdateTime(LocalDateTime.now());
        friendMapper.updateStatus(request);
        log.info("好友申请通过: {} <-> {}", request.getUserId(), request.getFriendId());
    }

    @Override
    public void rejectRequest(String userId, Long requestId) {
        Friend request = friendMapper.findById(requestId);
        if (request == null) {
            throw new BusinessException(404, "申请不存在");
        }
        if (!request.getFriendId().equals(userId)) {
            throw new BusinessException(403, "无权操作此申请");
        }
        if (!"PENDING".equals(request.getStatus())) {
            throw new BusinessException(400, "该申请已被处理");
        }

        request.setStatus("REJECTED");
        request.setUpdateTime(LocalDateTime.now());
        friendMapper.updateStatus(request);
        log.info("好友申请拒绝: {} -> {}", request.getUserId(), request.getFriendId());
    }

    @Override
    public void removeFriend(String userId, String friendId) {
        int rows = friendMapper.deleteByUsers(userId, friendId);
        if (rows == 0) {
            throw new BusinessException(404, "好友关系不存在");
        }
        log.info("删除好友: {} <-> {}", userId, friendId);
    }

    @Override
    public List<FriendVO> listFriends(String userId) {
        List<Friend> friends = friendMapper.findFriendsByUserId(userId);
        List<FriendVO> result = new ArrayList<>();
        for (Friend f : friends) {
            // 判断对方是谁
            String peerId = f.getUserId().equals(userId) ? f.getFriendId() : f.getUserId();
            User peer = userMapper.findById(peerId);
            if (peer != null) {
                result.add(new FriendVO(peer.getId(), peer.getUsername(), f.getStatus()));
            }
        }
        return result;
    }

    @Override
    public List<FriendVO> listPendingRequests(String userId) {
        List<Friend> friends = friendMapper.findPendingRequests(userId);
        List<FriendVO> result = new ArrayList<>();
        for (Friend f : friends) {
            User requester = userMapper.findById(f.getUserId());
            if (requester != null) {
                result.add(new FriendVO(requester.getId(), requester.getUsername(), f.getStatus(), f.getId()));
            }
        }
        return result;
    }
}
