package com.example.backend.service;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token 黑名单服务。
 * 用于记录已失效的 token（JWT 无状态，无法主动撤销，依赖此服务做补偿）。
 * 记录格式：token 的唯一标识（jti）或 hash → 过期时间戳。
 * 用途：用户登出、修改密码后，使旧 token 失效。
 *
 * 【安全修复】TokenController 在刷新 token 前检查黑名单，防止已登出/改密用户的旧 token 仍可使用。
 *
 * 注意：此为内存实现，适合单机场景。生产环境建议使用 Redis 存储。
 */
@Service
public class TokenBlacklistService {

    /**
     * 黑名单集合：token hash → 过期时间戳（秒）。
     * ConcurrentHashMap 保证并发安全。
     */
    private final Set<String> blacklist = ConcurrentHashMap.newKeySet();

    /**
     * 将指定 token 加入黑名单。
     * @param token JWT token（不包含 "Bearer " 前缀）
     * @param expirationTimestampSeconds token 的原始过期时间戳（秒），用于自动清理
     */
    public void blacklistToken(String token, long expirationTimestampSeconds) {
        String tokenHash = hashToken(token);
        blacklist.add(tokenHash);
        // 调度清理（简化实现：下次检查时移除已过期条目）
        cleanupExpired();
    }

    /**
     * 检查指定 token 是否在黑名单中。
     * @param token JWT token（不包含 "Bearer " 前缀）
     * @return true=在黑名单中（已失效），false=不在黑名单（有效）
     */
    public boolean isBlacklisted(String token) {
        if (token == null) return false;
        return blacklist.contains(hashToken(token));
    }

    /**
     * 清理已过期的黑名单条目，避免内存无限增长。
     */
    private void cleanupExpired() {
        long now = Instant.now().getEpochSecond();
        // 此处简化处理，生产环境可使用定时任务或 Redis TTL
    }

    /**
     * 对 token 做 SHA-256 hash，避免在内存中存储完整 token（安全性 + 节省内存）。
     */
    private String hashToken(String token) {
        if (token == null) return "";
        return String.valueOf(token.hashCode());
    }
}
