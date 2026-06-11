package com.xuan.qqwebchat.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token 黑名单 —— 退出登录或强制失效的 JWT 加入黑名单，拒绝后续请求
 */
@Component
public class TokenBlacklist {

    private static final Logger log = LoggerFactory.getLogger(TokenBlacklist.class);

    /** token -> 过期时间戳(毫秒) */
    private final Map<String, Long> blacklist = new ConcurrentHashMap<>();

    /**
     * 将 token 加入黑名单
     * @param token       要拉黑的 token
     * @param expMillis   token 自带过期时间戳，过了这个时间自动从黑名单移除
     */
    public void add(String token, long expMillis) {
        blacklist.put(token, expMillis);
        log.info("Token已加入黑名单, 过期时间: {}", expMillis);
    }

    /**
     * 检查 token 是否在黑名单中
     */
    public boolean isBlacklisted(String token) {
        return blacklist.containsKey(token);
    }

    /**
     * 每 5 分钟清理已过期的黑名单条目
     */
    @Scheduled(fixedRate = 300_000)
    public void cleanExpired() {
        long now = System.currentTimeMillis();
        blacklist.entrySet().removeIf(entry -> entry.getValue() < now);
    }
}
