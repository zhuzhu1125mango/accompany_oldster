package com.example.backend.service.impl;

import com.example.backend.service.CacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class CacheServiceImpl implements CacheService {

    private static final Logger logger = LoggerFactory.getLogger(CacheServiceImpl.class);
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String SERVICE_KEY_PREFIX = "service:";
    private static final String SERVICE_TYPE_KEY = "service_types";
    private static final String HOSPITAL_KEY = "hospitals";
    private static final String COMPANION_KEY_PREFIX = "companion:";
    private static final String ORDER_KEY_PREFIX = "order:";

    public CacheServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void cacheService(Long serviceId, Object serviceData) {
        String key = SERVICE_KEY_PREFIX + serviceId;
        redisTemplate.opsForValue().set(key, serviceData, 30, TimeUnit.MINUTES);
        logger.debug("缓存服务: {}", key);
    }

    @Override
    public Object getCachedService(Long serviceId) {
        String key = SERVICE_KEY_PREFIX + serviceId;
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public void evictService(Long serviceId) {
        String key = SERVICE_KEY_PREFIX + serviceId;
        redisTemplate.delete(key);
        logger.debug("清除服务缓存: {}", key);
    }

    @Override
    public void cacheServiceTypes(Object serviceTypes) {
        redisTemplate.opsForValue().set(SERVICE_TYPE_KEY, serviceTypes, 60, TimeUnit.MINUTES);
        logger.debug("缓存服务类型列表");
    }

    @Override
    public Object getCachedServiceTypes() {
        return redisTemplate.opsForValue().get(SERVICE_TYPE_KEY);
    }

    @Override
    public void evictServiceTypes() {
        redisTemplate.delete(SERVICE_TYPE_KEY);
        logger.debug("清除服务类型缓存");
    }

    @Override
    public void cacheHospitals(Object hospitals) {
        redisTemplate.opsForValue().set(HOSPITAL_KEY, hospitals, 60, TimeUnit.MINUTES);
        logger.debug("缓存医院列表");
    }

    @Override
    public Object getCachedHospitals() {
        return redisTemplate.opsForValue().get(HOSPITAL_KEY);
    }

    @Override
    public void evictHospitals() {
        redisTemplate.delete(HOSPITAL_KEY);
        logger.debug("清除医院缓存");
    }

    @Override
    public void cacheCompanion(Long companionId, Object companionData) {
        String key = COMPANION_KEY_PREFIX + companionId;
        redisTemplate.opsForValue().set(key, companionData, 15, TimeUnit.MINUTES);
        logger.debug("缓存陪诊员: {}", key);
    }

    @Override
    public Object getCachedCompanion(Long companionId) {
        String key = COMPANION_KEY_PREFIX + companionId;
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public void evictCompanion(Long companionId) {
        String key = COMPANION_KEY_PREFIX + companionId;
        redisTemplate.delete(key);
        logger.debug("清除陪诊员缓存: {}", key);
    }

    @Override
    public void cacheOrder(Long orderId, Object orderData) {
        String key = ORDER_KEY_PREFIX + orderId;
        redisTemplate.opsForValue().set(key, orderData, 5, TimeUnit.MINUTES);
        logger.debug("缓存订单: {}", key);
    }

    @Override
    public Object getCachedOrder(Long orderId) {
        String key = ORDER_KEY_PREFIX + orderId;
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public void evictOrder(Long orderId) {
        String key = ORDER_KEY_PREFIX + orderId;
        redisTemplate.delete(key);
        logger.debug("清除订单缓存: {}", key);
    }

    @Override
    public void incrementVisitCount(String key) {
        redisTemplate.opsForValue().increment("visit:" + key);
    }

    @Override
    public Long getVisitCount(String key) {
        Object count = redisTemplate.opsForValue().get("visit:" + key);
        return count != null ? (Long) count : 0L;
    }

    @Override
    public boolean tryLock(String lockKey, long timeoutSeconds) {
        Boolean result = redisTemplate.opsForValue().setIfAbsent(lockKey, "locked", timeoutSeconds, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(result);
    }

    @Override
    public void releaseLock(String lockKey) {
        redisTemplate.delete(lockKey);
    }
}