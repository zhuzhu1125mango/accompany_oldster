package com.example.backend.controller;

import com.example.backend.dto.OrderAdminDTO;
import com.example.backend.dto.UserAdminDTO;
import com.example.backend.entity.LoginLog;
import com.example.backend.entity.Order;
import com.example.backend.entity.Role;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.User;
import com.example.backend.service.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    // ==================== 用户管理 ====================

    /**
     * 【安全修复】返回 UserAdminDTO 而非 User 实体。
     * UserAdminDTO 不包含 password 字段，防止 BCrypt 哈希值被序列化泄露。
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserAdminDTO>> getUsers() {
        logger.info("获取所有用户");
        List<User> users = adminService.getAllUsers();
        List<UserAdminDTO> dtos = users.stream()
                .map(this::convertToUserAdminDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private UserAdminDTO convertToUserAdminDTO(User user) {
        UserAdminDTO dto = new UserAdminDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setName(user.getName());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        dto.setAddress(user.getAddress());
        dto.setAge(user.getAge());
        dto.setGender(user.getGender());
        dto.setIdCard(user.getIdCard());
        dto.setAvatar(user.getAvatar());
        dto.setStatus(user.getStatus());
        dto.setPoints(user.getPoints());
        dto.setCreatedAt(user.getCreatedAt());
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            dto.setRoleName(user.getRoles().iterator().next().getName());
        }
        return dto;
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserAdminDTO> updateUser(@PathVariable Long id, @RequestBody User userData) {
        logger.info("更新用户信息: {}", id);
        User user = adminService.updateUser(id, userData);
        return ResponseEntity.ok(convertToUserAdminDTO(user));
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

    // ==================== 服务管理 ====================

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

    // ==================== 订单管理 ====================

    /**
     * 【安全修复】返回 OrderAdminDTO 而非 Order 实体。
     * OrderAdminDTO 不含关联实体的嵌套详情，避免循环序列化时泄露 User 密码字段。
     */
    @GetMapping("/orders")
    public ResponseEntity<List<OrderAdminDTO>> getOrders() {
        logger.info("获取所有订单");
        List<Order> orders = adminService.getAllOrders();
        List<OrderAdminDTO> dtos = orders.stream()
                .map(this::convertToOrderAdminDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private OrderAdminDTO convertToOrderAdminDTO(Order order) {
        OrderAdminDTO dto = new OrderAdminDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setAmount(order.getAmount());
        dto.setPatientName(order.getPatientName());
        dto.setPatientPhone(order.getPatientPhone());
        dto.setAppointmentTime(order.getAppointmentTime());
        dto.setActualServiceTime(order.getActualServiceTime());
        dto.setCompletionTime(order.getCompletionTime());
        dto.setCancelTime(order.getCancelTime());
        dto.setCancelReason(order.getCancelReason());
        dto.setNotes(order.getNotes());
        dto.setCreatedAt(order.getCreatedAt());
        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
            dto.setUserName(order.getUser().getName());
        }
        if (order.getService() != null) {
            dto.setServiceId(order.getService().getId());
            dto.setServiceName(order.getService().getName());
        }
        if (order.getCompanion() != null) {
            dto.setCompanionId(order.getCompanion().getId());
            dto.setCompanionName(order.getCompanion().getName());
        }
        if (order.getHospital() != null) {
            dto.setHospitalId(order.getHospital().getId());
            dto.setHospitalName(order.getHospital().getName());
        }
        if (order.getOrderStatus() != null) {
            dto.setOrderStatusId(order.getOrderStatus().getId());
            dto.setOrderStatusName(order.getOrderStatus().getName());
        }
        return dto;
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Map<String, String>> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, Long> status) {
        logger.info("更新订单状态: {}", id);
        adminService.updateOrderStatus(id, status.get("statusId"));
        return ResponseEntity.ok(Map.of("message", "订单状态更新成功"));
    }

    // ==================== 登录日志管理（仅系统管理员）====================

    @GetMapping("/login-logs")
    @PreAuthorize("hasRole('system_admin')")
    public ResponseEntity<List<LoginLog>> getLoginLogs() {
        logger.info("获取登录日志");
        List<LoginLog> logs = adminService.getAllLoginLogs();
        return ResponseEntity.ok(logs);
    }
}
