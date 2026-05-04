package com.example.backend.service;

import com.example.backend.entity.Role;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.ServiceType;

import java.util.List;
import java.util.Map;

public interface SystemAdminService {

    Map<String, Object> getDashboardStats();

    List<Map<String, Object>> getAllUsersDetail();

    Map<String, Object> getUserDetail(Long userId);

    Map<String, Object> updateUser(Long userId, Map<String, Object> userData);

    void deleteUser(Long userId);

    void updateUserStatus(Long userId, Integer status);

    Role createRole(Role role);

    Role updateRole(Long roleId, Role roleData);

    void deleteRole(Long roleId);

    void assignRole(Long userId, Long roleId);

    ServiceType createServiceType(ServiceType serviceType);

    ServiceType updateServiceType(Long serviceTypeId, ServiceType serviceTypeData);

    void deleteServiceType(Long serviceTypeId);

    ServiceEntity createService(ServiceEntity service);

    ServiceEntity updateService(Long serviceId, ServiceEntity serviceData);

    void deleteService(Long serviceId);

    void updateServiceStatus(Long serviceId, Integer status);

    List<Map<String, Object>> getAllOrdersDetail();

    void updateOrderStatus(Long orderId, Long orderStatusId);

    List<Map<String, Object>> getLoginLogs(String username, String startDate, String endDate);

    List<Map<String, Object>> getAllFeedbacks();

    void updateFeedbackStatus(Long feedbackId, String status);

    List<Map<String, Object>> getAllEvaluations();

    Map<String, Object> getSystemHealth();

    Map<String, Object> getSystemInfo();
}