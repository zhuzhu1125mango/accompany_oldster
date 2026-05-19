package com.example.backend.service;

import com.example.backend.entity.LoginLog;
import com.example.backend.entity.Order;
import com.example.backend.entity.Role;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.ServiceType;
import com.example.backend.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface AdminService {
    
    List<User> getAllUsers();
    
    User updateUser(Long userId, User userData);
    
    void deleteUser(Long userId);
    
    User updateUserStatus(Long userId, Integer status);

    User updateUserRole(Long userId, Long roleId);

    List<Role> getAllRoles();
    
    // ==================== 服务管理完整CRUD ====================
    
    List<ServiceEntity> getAllServices();
    
    ServiceEntity getServiceById(Long serviceId);
    
    ServiceEntity createService(ServiceEntity service, Long serviceTypeId, Long companionId);
    
    ServiceEntity updateService(Long serviceId, ServiceEntity serviceData, Long serviceTypeId, Long companionId);
    
    void deleteService(Long serviceId);
    
    ServiceEntity updateServiceStatus(Long serviceId, Integer status);
    
    List<ServiceEntity> getServicesByServiceType(Long serviceTypeId);
    
    List<ServiceEntity> getServicesByCompanion(Long companionId);
    
    List<ServiceEntity> getServicesByStatus(Integer status);
    
    List<ServiceEntity> searchServices(String keyword);
    
    // ==================== 服务类型管理 ====================
    
    List<ServiceType> getAllServiceTypes();
    
    ServiceType createServiceType(ServiceType serviceType);
    
    ServiceType updateServiceType(Long serviceTypeId, ServiceType serviceTypeData);
    
    void deleteServiceType(Long serviceTypeId);
    
    // ==================== 订单管理 ====================
    
    List<Order> getAllOrders();
    
    Order updateOrderStatus(Long orderId, Long orderStatusId);
    
    // ==================== 登录日志管理完整功能 ====================
    
    List<LoginLog> getAllLoginLogs();
    
    LoginLog getLoginLogById(Long logId);
    
    List<LoginLog> searchLoginLogs(String username, LocalDateTime startTime, LocalDateTime endTime, Boolean success);
    
    List<LoginLog> getLoginLogsByUsername(String username);
    
    List<LoginLog> getLoginLogsBySuccess(Boolean success);
    
    List<LoginLog> getLoginLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    void deleteLoginLog(Long logId);
    
    void deleteLoginLogs(List<Long> logIds);
    
    long countLoginLogsByUsername(String username);
    
    long countFailedLoginAttempts(String username, LocalDateTime since);
    
    // ==================== 从SystemAdminService合并的新方法 ====================
    
    Map<String, Object> getDashboardStats();

    List<Map<String, Object>> getAllUsersDetail();

    Map<String, Object> getUserDetail(Long userId);

    Map<String, Object> updateUser(Long userId, Map<String, Object> userData);

    Role createRole(Role role);

    Role updateRole(Long roleId, Role roleData);

    void deleteRole(Long roleId);

    void assignRole(Long userId, Long roleId);

    ServiceEntity createService(ServiceEntity service);

    ServiceEntity updateService(Long serviceId, ServiceEntity serviceData);

    List<Map<String, Object>> getAllOrdersDetail();

    List<Map<String, Object>> getLoginLogs(String username, String startDate, String endDate);

    List<Map<String, Object>> getAllFeedbacks();

    void updateFeedbackStatus(Long feedbackId, String status);

    List<Map<String, Object>> getAllEvaluations();

    Map<String, Object> getSystemHealth();

    Map<String, Object> getSystemInfo();
}
