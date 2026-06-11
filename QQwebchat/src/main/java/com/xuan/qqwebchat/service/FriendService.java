package com.xuan.qqwebchat.service;

import com.xuan.qqwebchat.vo.FriendVO;

import java.util.List;

public interface FriendService {
    /** 发送好友申请（通过用户名） */
    void sendRequest(String userId, String friendName);
    /** 同意好友申请 */
    void acceptRequest(String userId, Long requestId);
    /** 拒绝好友申请 */
    void rejectRequest(String userId, Long requestId);
    /** 删除好友 */
    void removeFriend(String userId, String friendId);
    /** 好友列表 */
    List<FriendVO> listFriends(String userId);
    /** 收到的待处理申请 */
    List<FriendVO> listPendingRequests(String userId);
}
