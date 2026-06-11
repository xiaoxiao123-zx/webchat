package com.xuan.qqwebchat.service;

import com.xuan.qqwebchat.pojo.User;

public interface UserService {
    /**
     * 注册新用户
     * @return 注册成功的用户
     * @throws RuntimeException 用户名已存在
     */
    User register(String username, String password);

    /**
     * 登录验证
     * @return 验证通过的用户
     * @throws RuntimeException 用户名不存在或密码错误
     */
    User login(String username, String password);

    /**
     * 根据 ID 查找用户
     */
    User findById(String userId);

    /**
     * 根据用户名查找用户
     */
    User findByUsername(String username);

    /**
     * 生成密码重置 token
     * @return 重置 token，凭此 token 可重置密码
     * @throws RuntimeException 用户名不存在
     */
    String generateResetToken(String username);

    /**
     * 使用重置 token 修改密码
     * @throws RuntimeException token 无效或已过期
     */
    void resetPassword(String resetToken, String newPassword);

    /**
     * 修改密码（已登录用户，需验证旧密码）
     */
    void changePassword(String userId, String oldPassword, String newPassword);

    /**
     * 修改密码（管理员或重置逻辑，无需旧密码）
     */
    void updatePassword(String userId, String newPassword);

    /**
     * 设置密保问题和答案
     */
    void setSecurityQA(String userId, String question, String answer);

    /**
     * 通过密保重置密码（无需登录）
     */
    void resetPasswordBySecurity(String username, String answer, String newPassword);
}
