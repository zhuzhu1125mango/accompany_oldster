package com.example.backend.service;

public interface CacheService {
    
    void cacheService(Long serviceId, Object serviceData);
    
    Object getCachedService(Long serviceId);
    
    void evictService(Long serviceId);
    
    void cacheServiceTypes(Object serviceTypes);
    
    Object getCachedServiceTypes();
    
    void evictServiceTypes();
    
    void cacheHospitals(Object hospitals);
    
    Object getCachedHospitals();
    
    void evictHospitals();
    
    void cacheCompanion(Long companionId, Object companionData);
    
    Object getCachedCompanion(Long companionId);
    
    void evictCompanion(Long companionId);
    
    void cacheOrder(Long orderId, Object orderData);
    
    Object getCachedOrder(Long orderId);
    
    void evictOrder(Long orderId);
    
    void incrementVisitCount(String key);
    
    Long getVisitCount(String key);
    
    boolean tryLock(String lockKey, long timeoutSeconds);
    
    void releaseLock(String lockKey);
}