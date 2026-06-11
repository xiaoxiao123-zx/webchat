package com.xuan.qqwebchat.controller;

import com.xuan.qqwebchat.dto.LoginDTO;
import com.xuan.qqwebchat.dto.RegisterDTO;
import com.xuan.qqwebchat.dto.ResetPasswordDTO;
import com.xuan.qqwebchat.exception.BusinessException;
import com.xuan.qqwebchat.pojo.Result;
import com.xuan.qqwebchat.pojo.User;
import com.xuan.qqwebchat.service.UserService;
import com.xuan.qqwebchat.utils.JwtUtil;
import com.xuan.qqwebchat.utils.TokenBlacklist;
import com.xuan.qqwebchat.vo.LoginVO;
import com.xuan.qqwebchat.vo.UserVO;
import io.jsonwebtoken.Claims;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Resource
    private UserService userService;

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private TokenBlacklist tokenBlacklist;

    @PostMapping("/register")
    public Result<LoginVO> register(@RequestBody RegisterDTO dto) {
        validateRegister(dto);

        User user = userService.register(dto.getUsername(), dto.getPassword());
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        UserVO userVO = new UserVO(user.getId(), user.getUsername());
        log.info("用户注册成功: {}", dto.getUsername());
        return Result.success(new LoginVO(token, userVO));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().isBlank()) {
            throw new BusinessException(400, "用户名不能为空");
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BusinessException(400, "密码不能为空");
        }

        User user = userService.login(dto.getUsername(), dto.getPassword());
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        UserVO userVO = new UserVO(user.getId(), user.getUsername());
        log.info("用户登录成功: {}", dto.getUsername());
        return Result.success(new LoginVO(token, userVO));
    }

    /** 退出登录 —— 将当前 Token 加入黑名单 */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                Claims claims = jwtUtil.validateToken(token);
                tokenBlacklist.add(token, claims.getExpiration().getTime());
                log.info("用户登出: {}", claims.getSubject());
            } catch (Exception e) {
                // token 已过期，只需前端清除即可
                log.info("Token已过期，无需加入黑名单");
            }
        }
        return Result.success();
    }

    /** 忘记密码 —— 生成重置 Token（生产环境应通过邮件发送） */
    @PostMapping("/forgot-password")
    public Result<Map<String, String>> forgotPassword(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        if (username == null || username.isBlank()) {
            throw new BusinessException(400, "用户名不能为空");
        }

        String resetToken = userService.generateResetToken(username);
        Map<String, String> data = new HashMap<>();
        data.put("resetToken", resetToken);
        data.put("message", "重置Token已生成，请使用该Token重置密码（生产环境应通过邮件发送）");
        return Result.success(data);
    }

    /** 重置密码 —— 使用重置 Token 设置新密码 */
    @PostMapping("/reset-password")
    public Result<Void> resetPassword(@RequestBody ResetPasswordDTO dto) {
        if (dto.getResetToken() == null || dto.getResetToken().isBlank()) {
            throw new BusinessException(400, "重置Token不能为空");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().isBlank()) {
            throw new BusinessException(400, "新密码不能为空");
        }
        if (dto.getNewPassword().length() < 6) {
            throw new BusinessException(400, "密码长度不能少于6位");
        }

        userService.resetPassword(dto.getResetToken(), dto.getNewPassword());
        log.info("密码重置成功");
        return Result.success();
    }

    /** 查询某用户的密保问题（公开接口，用于忘记密码流程） */
    @PostMapping("/security-question")
    public Result<Map<String, String>> getSecurityQuestion(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        if (username == null || username.isBlank()) throw new BusinessException(400, "用户名不能为空");
        var user = userService.findByUsername(username);
        if (user == null) throw new BusinessException(404, "用户不存在");
        Map<String, String> data = new HashMap<>();
        data.put("hasSecurity", user.getSecurityQuestion() != null ? "true" : "false");
        if (user.getSecurityQuestion() != null) {
            data.put("question", user.getSecurityQuestion());
        }
        return Result.success(data);
    }

    /** 通过密保重置密码（无需登录） */
    @PostMapping("/reset-by-security")
    public Result<Void> resetBySecurity(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String answer = body.get("answer");
        String newPassword = body.get("newPassword");
        if (username == null || username.isBlank()) throw new BusinessException(400, "用户名不能为空");
        if (answer == null || answer.isBlank()) throw new BusinessException(400, "密保答案不能为空");
        if (newPassword == null || newPassword.length() < 6) throw new BusinessException(400, "新密码长度不能少于6位");
        userService.resetPasswordBySecurity(username, answer, newPassword);
        log.info("用户 {} 通过密保重置密码", username);
        return Result.success();
    }

    private void validateRegister(RegisterDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().isBlank()) {
            throw new BusinessException(400, "用户名不能为空");
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BusinessException(400, "密码不能为空");
        }
        if (dto.getPassword().length() < 6) {
            throw new BusinessException(400, "密码长度不能少于6位");
        }
    }
}
