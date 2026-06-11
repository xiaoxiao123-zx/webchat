package com.xuan.qqwebchat.vo;

public class FriendVO {
    private Long requestId;     // 申请ID（用于同意/拒绝操作）
    private String userId;
    private String username;
    private String status;      // PENDING / ACCEPTED

    public FriendVO() {
    }

    public FriendVO(String userId, String username, String status) {
        this.userId = userId;
        this.username = username;
        this.status = status;
    }

    public FriendVO(String userId, String username, String status, Long requestId) {
        this.userId = userId;
        this.username = username;
        this.status = status;
        this.requestId = requestId;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
