package com.example.backend.controller;

import com.example.backend.entity.LoginLog;
import com.example.backend.entity.Role;
import com.example.backend.entity.User;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.Order;
import com.example.backend.service.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('community_admin', 'system_admin')")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // 用户管理
    @GetMapping("/users")
    public ResponseEntity<List<User>> getUsers() {
        logger.info("获取所有用户");
        List<User> users = adminService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User userData) {
        logger.info("更新用户信息: {}", id);
        User user = adminService.updateUser(id, userData);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        logger.info("删除用户: {}", id);
        adminService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "用户删除成功"));
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<Map<String, String>> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> status) {
        logger.info("更新用户状态: {}", id);
        adminService.updateUserStatus(id, status.get("status"));
        return ResponseEntity.ok(Map.of("message", "用户状态更新成功"));
    }

    @GetMapping("/roles")
    public ResponseEntity<List<Role>> getAllRoles() {
        logger.info("获取所有角色");
        List<Role> roles = adminService.getAllRoles();
        return ResponseEntity.ok(roles);
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<Map<String, String>> updateUserRole(@PathVariable Long id, @RequestBody Map<String, Long> roleData) {
        logger.info("更新用户角色: {}", id);
        adminService.updateUserRole(id, roleData.get("roleId"));
        return ResponseEntity.ok(Map.of("message", "用户角色更新成功"));
    }

    // 服务管理
    @GetMapping("/services")
    public ResponseEntity<List<ServiceEntity>> getServices() {
        logger.info("获取所有服务");
        List<ServiceEntity> services = adminService.getAllServices();
        return ResponseEntity.ok(services);
    }

    @PutMapping("/services/{id}")
    public ResponseEntity<ServiceEntity> updateService(@PathVariable Long id, @RequestBody ServiceEntity serviceData) {
        logger.info("更新服务信息: {}", id);
        ServiceEntity service = adminService.updateService(id, serviceData);
        return ResponseEntity.ok(service);
    }

    @DeleteMapping("/services/{id}")
    public ResponseEntity<Map<String, String>> deleteService(@PathVariable Long id) {
        logger.info("删除服务: {}", id);
        adminService.deleteService(id);
        return ResponseEntity.ok(Map.of("message", "服务删除成功"));
    }

    @PutMapping("/services/{id}/status")
    public ResponseEntity<Map<String, String>> updateServiceStatus(@PathVariable Long id, @RequestBody Map<String, Integer> status) {
        logger.info("更新服务状态: {}", id);
        adminService.updateServiceStatus(id, status.get("status"));
        return ResponseEntity.ok(Map.of("message", "服务状态更新成功"));
    }

    // 订单管理
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getOrders() {
        logger.info("获取所有订单");
        List<Order> orders = adminService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Map<String, String>> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, Long> status) {
        logger.info("更新订单状态: {}", id);
        adminService.updateOrderStatus(id, status.get("statusId"));
        return ResponseEntity.ok(Map.of("message", "订单状态更新成功"));
    }

    // 登录日志管理（仅系统管理员）
    @GetMapping("/login-logs")
    @PreAuthorize("hasRole('system_admin')")
    public ResponseEntity<List<LoginLog>> getLoginLogs() {
        logger.info("获取登录日志");
        List<LoginLog> logs = adminService.getAllLoginLogs();
        return ResponseEntity.ok(logs);
    }
}