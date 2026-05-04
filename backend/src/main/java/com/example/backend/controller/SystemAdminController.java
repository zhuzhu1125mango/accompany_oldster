package com.example.backend.controller;

import com.example.backend.entity.*;
import com.example.backend.repository.*;
import com.example.backend.service.SystemAdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system-admin")
@PreAuthorize("hasRole('system_admin')")
public class SystemAdminController {

    private static final Logger logger = LoggerFactory.getLogger(SystemAdminController.class);

    private final SystemAdminService systemAdminService;
    private final RoleRepository roleRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final ServiceRepository serviceRepository;

    @Autowired
    public SystemAdminController(SystemAdminService systemAdminService,
                                  RoleRepository roleRepository,
                                  ServiceTypeRepository serviceTypeRepository,
                                  ServiceRepository serviceRepository) {
        this.systemAdminService = systemAdminService;
        this.roleRepository = roleRepository;
        this.serviceTypeRepository = serviceTypeRepository;
        this.serviceRepository = serviceRepository;
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        logger.info("获取系统管理仪表盘统计");
        Map<String, Object> stats = systemAdminService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsersDetail() {
        logger.info("获取所有用户详细信息");
        List<Map<String, Object>> users = systemAdminService.getAllUsersDetail();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> getUserDetail(@PathVariable Long id) {
        logger.info("获取用户详细信息: {}", id);
        Map<String, Object> userDetail = systemAdminService.getUserDetail(id);
        return ResponseEntity.ok(userDetail);
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> userData) {
        logger.info("更新用户信息: {}", id);
        Map<String, Object> result = systemAdminService.updateUser(id, userData);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        logger.info("删除用户: {}", id);
        systemAdminService.deleteUser(id);
        return ResponseEntity.ok(Map.of("message", "用户删除成功"));
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<Map<String, String>> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Object> statusData) {
        logger.info("更新用户状态: {}", id);
        Integer status = (Integer) statusData.get("status");
        systemAdminService.updateUserStatus(id, status);
        return ResponseEntity.ok(Map.of("message", "用户状态更新成功"));
    }

    @GetMapping("/roles")
    public ResponseEntity<List<Role>> getAllRoles() {
        logger.info("获取所有角色");
        return ResponseEntity.ok(roleRepository.findAll());
    }

    @PostMapping("/roles")
    public ResponseEntity<Role> createRole(@RequestBody Role role) {
        logger.info("创建新角色: {}", role.getName());
        Role createdRole = systemAdminService.createRole(role);
        return ResponseEntity.ok(createdRole);
    }

    @PutMapping("/roles/{id}")
    public ResponseEntity<Role> updateRole(@PathVariable Long id, @RequestBody Role roleData) {
        logger.info("更新角色: {}", id);
        Role updatedRole = systemAdminService.updateRole(id, roleData);
        return ResponseEntity.ok(updatedRole);
    }

    @DeleteMapping("/roles/{id}")
    public ResponseEntity<Map<String, String>> deleteRole(@PathVariable Long id) {
        logger.info("删除角色: {}", id);
        systemAdminService.deleteRole(id);
        return ResponseEntity.ok(Map.of("message", "角色删除成功"));
    }

    @PutMapping("/users/{userId}/role")
    public ResponseEntity<Map<String, String>> assignRole(@PathVariable Long userId, @RequestBody Map<String, Long> roleData) {
        logger.info("分配角色给用户: {}", userId);
        systemAdminService.assignRole(userId, roleData.get("roleId"));
        return ResponseEntity.ok(Map.of("message", "角色分配成功"));
    }

    @GetMapping("/service-types")
    public ResponseEntity<List<ServiceType>> getAllServiceTypes() {
        logger.info("获取所有服务类型");
        return ResponseEntity.ok(serviceTypeRepository.findAll());
    }

    @PostMapping("/service-types")
    public ResponseEntity<ServiceType> createServiceType(@RequestBody ServiceType serviceType) {
        logger.info("创建服务类型: {}", serviceType.getName());
        ServiceType created = systemAdminService.createServiceType(serviceType);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/service-types/{id}")
    public ResponseEntity<ServiceType> updateServiceType(@PathVariable Long id, @RequestBody ServiceType serviceTypeData) {
        logger.info("更新服务类型: {}", id);
        ServiceType updated = systemAdminService.updateServiceType(id, serviceTypeData);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/service-types/{id}")
    public ResponseEntity<Map<String, String>> deleteServiceType(@PathVariable Long id) {
        logger.info("删除服务类型: {}", id);
        systemAdminService.deleteServiceType(id);
        return ResponseEntity.ok(Map.of("message", "服务类型删除成功"));
    }

    @GetMapping("/services")
    public ResponseEntity<List<ServiceEntity>> getAllServices() {
        logger.info("获取所有服务");
        return ResponseEntity.ok(serviceRepository.findAll());
    }

    @PostMapping("/services")
    public ResponseEntity<ServiceEntity> createService(@RequestBody ServiceEntity service) {
        logger.info("创建服务: {}", service.getName());
        ServiceEntity created = systemAdminService.createService(service);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/services/{id}")
    public ResponseEntity<ServiceEntity> updateService(@PathVariable Long id, @RequestBody ServiceEntity serviceData) {
        logger.info("更新服务: {}", id);
        ServiceEntity updated = systemAdminService.updateService(id, serviceData);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/services/{id}")
    public ResponseEntity<Map<String, String>> deleteService(@PathVariable Long id) {
        logger.info("删除服务: {}", id);
        systemAdminService.deleteService(id);
        return ResponseEntity.ok(Map.of("message", "服务删除成功"));
    }

    @PutMapping("/services/{id}/status")
    public ResponseEntity<Map<String, String>> updateServiceStatus(@PathVariable Long id, @RequestBody Map<String, Integer> statusData) {
        logger.info("更新服务状态: {}", id);
        systemAdminService.updateServiceStatus(id, statusData.get("status"));
        return ResponseEntity.ok(Map.of("message", "服务状态更新成功"));
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Map<String, Object>>> getAllOrdersDetail() {
        logger.info("获取所有订单详情");
        List<Map<String, Object>> orders = systemAdminService.getAllOrdersDetail();
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Map<String, String>> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, Long> statusData) {
        logger.info("更新订单状态: {}", id);
        systemAdminService.updateOrderStatus(id, statusData.get("statusId"));
        return ResponseEntity.ok(Map.of("message", "订单状态更新成功"));
    }

    @GetMapping("/login-logs")
    public ResponseEntity<List<Map<String, Object>>> getLoginLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        logger.info("获取登录日志");
        List<Map<String, Object>> logs = systemAdminService.getLoginLogs(username, startDate, endDate);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/feedbacks")
    public ResponseEntity<List<Map<String, Object>>> getAllFeedbacks() {
        logger.info("获取所有反馈");
        List<Map<String, Object>> feedbacks = systemAdminService.getAllFeedbacks();
        return ResponseEntity.ok(feedbacks);
    }

    @PutMapping("/feedbacks/{id}/status")
    public ResponseEntity<Map<String, String>> updateFeedbackStatus(@PathVariable Long id, @RequestBody Map<String, String> statusData) {
        logger.info("更新反馈状态: {}", id);
        systemAdminService.updateFeedbackStatus(id, statusData.get("status"));
        return ResponseEntity.ok(Map.of("message", "反馈状态更新成功"));
    }

    @GetMapping("/evaluations")
    public ResponseEntity<List<Map<String, Object>>> getAllEvaluations() {
        logger.info("获取所有评价");
        List<Map<String, Object>> evaluations = systemAdminService.getAllEvaluations();
        return ResponseEntity.ok(evaluations);
    }

    @GetMapping("/system/health")
    public ResponseEntity<Map<String, Object>> getSystemHealth() {
        logger.info("获取系统健康状态");
        Map<String, Object> health = systemAdminService.getSystemHealth();
        return ResponseEntity.ok(health);
    }

    @GetMapping("/system/info")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        logger.info("获取系统信息");
        Map<String, Object> info = systemAdminService.getSystemInfo();
        return ResponseEntity.ok(info);
    }
}