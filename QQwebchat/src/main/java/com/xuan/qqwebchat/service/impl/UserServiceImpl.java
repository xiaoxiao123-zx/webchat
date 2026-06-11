package com.xuan.qqwebchat.service.impl;

import com.xuan.qqwebchat.exception.BusinessException;
import com.xuan.qqwebchat.mapper.UserMapper;
import com.xuan.qqwebchat.pojo.User;
import com.xuan.qqwebchat.service.UserService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Resource
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /** 密码重置 token: resetToken -> userId */
    private final Map<String, String> resetTokens = new ConcurrentHashMap<>();

    @Override
    public User register(String username, String password) {
        if (userMapper.countByUsername(username) > 0) {
            log.warn("注册失败，用户名已存在: {}", username);
            throw new BusinessException(409, "用户名已存在");
        }

        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setCreateTime(LocalDateTime.now());

        userMapper.insert(user);
        log.info("用户注册成功: {}", username);
        return user;
    }

    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        return user;
    }

    @Override
    public User findById(String userId) {
        return userMapper.findById(userId);
    }

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public String generateResetToken(String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        String resetToken = UUID.randomUUID().toString();
        resetTokens.put(resetToken, user.getId());
        log.info("为用户 {} 生成密码重置Token", username);
        return resetToken;
    }

    @Override
    public void resetPassword(String resetToken, String newPassword) {
        String userId = resetTokens.remove(resetToken);
        if (userId == null) {
            throw new BusinessException(400, "重置Token无效或已过期");
        }

        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        String encoded = passwordEncoder.encode(newPassword);
        userMapper.updatePassword(user.getId(), encoded);
        log.info("用户 {} 密码重置成功", user.getUsername());
    }

    @Override
    public void changePassword(String userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        // 校验旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(400, "旧密码错误");
        }

        // 校验新密码长度
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException(400, "新密码长度不能少于6位");
        }

        String encoded = passwordEncoder.encode(newPassword);
        userMapper.updatePassword(user.getId(), encoded);
        log.info("用户 {} 修改密码成功", user.getUsername());
    }

    @Override
    public void updatePassword(String userId, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        String encoded = passwordEncoder.encode(newPassword);
        userMapper.updatePassword(user.getId(), encoded);
        log.info("用户 {} 密码修改成功", user.getUsername());
    }

    @Override
    public void setSecurityQA(String userId, String question, String answer) {
        if (question == null || question.isBlank() || answer == null || answer.isBlank()) {
            throw new BusinessException(400, "密保问题和答案不能为空");
        }
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        String encodedAnswer = passwordEncoder.encode(answer);
        userMapper.updateSecurityQA(user.getId(), question, encodedAnswer);
        log.info("用户 {} 设置密保", user.getUsername());
    }

    @Override
    public void resetPasswordBySecurity(String username, String answer, String newPassword) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (user.getSecurityQuestion() == null) {
            throw new BusinessException(400, "该用户未设置密保");
        }
        if (answer == null || !passwordEncoder.matches(answer, user.getSecurityAnswer())) {
            throw new BusinessException(400, "密保答案错误");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException(400, "新密码长度不能少于6位");
        }
        String encoded = passwordEncoder.encode(newPassword);
        userMapper.updatePassword(user.getId(), encoded);
        log.info("用户 {} 通过密保重置密码", user.getUsername());
    }
}
