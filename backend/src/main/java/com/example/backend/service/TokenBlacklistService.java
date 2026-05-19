package com.example.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;

@Service
public class TokenBlacklistService {

    private static final Logger logger = LoggerFactory.getLogger(TokenBlacklistService.class);

    private static final String BLACKLIST_KEY_PREFIX = "jwt:blacklist:";

    private final RedisTemplate<String, Object> redisTemplate;

    @Autowired
    public TokenBlacklistService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void blacklistToken(String token, Instant expiresAt) {
        String tokenHash = hashToken(token);
        String key = BLACKLIST_KEY_PREFIX + tokenHash;

        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if (ttl.isNegative()) {
            ttl = Duration.ZERO;
        }

        try {
            redisTemplate.opsForValue().set(key, "1", ttl);
            logger.info("Token added to blacklist with TTL {} seconds", ttl.getSeconds());
        } catch (DataAccessException e) {
            logger.error("Redis unavailable while blacklisting token", e);
            throw new IllegalStateException("Unable to access token blacklist store", e);
        }
    }

    public boolean isBlacklisted(String token) {
        if (token == null) {
            return false;
        }

        String tokenHash = hashToken(token);
        String key = BLACKLIST_KEY_PREFIX + tokenHash;

        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (DataAccessException e) {
            // Degrade gracefully in development when Redis is temporarily unavailable.
            logger.warn("Redis unavailable during blacklist check, allowing token temporarily", e);
            return false;
        }
    }

    private String hashToken(String token) {
        if (token == null) {
            return "";
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            logger.error("SHA-256 algorithm not found", e);
            return String.valueOf(token.hashCode());
        }
    }
}
