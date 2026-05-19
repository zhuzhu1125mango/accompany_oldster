package com.example.backend.service.impl;

import com.example.backend.dto.AdminDTOConverter;
import com.example.backend.entity.*;
import com.example.backend.exception.BusinessException;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.*;
import com.example.backend.service.AdminService;
import com.example.backend.service.NotificationService;
import com.example.backend.service.PointsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final OrderRepository orderRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final LoginLogRepository loginLogRepository;
    private final RoleRepository roleRepository;
    private final NotificationService notificationService;
    private final FeedbackRepository feedbackRepository;
    private final EvaluationRepository evaluationRepository;
    private final PointsService pointsService;
    private final AdminDTOConverter adminDTOConverter;

    private static final Set<Integer> VALID_USER_STATUSES = Set.of(0, 1);
    private static final Set<Integer> VALID_SERVICE_STATUSES = Set.of(0, 1);

    // 合法的订单状态转换规则
    private static final Map<Long, Set<Long>> VALID_STATUS_TRANSITIONS = Map.of(
        1L, Set.of(2L, 5L),          // 待确认 -> 待服务、已取消
        2L, Set.of(3L, 5L),          // 待服务 -> 服务中、已取消
        3L, Set.of(4L),              // 服务中 -> 已完成
        4L, Set.of(),                // 已完成 -> 无转换
        5L, Set.of()                 // 已取消 -> 无转换
    );

    @Autowired
    public AdminServiceImpl(UserRepository userRepository, ServiceRepository serviceRepository, 
                            ServiceTypeRepository serviceTypeRepository,
                            OrderRepository orderRepository, OrderStatusRepository orderStatusRepository,
                            LoginLogRepository loginLogRepository, RoleRepository roleRepository,
                            NotificationService notificationService,
                            FeedbackRepository feedbackRepository,
                            EvaluationRepository evaluationRepository,
                            PointsService pointsService,
                            AdminDTOConverter adminDTOConverter) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.serviceTypeRepository = serviceTypeRepository;
        this.orderRepository = orderRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.loginLogRepository = loginLogRepository;
        this.roleRepository = roleRepository;
        this.notificationService = notificationService;
        this.feedbackRepository = feedbackRepository;
        this.evaluationRepository = evaluationRepository;
        this.pointsService = pointsService;
        this.adminDTOConverter = adminDTOConverter;
    }

    @Override
    public List<User> getAllUsers() {
        logger.info("获取所有用户");
        return userRepository.findAll();
    }

    @Override
    public User updateUser(Long userId, User userData) {
        logger.info("更新用户信息: 用户ID {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        
        if (userData.getUsername() != null) {
            user.setUsername(userData.getUsername());
        }
        if (userData.getEmail() != null) {
            user.setEmail(userData.getEmail());
        }
        if (userData.getPhone() != null) {
            user.setPhone(userData.getPhone());
        }
        
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Long userId) {
        logger.info("删除用户: 用户ID {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        
        userRepository.delete(user);
    }

    @Override
    public User updateUserStatus(Long userId, Integer status) {
        logger.info("更新用户状态: 用户ID {}, 状态 {}", userId, status);
        
        if (!VALID_USER_STATUSES.contains(status)) {
            throw new BusinessException("无效的用户状态值");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        user.setStatus(status);
        return userRepository.save(user);
    }

    @Override
    public User updateUserRole(Long userId, Long roleId) {
        logger.info("更新用户角色: 用户ID {}, 角色ID {}", userId, roleId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在"));
        
        user.getRoles().clear();
        user.getRoles().add(role);
        return userRepository.save(user);
    }

    @Override
    public List<Role> getAllRoles() {
        logger.info("获取所有角色");
        return roleRepository.findAll();
    }

    @Override
    public List<ServiceEntity> getAllServices() {
        logger.info("获取所有服务");
        return serviceRepository.findAllWithDetails();
    }

    @Override
    public ServiceEntity getServiceById(Long serviceId) {
        logger.info("获取服务详情: 服务ID {}", serviceId);
        return serviceRepository.findByIdWithDetails(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("服务不存在"));
    }

    @Override
    public ServiceEntity createService(ServiceEntity service, Long serviceTypeId, Long companionId) {
        logger.info("创建服务: {}", service.getName());
        
        ServiceType serviceType = serviceTypeRepository.findById(serviceTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("服务类型不存在"));
        
        User companion = userRepository.findById(companionId)
                .orElseThrow(() -> new ResourceNotFoundException("陪诊员不存在"));
        
        service.setServiceType(serviceType);
        service.setCompanion(companion);
        
        return serviceRepository.save(service);
    }

    @Override
    public ServiceEntity updateService(Long serviceId, ServiceEntity serviceData, Long serviceTypeId, Long companionId) {
        logger.info("更新服务信息: 服务ID {}", serviceId);
        
        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("服务不存在"));
        
        if (serviceData.getName() != null) {
            service.setName(serviceData.getName());
        }
        if (serviceData.getDescription() != null) {
            service.setDescription(serviceData.getDescription());
        }
        if (serviceData.getPrice() != null) {
            service.setPrice(serviceData.getPrice());
        }
        if (serviceData.getDuration() != null) {
            service.setDuration(serviceData.getDuration());
        }
        if (serviceTypeId != null) {
            ServiceType serviceType = serviceTypeRepository.findById(serviceTypeId)
                    .orElseThrow(() -> new ResourceNotFoundException("服务类型不存在"));
            service.setServiceType(serviceType);
        }
        if (companionId != null) {
            User companion = userRepository.findById(companionId)
                    .orElseThrow(() -> new ResourceNotFoundException("陪诊员不存在"));
            service.setCompanion(companion);
        }
        
        return serviceRepository.save(service);
    }

    @Override
    public void deleteService(Long serviceId) {
        logger.info("删除服务: 服务ID {}", serviceId);
        
        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("服务不存在"));
        
        if (service.getOrders() != null && !service.getOrders().isEmpty()) {
            throw new BusinessException("该服务已有订单关联，无法删除");
        }
        
        serviceRepository.delete(service);
    }

    @Override
    public ServiceEntity updateServiceStatus(Long serviceId, Integer status) {
        logger.info("更新服务状态: 服务ID {}, 状态 {}", serviceId, status);
        
        if (!VALID_SERVICE_STATUSES.contains(status)) {
            throw new BusinessException("无效的服务状态值");
        }
        
        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("服务不存在"));
        service.setStatus(status);
        return serviceRepository.save(service);
    }

    @Override
    public List<ServiceEntity> getServicesByServiceType(Long serviceTypeId) {
        logger.info("获取服务类型下的服务: {}", serviceTypeId);
        return serviceRepository.findByServiceTypeIdWithDetails(serviceTypeId);
    }

    @Override
    public List<ServiceEntity> getServicesByCompanion(Long companionId) {
        logger.info("获取陪诊员的服务: {}", companionId);
        return serviceRepository.findByCompanionIdWithDetails(companionId);
    }

    @Override
    public List<ServiceEntity> getServicesByStatus(Integer status) {
        logger.info("获取指定状态的服务: {}", status);
        return serviceRepository.findByStatus(status);
    }

    @Override
    public List<ServiceEntity> searchServices(String keyword) {
        logger.info("搜索服务: {}", keyword);
        List<ServiceEntity> allServices = serviceRepository.findAllWithDetails();
        if (keyword == null || keyword.trim().isEmpty()) {
            return allServices;
        }
        String lowerKeyword = keyword.toLowerCase();
        return allServices.stream()
                .filter(s -> (s.getName() != null && s.getName().toLowerCase().contains(lowerKeyword))
                        || (s.getDescription() != null && s.getDescription().toLowerCase().contains(lowerKeyword))
                        || (s.getServiceType() != null && s.getServiceType().getName().toLowerCase().contains(lowerKeyword)))
                .collect(Collectors.toList());
    }

    @Override
    public List<ServiceType> getAllServiceTypes() {
        logger.info("获取所有服务类型");
        return serviceTypeRepository.findAll();
    }

    @Override
    public ServiceType createServiceType(ServiceType serviceType) {
        logger.info("创建服务类型: {}", serviceType.getName());
        return serviceTypeRepository.save(serviceType);
    }

    @Override
    public ServiceType updateServiceType(Long serviceTypeId, ServiceType serviceTypeData) {
        logger.info("更新服务类型: {}", serviceTypeId);
        
        ServiceType serviceType = serviceTypeRepository.findById(serviceTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("服务类型不存在"));
        
        if (serviceTypeData.getName() != null) {
            serviceType.setName(serviceTypeData.getName());
        }
        if (serviceTypeData.getDescription() != null) {
            serviceType.setDescription(serviceTypeData.getDescription());
        }
        
        return serviceTypeRepository.save(serviceType);
    }

    @Override
    public void deleteServiceType(Long serviceTypeId) {
        logger.info("删除服务类型: {}", serviceTypeId);
        
        ServiceType serviceType = serviceTypeRepository.findById(serviceTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("服务类型不存在"));
        
        if (serviceType.getServices() != null && !serviceType.getServices().isEmpty()) {
            throw new BusinessException("该服务类型已有服务关联，无法删除");
        }
        
        serviceTypeRepository.delete(serviceType);
    }

    @Override
    public List<Order> getAllOrders() {
        logger.info("获取所有订单");
        return orderRepository.findAll();
    }

    @Override
    public Order updateOrderStatus(Long orderId, Long orderStatusId) {
        logger.info("更新订单状态: 订单ID {}, 状态ID {}", orderId, orderStatusId);
        
        Order order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("订单不存在"));
        
        OrderStatus orderStatus = orderStatusRepository.findById(orderStatusId)
                .orElseThrow(() -> new ResourceNotFoundException("订单状态不存在"));
        
        Long currentStatusId = order.getOrderStatus().getId();
        if (!isValidStatusTransition(currentStatusId, orderStatusId)) {
            throw new BusinessException("无效的订单状态转换");
        }
        
        String oldStatusName = order.getOrderStatus().getName();
        order.setOrderStatus(orderStatus);
        updateOrderTimeFields(order, orderStatus.getName());

        Order savedOrder = orderRepository.save(order);
        
        if ("已完成".equals(orderStatus.getName()) && !"已完成".equals(oldStatusName)) {
            if (savedOrder.getCompanion() != null) {
                pointsService.addPointsFromOrder(savedOrder);
            }
        }
        
        notifyOrderParticipants(savedOrder, orderStatus.getName());
        return savedOrder;
    }

    @Override
    public List<LoginLog> getAllLoginLogs() {
        logger.info("获取登录日志");
        return loginLogRepository.findAllByOrderByLoginTimeDesc();
    }

    @Override
    public LoginLog getLoginLogById(Long logId) {
        logger.info("获取登录日志详情: {}", logId);
        return loginLogRepository.findById(logId)
                .orElseThrow(() -> new ResourceNotFoundException("登录日志不存在"));
    }

    @Override
    public List<LoginLog> searchLoginLogs(String username, LocalDateTime startTime, LocalDateTime endTime, Boolean success) {
        logger.info("搜索登录日志 - 用户名: {}, 开始时间: {}, 结束时间: {}, 成功: {}", username, startTime, endTime, success);
        
        List<LoginLog> logs = loginLogRepository.findAll();
        
        return logs.stream()
                .filter(log -> {
                    if (username != null && !username.isEmpty() && 
                        !log.getUsername().toLowerCase().contains(username.toLowerCase())) {
                        return false;
                    }
                    if (startTime != null && log.getLoginTime().isBefore(startTime)) {
                        return false;
                    }
                    if (endTime != null && log.getLoginTime().isAfter(endTime)) {
                        return false;
                    }
                    if (success != null && log.isSuccess() != success) {
                        return false;
                    }
                    return true;
                })
                .sorted((l1, l2) -> l2.getLoginTime().compareTo(l1.getLoginTime()))
                .collect(Collectors.toList());
    }

    @Override
    public List<LoginLog> getLoginLogsByUsername(String username) {
        logger.info("获取用户的登录日志: {}", username);
        return loginLogRepository.findByUsernameAndLoginTimeAfter(
                username, 
                LocalDateTime.now().minusMonths(1)
        );
    }

    @Override
    public List<LoginLog> getLoginLogsBySuccess(Boolean success) {
        logger.info("获取登录日志 - 成功状态: {}", success);
        return loginLogRepository.findAll().stream()
                .filter(log -> log.isSuccess() == success)
                .sorted((l1, l2) -> l2.getLoginTime().compareTo(l1.getLoginTime()))
                .collect(Collectors.toList());
    }

    @Override
    public List<LoginLog> getLoginLogsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        logger.info("获取时间范围内的登录日志: {} - {}", startTime, endTime);
        return loginLogRepository.findAll().stream()
                .filter(log -> {
                    boolean afterStart = startTime == null || !log.getLoginTime().isBefore(startTime);
                    boolean beforeEnd = endTime == null || !log.getLoginTime().isAfter(endTime);
                    return afterStart && beforeEnd;
                })
                .sorted((l1, l2) -> l2.getLoginTime().compareTo(l1.getLoginTime()))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteLoginLog(Long logId) {
        logger.info("删除登录日志: {}", logId);
        
        if (!loginLogRepository.existsById(logId)) {
            throw new ResourceNotFoundException("登录日志不存在");
        }
        
        loginLogRepository.deleteById(logId);
    }

    @Override
    public void deleteLoginLogs(List<Long> logIds) {
        logger.info("批量删除登录日志: {} 条", logIds.size());
        
        for (Long logId : logIds) {
            if (!loginLogRepository.existsById(logId)) {
                throw new ResourceNotFoundException("登录日志不存在: " + logId);
            }
        }
        
        loginLogRepository.deleteAllById(logIds);
    }

    @Override
    public long countLoginLogsByUsername(String username) {
        logger.info("统计用户的登录次数: {}", username);
        return loginLogRepository.countByUsernameAndSuccessFalseAndLoginTimeAfter(
                username,
                LocalDateTime.now().minusMonths(1)
        );
    }

    @Override
    public long countFailedLoginAttempts(String username, LocalDateTime since) {
        logger.info("统计用户失败登录次数: {} 从 {}", username, since);
        return loginLogRepository.countByUsernameAndSuccessFalseAndLoginTimeAfter(username, since);
    }

    // ==================== 从SystemAdminServiceImpl合并的新方法 ====================

    @Override
    public Map<String, Object> getDashboardStats() {
        logger.info("获取仪表盘统计数据");

        Map<String, Object> stats = new HashMap<>();

        Long totalUsers = userRepository.countTotalUsers();
        Long totalOrders = orderRepository.countTotalOrders();
        Double totalRevenue = orderRepository.sumCompletedOrderAmount();
        Double avgRating = evaluationRepository.getAverageRating();

        Long pendingOrders = orderRepository.countByOrderStatusId(1L);
        Long inProgressOrders = orderRepository.countByOrderStatusId(2L);
        Long completedOrders = orderRepository.countByOrderStatusId(4L);

        Long pendingFeedbacks = feedbackRepository.countByStatus(0);

        Long totalServices = serviceRepository.count();
        Long totalServiceTypes = serviceTypeRepository.count();

        stats.put("totalUsers", totalUsers != null ? totalUsers : 0);
        stats.put("totalOrders", totalOrders != null ? totalOrders : 0);
        stats.put("totalRevenue", totalRevenue != null ? totalRevenue : 0.0);
        stats.put("avgRating", avgRating != null ? avgRating : 0.0);
        stats.put("pendingOrders", pendingOrders != null ? pendingOrders : 0);
        stats.put("inProgressOrders", inProgressOrders != null ? inProgressOrders : 0);
        stats.put("completedOrders", completedOrders != null ? completedOrders : 0);
        stats.put("pendingFeedbacks", pendingFeedbacks);
        stats.put("totalServices", totalServices);
        stats.put("totalServiceTypes", totalServiceTypes);

        Map<String, Long> roleDistribution = new HashMap<>();
        List<Object[]> roleStats = userRepository.countUsersByRole();
        for (Object[] stat : roleStats) {
            String roleName = stat[0].toString();
            Long count = (Long) stat[1];
            roleDistribution.put(roleName, count);
        }
        stats.put("roleDistribution", roleDistribution);

        return stats;
    }

    @Override
    public List<Map<String, Object>> getAllUsersDetail() {
        logger.info("获取所有用户详细信息");
        List<User> users = userRepository.findAllWithRoles();
        return adminDTOConverter.convertUserToDetailList(users);
    }

    @Override
    public Map<String, Object> getUserDetail(Long userId) {
        logger.info("获取用户详细信息: {}", userId);
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        return adminDTOConverter.convertUserToDetail(user);
    }

    @Override
    public Map<String, Object> updateUser(Long userId, Map<String, Object> userData) {
        logger.info("更新用户信息: {}", userId);

        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (userData.containsKey("name")) {
            user.setName((String) userData.get("name"));
        }
        if (userData.containsKey("phone")) {
            user.setPhone((String) userData.get("phone"));
        }
        if (userData.containsKey("email")) {
            user.setEmail((String) userData.get("email"));
        }
        if (userData.containsKey("address")) {
            user.setAddress((String) userData.get("address"));
        }
        if (userData.containsKey("age")) {
            user.setAge((Integer) userData.get("age"));
        }
        if (userData.containsKey("gender")) {
            user.setGender((String) userData.get("gender"));
        }

        User savedUser = userRepository.save(user);
        return adminDTOConverter.convertUserToDetail(savedUser);
    }

    @Override
    public Role createRole(Role role) {
        logger.info("创建角色: {}", role.getName());

        if (roleRepository.findByName(role.getName()) != null) {
            throw new BusinessException("角色名称已存在");
        }

        return roleRepository.save(role);
    }

    @Override
    public Role updateRole(Long roleId, Role roleData) {
        logger.info("更新角色: {}", roleId);

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在"));

        if (roleData.getName() != null) {
            Role existingRole = roleRepository.findByName(roleData.getName());
            if (existingRole != null && !existingRole.getId().equals(roleId)) {
                throw new BusinessException("角色名称已存在");
            }
            role.setName(roleData.getName());
        }
        if (roleData.getDescription() != null) {
            role.setDescription(roleData.getDescription());
        }

        return roleRepository.save(role);
    }

    @Override
    public void deleteRole(Long roleId) {
        logger.info("删除角色: {}", roleId);

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在"));

        if (role.getName().equals("system_admin") || role.getName().equals("elderly_user")
                || role.getName().equals("companion") || role.getName().equals("community_admin")) {
            throw new BusinessException("不能删除系统内置角色");
        }

        if (!role.getUsers().isEmpty()) {
            throw new BusinessException("该角色已有用户关联，无法删除");
        }

        roleRepository.delete(role);
    }

    @Override
    public void assignRole(Long userId, Long roleId) {
        logger.info("分配角色: 用户 {} -> 角色 {}", userId, roleId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("角色不存在"));

        user.getRoles().clear();
        user.getRoles().add(role);
        userRepository.save(user);
    }

    @Override
    public ServiceEntity createService(ServiceEntity service) {
        logger.info("创建服务: {}", service.getName());
        return serviceRepository.save(service);
    }

    @Override
    public ServiceEntity updateService(Long serviceId, ServiceEntity serviceData) {
        logger.info("更新服务: {}", serviceId);

        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("服务不存在"));

        if (serviceData.getName() != null) {
            service.setName(serviceData.getName());
        }
        if (serviceData.getDescription() != null) {
            service.setDescription(serviceData.getDescription());
        }
        if (serviceData.getPrice() != null) {
            service.setPrice(serviceData.getPrice());
        }

        return serviceRepository.save(service);
    }

    @Override
    public List<Map<String, Object>> getAllOrdersDetail() {
        logger.info("获取所有订单详情");
        List<Order> orders = orderRepository.findAllWithDetails();
        return adminDTOConverter.convertOrderToDetailList(orders);
    }

    @Override
    public List<Map<String, Object>> getLoginLogs(String username, String startDate, String endDate) {
        logger.info("获取登录日志");

        List<LoginLog> logs;
        if (username != null && !username.isEmpty()) {
            LocalDateTime startTime = startDate != null ? LocalDateTime.parse(startDate + " 00:00:00", DATE_FORMATTER) : LocalDateTime.now().minusMonths(1);
            logs = loginLogRepository.findByUsernameAndLoginTimeAfter(username, startTime);
        } else {
            logs = loginLogRepository.findAllByOrderByLoginTimeDesc();
        }

        return adminDTOConverter.convertLoginLogToMapList(logs);
    }

    @Override
    public List<Map<String, Object>> getAllFeedbacks() {
        logger.info("获取所有反馈");
        List<Feedback> feedbacks = feedbackRepository.findAll();
        return adminDTOConverter.convertFeedbackToDetailList(feedbacks);
    }

    @Override
    public void updateFeedbackStatus(Long feedbackId, String status) {
        logger.info("更新反馈状态: {} -> {}", feedbackId, status);

        Feedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException("反馈不存在"));

        try {
            feedback.setStatus(Integer.parseInt(status));
        } catch (NumberFormatException e) {
            throw new BusinessException("无效的状态值");
        }

        feedbackRepository.save(feedback);
    }

    @Override
    public List<Map<String, Object>> getAllEvaluations() {
        logger.info("获取所有评价");
        List<Evaluation> evaluations = evaluationRepository.findAll();
        return adminDTOConverter.convertEvaluationToDetailList(evaluations);
    }

    @Override
    public Map<String, Object> getSystemHealth() {
        logger.info("获取系统健康状态");

        Map<String, Object> health = new HashMap<>();

        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now().format(DATE_FORMATTER));

        Map<String, Object> components = new HashMap<>();

        Map<String, Object> database = new HashMap<>();
        database.put("status", "UP");
        try {
            long userCount = userRepository.count();
            long orderCount = orderRepository.count();
            database.put("userCount", userCount);
            database.put("orderCount", orderCount);
        } catch (Exception e) {
            database.put("status", "DOWN");
            database.put("error", e.getMessage());
            health.put("status", "DOWN");
        }
        components.put("database", database);

        Map<String, Object> memory = new HashMap<>();
        Runtime runtime = Runtime.getRuntime();
        memory.put("totalMemory", runtime.totalMemory());
        memory.put("freeMemory", runtime.freeMemory());
        memory.put("usedMemory", runtime.totalMemory() - runtime.freeMemory());
        memory.put("maxMemory", runtime.maxMemory());
        components.put("memory", memory);

        health.put("components", components);

        return health;
    }

    @Override
    public Map<String, Object> getSystemInfo() {
        logger.info("获取系统信息");

        Map<String, Object> info = new HashMap<>();

        info.put("applicationName", "社区老人陪诊系统");
        info.put("version", "1.0.0");
        info.put("description", "为老年人提供专业的陪诊服务的社区互助平台");
        info.put("timestamp", LocalDateTime.now().format(DATE_FORMATTER));

        Map<String, Object> runtimeInfo = new HashMap<>();
        runtimeInfo.put("javaVersion", System.getProperty("java.version"));
        runtimeInfo.put("osName", System.getProperty("os.name"));
        runtimeInfo.put("osArch", System.getProperty("os.arch"));
        runtimeInfo.put("osVersion", System.getProperty("os.version"));
        runtimeInfo.put("availableProcessors", Runtime.getRuntime().availableProcessors());
        info.put("runtime", runtimeInfo);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalOrders", orderRepository.count());
        stats.put("totalServices", serviceRepository.count());
        stats.put("totalServiceTypes", serviceTypeRepository.count());
        stats.put("totalLoginLogs", loginLogRepository.count());
        info.put("statistics", stats);

        return info;
    }

    private boolean isValidStatusTransition(Long currentStatusId, Long newStatusId) {
        if (currentStatusId.equals(newStatusId)) {
            return true; // 相同状态允许
        }
        Set<Long> allowedStatuses = VALID_STATUS_TRANSITIONS.getOrDefault(currentStatusId, Set.of());
        return allowedStatuses.contains(newStatusId);
    }

    private void updateOrderTimeFields(Order order, String statusName) {
        switch (statusName) {
            case "待服务":
                order.setPaymentTime(java.time.LocalDateTime.now());
                break;
            case "服务中":
                order.setActualServiceTime(java.time.LocalDateTime.now());
                break;
            case "已完成":
                order.setCompletionTime(java.time.LocalDateTime.now());
                break;
            case "已取消":
                order.setCancelTime(java.time.LocalDateTime.now());
                break;
        }
    }

    private void notifyOrderParticipants(Order order, String statusName) {
        notificationService.createOrderNotification(
                order.getUser(),
                "elderly_user",
                statusName,
                order.getId(),
                order.getOrderNo()
        );

        if (order.getCompanion() != null) {
            notificationService.createOrderNotification(
                    order.getCompanion(),
                    "companion",
                    statusName,
                    order.getId(),
                    order.getOrderNo()
            );
        }
    }
}
