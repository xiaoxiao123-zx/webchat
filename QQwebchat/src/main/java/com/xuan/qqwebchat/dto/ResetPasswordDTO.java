package com.xuan.qqwebchat.dto;

public class ResetPasswordDTO {
    private String resetToken;
    private String newPassword;

    public ResetPasswordDTO() {
    }

    public String getResetToken() { return resetToken; }
    public void setResetToken(String resetToken) { this.resetToken = resetToken; }

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
