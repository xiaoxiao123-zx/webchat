package com.xuan.qqwebchat.controller;

import com.xuan.qqwebchat.dto.FriendAddDTO;
import com.xuan.qqwebchat.pojo.Result;
import com.xuan.qqwebchat.service.FriendService;
import com.xuan.qqwebchat.vo.FriendVO;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    private static final Logger log = LoggerFactory.getLogger(FriendController.class);

    @Resource
    private FriendService friendService;

    /** 发送好友申请 */
    @PostMapping("/add")
    public Result<Void> addFriend(@RequestAttribute("userId") String userId,
                                   @RequestBody FriendAddDTO dto) {
        friendService.sendRequest(userId, dto.getFriendName());
        return Result.success();
    }

    /** 同意好友申请 */
    @PostMapping("/accept/{requestId}")
    public Result<Void> acceptRequest(@RequestAttribute("userId") String userId,
                                       @PathVariable Long requestId) {
        friendService.acceptRequest(userId, requestId);
        return Result.success();
    }

    /** 拒绝好友申请 */
    @PostMapping("/reject/{requestId}")
    public Result<Void> rejectRequest(@RequestAttribute("userId") String userId,
                                       @PathVariable Long requestId) {
        friendService.rejectRequest(userId, requestId);
        return Result.success();
    }

    /** 删除好友 */
    @DeleteMapping("/{friendId}")
    public Result<Void> removeFriend(@RequestAttribute("userId") String userId,
                                      @PathVariable String friendId) {
        friendService.removeFriend(userId, friendId);
        return Result.success();
    }

    /** 好友列表 */
    @GetMapping("/list")
    public Result<List<FriendVO>> listFriends(@RequestAttribute("userId") String userId) {
        return Result.success(friendService.listFriends(userId));
    }

    /** 待处理的申请 (别人发给我的) */
    @GetMapping("/requests")
    public Result<List<FriendVO>> listPendingRequests(@RequestAttribute("userId") String userId) {
        return Result.success(friendService.listPendingRequests(userId));
    }
}
