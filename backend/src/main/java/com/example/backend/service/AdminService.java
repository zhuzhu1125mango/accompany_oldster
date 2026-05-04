package com.example.backend.service;

import com.example.backend.entity.LoginLog;
import com.example.backend.entity.Order;
import com.example.backend.entity.Role;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.User;

import java.util.List;

public interface AdminService {
    
    List<User> getAllUsers();
    
    User updateUser(Long userId, User userData);
    
    void deleteUser(Long userId);
    
    User updateUserStatus(Long userId, Integer status);

    User updateUserRole(Long userId, Long roleId);

    List<Role> getAllRoles();
    
    List<ServiceEntity> getAllServices();
    
    ServiceEntity updateService(Long serviceId, ServiceEntity serviceData);
    
    void deleteService(Long serviceId);
    
    ServiceEntity updateServiceStatus(Long serviceId, Integer status);
    
    List<Order> getAllOrders();
    
    Order updateOrderStatus(Long orderId, Long orderStatusId);
    
    List<LoginLog> getAllLoginLogs();
}