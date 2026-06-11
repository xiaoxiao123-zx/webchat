package com.xuan.qqwebchat.controller;

import com.xuan.qqwebchat.dto.ChangePasswordDTO;
import com.xuan.qqwebchat.pojo.Result;
import com.xuan.qqwebchat.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    /** 修改密码（验证旧密码） */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestAttribute("userId") String userId,
                                        @RequestBody ChangePasswordDTO dto) {
        userService.changePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.success();
    }

    /** 设置密保 */
    @PutMapping("/security")
    public Result<Void> setSecurityQA(@RequestAttribute("userId") String userId,
                                       @RequestBody Map<String, String> body) {
        userService.setSecurityQA(userId, body.get("question"), body.get("answer"));
        return Result.success();
    }

    /** 查询密保状态 */
    @GetMapping("/security")
    public Result<Map<String, String>> getSecurityQA(@RequestAttribute("userId") String userId) {
        var user = userService.findById(userId);
        Map<String, String> data = new HashMap<>();
        data.put("hasSecurity", user != null && user.getSecurityQuestion() != null ? "true" : "false");
        if (user != null && user.getSecurityQuestion() != null) {
            data.put("question", user.getSecurityQuestion());
        }
        return Result.success(data);
    }
}
