package com.xuan.qqwebchat.vo;

import java.time.LocalDateTime;

public class ConversationVO {
    private String peerId;          // 对方用户ID
    private String peerName;        // 对方用户名
    private String lastContent;     // 最后一条消息内容
    private String lastMsgType;     // 最后一条消息类型
    private LocalDateTime lastTime; // 最后一条消息时间
    private int unreadCount;        // 未读消息数

    public ConversationVO() {
    }

    public String getPeerId() { return peerId; }
    public void setPeerId(String peerId) { this.peerId = peerId; }

    public String getPeerName() { return peerName; }
    public void setPeerName(String peerName) { this.peerName = peerName; }

    public String getLastContent() { return lastContent; }
    public void setLastContent(String lastContent) { this.lastContent = lastContent; }

    public String getLastMsgType() { return lastMsgType; }
    public void setLastMsgType(String lastMsgType) { this.lastMsgType = lastMsgType; }

    public LocalDateTime getLastTime() { return lastTime; }
    public void setLastTime(LocalDateTime lastTime) { this.lastTime = lastTime; }

    public int getUnreadCount() { return unreadCount; }
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }
}
