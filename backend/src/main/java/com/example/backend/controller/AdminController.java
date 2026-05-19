package com.example.backend.controller;

import com.example.backend.dto.AdminDTOConverter;
import com.example.backend.dto.OrderAdminDTO;
import com.example.backend.dto.UserAdminDTO;
import com.example.backend.entity.LoginLog;
import com.example.backend.entity.Order;
import com.example.backend.entity.Role;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.ServiceType;
import com.example.backend.entity.User;
import com.example.backend.service.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyAuthority('community_admin', 'system_admin')")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final AdminService adminService;
    private final AdminDTOConverter adminDTOConverter;

    @Autowired
    public AdminController(AdminService adminService, AdminDTOConverter adminDTOConverter) {
        this.adminService = adminService;
        this.adminDTOConverter = adminDTOConverter;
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
        List<UserAdminDTO> dtos = adminDTOConverter.convertToUserAdminDTOList(users);
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserAdminDTO> updateUser(@PathVariable Long id, @RequestBody User userData) {
        logger.info("更新用户信息: {}", id);
        User user = adminService.updateUser(id, userData);
        return ResponseEntity.ok(adminDTOConverter.convertToUserAdminDTO(user));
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

    // ==================== 服务管理完整CRUD ====================

    @GetMapping("/services")
    public ResponseEntity<List<Map<String, Object>>> getServices(
            @RequestParam(required = false) Long serviceTypeId,
            @RequestParam(required = false) Long companionId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        logger.info("获取服务列表 - 服务类型: {}, 陪诊员: {}, 状态: {}, 关键词: {}", 
                    serviceTypeId, companionId, status, keyword);
        
        List<ServiceEntity> services;
        if (keyword != null && !keyword.trim().isEmpty()) {
            services = adminService.searchServices(keyword);
        } else if (serviceTypeId != null) {
            services = adminService.getServicesByServiceType(serviceTypeId);
        } else if (companionId != null) {
            services = adminService.getServicesByCompanion(companionId);
        } else if (status != null) {
            services = adminService.getServicesByStatus(status);
        } else {
            services = adminService.getAllServices();
        }
        
        return ResponseEntity.ok(adminDTOConverter.convertServiceToMapList(services));
    }

    @GetMapping("/services/{id}")
    public ResponseEntity<Map<String, Object>> getServiceById(@PathVariable Long id) {
        logger.info("获取服务详情: {}", id);
        ServiceEntity service = adminService.getServiceById(id);
        return ResponseEntity.ok(adminDTOConverter.convertServiceToMap(service));
    }

    @PostMapping("/services")
    public ResponseEntity<Map<String, Object>> createService(@RequestBody Map<String, Object> serviceData) {
        logger.info("创建服务: {}", serviceData.get("name"));
        
        try {
            ServiceEntity service = new ServiceEntity();
            service.setName((String) serviceData.get("name"));
            service.setDescription((String) serviceData.get("description"));
            
            Object priceObj = serviceData.get("price");
            if (priceObj != null) {
                if (priceObj instanceof Number) {
                    service.setPrice(((Number) priceObj).doubleValue());
                } else {
                    service.setPrice(Double.parseDouble(priceObj.toString()));
                }
            }
            
            Object durationObj = serviceData.get("duration");
            if (durationObj != null) {
                if (durationObj instanceof Number) {
                    service.setDuration(((Number) durationObj).intValue());
                } else {
                    service.setDuration(Integer.parseInt(durationObj.toString()));
                }
            } else {
                service.setDuration(60);
            }
            
            Object statusObj = serviceData.get("status");
            if (statusObj != null) {
                if (statusObj instanceof Number) {
                    service.setStatus(((Number) statusObj).intValue());
                } else {
                    service.setStatus(Integer.parseInt(statusObj.toString()));
                }
            } else {
                service.setStatus(1);
            }
            
            Long serviceTypeId = null;
            Long companionId = null;
            
            Object serviceTypeIdObj = serviceData.get("serviceTypeId");
            if (serviceTypeIdObj != null) {
                serviceTypeId = serviceTypeIdObj instanceof Number ? 
                        ((Number) serviceTypeIdObj).longValue() : 
                        Long.parseLong(serviceTypeIdObj.toString());
            }
            
            Object companionIdObj = serviceData.get("companionId");
            if (companionIdObj != null) {
                companionId = companionIdObj instanceof Number ? 
                        ((Number) companionIdObj).longValue() : 
                        Long.parseLong(companionIdObj.toString());
            }
            
            ServiceEntity created = adminService.createService(service, serviceTypeId, companionId);
            return ResponseEntity.ok(adminDTOConverter.convertServiceToMap(created));
        } catch (Exception e) {
            logger.error("创建服务失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", "创建服务失败: " + e.getMessage()));
        }
    }

    @PutMapping("/services/{id}")
    public ResponseEntity<Map<String, Object>> updateService(@PathVariable Long id, @RequestBody Map<String, Object> serviceData) {
        logger.info("更新服务信息: {}", id);
        
        try {
            ServiceEntity serviceDataEntity = new ServiceEntity();
            
            if (serviceData.containsKey("name")) {
                serviceDataEntity.setName((String) serviceData.get("name"));
            }
            if (serviceData.containsKey("description")) {
                serviceDataEntity.setDescription((String) serviceData.get("description"));
            }
            if (serviceData.containsKey("price")) {
                Object priceObj = serviceData.get("price");
                if (priceObj instanceof Number) {
                    serviceDataEntity.setPrice(((Number) priceObj).doubleValue());
                } else {
                    serviceDataEntity.setPrice(Double.parseDouble(priceObj.toString()));
                }
            }
            if (serviceData.containsKey("duration")) {
                Object durationObj = serviceData.get("duration");
                if (durationObj instanceof Number) {
                    serviceDataEntity.setDuration(((Number) durationObj).intValue());
                } else {
                    serviceDataEntity.setDuration(Integer.parseInt(durationObj.toString()));
                }
            }
            
            Long serviceTypeId = null;
            Long companionId = null;
            
            if (serviceData.containsKey("serviceTypeId")) {
                Object serviceTypeIdObj = serviceData.get("serviceTypeId");
                serviceTypeId = serviceTypeIdObj instanceof Number ? 
                        ((Number) serviceTypeIdObj).longValue() : 
                        Long.parseLong(serviceTypeIdObj.toString());
            }
            
            if (serviceData.containsKey("companionId")) {
                Object companionIdObj = serviceData.get("companionId");
                companionId = companionIdObj instanceof Number ? 
                        ((Number) companionIdObj).longValue() : 
                        Long.parseLong(companionIdObj.toString());
            }
            
            ServiceEntity updated = adminService.updateService(id, serviceDataEntity, serviceTypeId, companionId);
            return ResponseEntity.ok(adminDTOConverter.convertServiceToMap(updated));
        } catch (Exception e) {
            logger.error("更新服务失败", e);
            return ResponseEntity.badRequest().body(Map.of("error", "更新服务失败: " + e.getMessage()));
        }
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

    // ==================== 服务类型管理 ====================

    @GetMapping("/service-types")
    public ResponseEntity<List<ServiceType>> getAllServiceTypes() {
        logger.info("获取所有服务类型");
        List<ServiceType> types = adminService.getAllServiceTypes();
        return ResponseEntity.ok(types);
    }

    @PostMapping("/service-types")
    public ResponseEntity<ServiceType> createServiceType(@RequestBody ServiceType serviceType) {
        logger.info("创建服务类型: {}", serviceType.getName());
        ServiceType created = adminService.createServiceType(serviceType);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/service-types/{id}")
    public ResponseEntity<ServiceType> updateServiceType(@PathVariable Long id, @RequestBody ServiceType serviceTypeData) {
        logger.info("更新服务类型: {}", id);
        ServiceType updated = adminService.updateServiceType(id, serviceTypeData);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/service-types/{id}")
    public ResponseEntity<Map<String, String>> deleteServiceType(@PathVariable Long id) {
        logger.info("删除服务类型: {}", id);
        adminService.deleteServiceType(id);
        return ResponseEntity.ok(Map.of("message", "服务类型删除成功"));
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
        List<OrderAdminDTO> dtos = adminDTOConverter.convertToOrderAdminDTOList(orders);
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Map<String, String>> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, Long> status) {
        logger.info("更新订单状态: {}", id);
        adminService.updateOrderStatus(id, status.get("statusId"));
        return ResponseEntity.ok(Map.of("message", "订单状态更新成功"));
    }

    // ==================== 登录日志管理（仅系统管理员）====================

    @GetMapping("/login-logs")
    @PreAuthorize("hasAuthority('system_admin')")
    public ResponseEntity<List<Map<String, Object>>> getLoginLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) Boolean success) {
        logger.info("获取登录日志 - 用户名: {}, 开始时间: {}, 结束时间: {}, 成功: {}", 
                    username, startTime, endTime, success);
        
        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;
        
        if (startTime != null && !startTime.isEmpty()) {
            startDateTime = LocalDateTime.parse(startTime + " 00:00:00", 
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        if (endTime != null && !endTime.isEmpty()) {
            endDateTime = LocalDateTime.parse(endTime + " 23:59:59", 
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        
        List<LoginLog> logs = adminService.searchLoginLogs(username, startDateTime, endDateTime, success);
        return ResponseEntity.ok(adminDTOConverter.convertLoginLogToMapList(logs));
    }

    @GetMapping("/login-logs/{id}")
    @PreAuthorize("hasAuthority('system_admin')")
    public ResponseEntity<Map<String, Object>> getLoginLogById(@PathVariable Long id) {
        logger.info("获取登录日志详情: {}", id);
        LoginLog log = adminService.getLoginLogById(id);
        return ResponseEntity.ok(adminDTOConverter.convertLoginLogToMap(log));
    }

    @DeleteMapping("/login-logs/{id}")
    @PreAuthorize("hasAuthority('system_admin')")
    public ResponseEntity<Map<String, String>> deleteLoginLog(@PathVariable Long id) {
        logger.info("删除登录日志: {}", id);
        adminService.deleteLoginLog(id);
        return ResponseEntity.ok(Map.of("message", "登录日志删除成功"));
    }

    @PostMapping("/login-logs/batch-delete")
    @PreAuthorize("hasAuthority('system_admin')")
    public ResponseEntity<Map<String, Object>> batchDeleteLoginLogs(@RequestBody Map<String, List<Long>> request) {
        logger.info("批量删除登录日志");
        List<Long> logIds = request.get("ids");
        if (logIds == null || logIds.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "请选择要删除的日志"));
        }
        adminService.deleteLoginLogs(logIds);
        return ResponseEntity.ok(Map.of("message", "成功删除 " + logIds.size() + " 条登录日志"));
    }

    @GetMapping("/login-logs/stats")
    @PreAuthorize("hasAuthority('system_admin')")
    public ResponseEntity<Map<String, Object>> getLoginLogStats(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String since) {
        logger.info("获取登录日志统计 - 用户名: {}, 起始时间: {}", username, since);
        
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime sinceDateTime = null;
        if (since != null && !since.isEmpty()) {
            sinceDateTime = LocalDateTime.parse(since + " 00:00:00", 
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } else {
            sinceDateTime = LocalDateTime.now().minusDays(30);
        }
        
        if (username != null && !username.isEmpty()) {
            long failedAttempts = adminService.countFailedLoginAttempts(username, sinceDateTime);
            stats.put("username", username);
            stats.put("failedAttempts", failedAttempts);
            stats.put("since", sinceDateTime.toString());
        }
        
        List<LoginLog> allLogs = adminService.getLoginLogsByTimeRange(sinceDateTime, LocalDateTime.now());
        long totalAttempts = allLogs.size();
        long successfulAttempts = allLogs.stream().filter(LoginLog::isSuccess).count();
        long failedAttemptsTotal = totalAttempts - successfulAttempts;
        
        stats.put("totalAttempts", totalAttempts);
        stats.put("successfulAttempts", successfulAttempts);
        stats.put("failedAttemptsTotal", failedAttemptsTotal);
        stats.put("successRate", totalAttempts > 0 ? (double) successfulAttempts / totalAttempts * 100 : 0);
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/login-logs/export")
    @PreAuthorize("hasAuthority('system_admin')")
    public ResponseEntity<List<Map<String, Object>>> exportLoginLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) Boolean success) {
        logger.info("导出登录日志");
        
        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;
        
        if (startTime != null && !startTime.isEmpty()) {
            startDateTime = LocalDateTime.parse(startTime + " 00:00:00", 
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        if (endTime != null && !endTime.isEmpty()) {
            endDateTime = LocalDateTime.parse(endTime + " 23:59:59", 
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        
        List<LoginLog> logs = adminService.searchLoginLogs(username, startDateTime, endDateTime, success);
        return ResponseEntity.ok(adminDTOConverter.convertLoginLogToMapList(logs));
    }

    // ==================== 仪表盘统计 ====================

    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        logger.info("获取仪表盘统计");
        Map<String, Object> stats = adminService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

    // ==================== 用户详情管理 ====================

    @GetMapping("/users-detail")
    public ResponseEntity<List<Map<String, Object>>> getAllUsersDetail() {
        logger.info("获取所有用户详细信息");
        List<Map<String, Object>> users = adminService.getAllUsersDetail();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users-detail/{id}")
    public ResponseEntity<Map<String, Object>> getUserDetail(@PathVariable Long id) {
        logger.info("获取用户详细信息: {}", id);
        Map<String, Object> userDetail = adminService.getUserDetail(id);
        return ResponseEntity.ok(userDetail);
    }

    @PutMapping("/users-detail/{id}")
    public ResponseEntity<Map<String, Object>> updateUserDetail(@PathVariable Long id, @RequestBody Map<String, Object> userData) {
        logger.info("更新用户详细信息: {}", id);
        Map<String, Object> result = adminService.updateUser(id, userData);
        return ResponseEntity.ok(result);
    }

    // ==================== 角色管理 ====================

    @PostMapping("/roles")
    public ResponseEntity<Role> createRole(@RequestBody Role role) {
        logger.info("创建角色: {}", role.getName());
        Role createdRole = adminService.createRole(role);
        return ResponseEntity.ok(createdRole);
    }

    @PutMapping("/roles/{id}")
    public ResponseEntity<Role> updateRole(@PathVariable Long id, @RequestBody Role roleData) {
        logger.info("更新角色: {}", id);
        Role updatedRole = adminService.updateRole(id, roleData);
        return ResponseEntity.ok(updatedRole);
    }

    @DeleteMapping("/roles/{id}")
    public ResponseEntity<Map<String, String>> deleteRole(@PathVariable Long id) {
        logger.info("删除角色: {}", id);
        adminService.deleteRole(id);
        return ResponseEntity.ok(Map.of("message", "角色删除成功"));
    }

    @PutMapping("/users/{userId}/assign-role")
    public ResponseEntity<Map<String, String>> assignRole(@PathVariable Long userId, @RequestBody Map<String, Long> roleData) {
        logger.info("分配角色: {}", userId);
        adminService.assignRole(userId, roleData.get("roleId"));
        return ResponseEntity.ok(Map.of("message", "角色分配成功"));
    }

    // ==================== 订单详情管理 ====================

    @GetMapping("/orders-detail")
    public ResponseEntity<List<Map<String, Object>>> getAllOrdersDetail() {
        logger.info("获取所有订单详情");
        List<Map<String, Object>> orders = adminService.getAllOrdersDetail();
        return ResponseEntity.ok(orders);
    }

    // ==================== 反馈管理 ====================

    @GetMapping("/feedbacks")
    public ResponseEntity<List<Map<String, Object>>> getAllFeedbacks() {
        logger.info("获取所有反馈");
        List<Map<String, Object>> feedbacks = adminService.getAllFeedbacks();
        return ResponseEntity.ok(feedbacks);
    }

    @PutMapping("/feedbacks/{id}/status")
    public ResponseEntity<Map<String, String>> updateFeedbackStatus(@PathVariable Long id, @RequestBody Map<String, String> statusData) {
        logger.info("更新反馈状态: {}", id);
        adminService.updateFeedbackStatus(id, statusData.get("status"));
        return ResponseEntity.ok(Map.of("message", "反馈状态更新成功"));
    }

    // ==================== 评价管理 ====================

    @GetMapping("/evaluations")
    public ResponseEntity<List<Map<String, Object>>> getAllEvaluations() {
        logger.info("获取所有评价");
        List<Map<String, Object>> evaluations = adminService.getAllEvaluations();
        return ResponseEntity.ok(evaluations);
    }

    // ==================== 系统管理 ====================

    @GetMapping("/system/health")
    public ResponseEntity<Map<String, Object>> getSystemHealth() {
        logger.info("获取系统健康状态");
        Map<String, Object> health = adminService.getSystemHealth();
        return ResponseEntity.ok(health);
    }

    @GetMapping("/system/info")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        logger.info("获取系统信息");
        Map<String, Object> info = adminService.getSystemInfo();
        return ResponseEntity.ok(info);
    }
}
