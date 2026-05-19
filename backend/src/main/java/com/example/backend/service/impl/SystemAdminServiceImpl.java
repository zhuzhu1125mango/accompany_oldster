package com.example.backend.service.impl;

import com.example.backend.entity.*;
import com.example.backend.exception.BusinessException;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.*;
import com.example.backend.service.NotificationService;
import com.example.backend.service.PointsService;
import com.example.backend.service.SystemAdminService;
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
public class SystemAdminServiceImpl implements SystemAdminService {

    private static final Logger logger = LoggerFactory.getLogger(SystemAdminServiceImpl.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final ServiceRepository serviceRepository;
    private final OrderRepository orderRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final LoginLogRepository loginLogRepository;
    private final FeedbackRepository feedbackRepository;
    private final EvaluationRepository evaluationRepository;
    private final PointsService pointsService;
    private final NotificationService notificationService;

    private static final Set<Integer> VALID_USER_STATUSES = Set.of(0, 1);
    private static final Set<Integer> VALID_SERVICE_STATUSES = Set.of(0, 1);

    @Autowired
    public SystemAdminServiceImpl(UserRepository userRepository,
                                   RoleRepository roleRepository,
                                   ServiceTypeRepository serviceTypeRepository,
                                   ServiceRepository serviceRepository,
                                   OrderRepository orderRepository,
                                   OrderStatusRepository orderStatusRepository,
                                   LoginLogRepository loginLogRepository,
                                   FeedbackRepository feedbackRepository,
                                   EvaluationRepository evaluationRepository,
                                   PointsService pointsService,
                                   NotificationService notificationService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.serviceTypeRepository = serviceTypeRepository;
        this.serviceRepository = serviceRepository;
        this.orderRepository = orderRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.loginLogRepository = loginLogRepository;
        this.feedbackRepository = feedbackRepository;
        this.evaluationRepository = evaluationRepository;
        this.pointsService = pointsService;
        this.notificationService = notificationService;
    }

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
        return users.stream().map(this::convertUserToDetail).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getUserDetail(Long userId) {
        logger.info("获取用户详细信息: {}", userId);
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        return convertUserToDetail(user);
    }

    private Map<String, Object> convertUserToDetail(User user) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", user.getId());
        detail.put("username", user.getUsername());
        detail.put("name", user.getName());
        detail.put("phone", user.getPhone());
        detail.put("email", user.getEmail());
        detail.put("address", user.getAddress());
        detail.put("age", user.getAge());
        detail.put("gender", user.getGender());
        detail.put("status", user.getStatus());
        detail.put("points", user.getPoints());
        detail.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().format(DATE_FORMATTER) : null);

        List<Map<String, Object>> roles = new ArrayList<>();
        if (user.getRoles() != null) {
            for (Role role : user.getRoles()) {
                Map<String, Object> roleInfo = new HashMap<>();
                roleInfo.put("id", role.getId());
                roleInfo.put("name", role.getName());
                roleInfo.put("description", role.getDescription());
                roles.add(roleInfo);
            }
        }
        detail.put("roles", roles);

        return detail;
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
        return convertUserToDetail(savedUser);
    }

    @Override
    public void deleteUser(Long userId) {
        logger.info("删除用户: {}", userId);
        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (user.getRoles() != null && user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("system_admin"))) {
            throw new BusinessException("不能删除系统管理员账户");
        }

        userRepository.delete(user);
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        logger.info("更新用户状态: {} -> {}", userId, status);

        if (!VALID_USER_STATUSES.contains(status)) {
            throw new BusinessException("无效的用户状态值");
        }

        User user = userRepository.findByIdWithRoles(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (user.getRoles() != null && user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("system_admin")) && status == 0) {
            throw new BusinessException("不能禁用系统管理员账户");
        }

        user.setStatus(status);
        userRepository.save(user);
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

        if (!serviceType.getServices().isEmpty()) {
            throw new BusinessException("该服务类型已有服务关联，无法删除");
        }

        serviceTypeRepository.delete(serviceType);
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
    public void deleteService(Long serviceId) {
        logger.info("删除服务: {}", serviceId);

        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("服务不存在"));

        serviceRepository.delete(service);
    }

    @Override
    public void updateServiceStatus(Long serviceId, Integer status) {
        logger.info("更新服务状态: {} -> {}", serviceId, status);

        if (!VALID_SERVICE_STATUSES.contains(status)) {
            throw new BusinessException("无效的服务状态值");
        }

        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("服务不存在"));

        service.setStatus(status);
        serviceRepository.save(service);
    }

    @Override
    public List<Map<String, Object>> getAllOrdersDetail() {
        logger.info("获取所有订单详情");
        List<Order> orders = orderRepository.findAllWithDetails();
        return orders.stream().map(this::convertOrderToDetail).collect(Collectors.toList());
    }

    private Map<String, Object> convertOrderToDetail(Order order) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", order.getId());
        detail.put("orderNo", order.getOrderNo());
        detail.put("amount", order.getAmount());
        detail.put("appointmentTime", order.getAppointmentTime() != null ? order.getAppointmentTime().format(DATE_FORMATTER) : null);
        detail.put("actualServiceTime", order.getActualServiceTime() != null ? order.getActualServiceTime().format(DATE_FORMATTER) : null);
        detail.put("paymentTime", order.getPaymentTime() != null ? order.getPaymentTime().format(DATE_FORMATTER) : null);
        detail.put("completionTime", order.getCompletionTime() != null ? order.getCompletionTime().format(DATE_FORMATTER) : null);
        detail.put("cancelTime", order.getCancelTime() != null ? order.getCancelTime().format(DATE_FORMATTER) : null);
        detail.put("cancelReason", order.getCancelReason());
        detail.put("notes", order.getNotes());
        detail.put("createdAt", order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_FORMATTER) : null);

        if (order.getUser() != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", order.getUser().getId());
            userInfo.put("username", order.getUser().getUsername());
            userInfo.put("name", order.getUser().getName());
            userInfo.put("phone", order.getUser().getPhone());
            detail.put("user", userInfo);
        }

        if (order.getCompanion() != null) {
            Map<String, Object> companionInfo = new HashMap<>();
            companionInfo.put("id", order.getCompanion().getId());
            companionInfo.put("username", order.getCompanion().getUsername());
            companionInfo.put("name", order.getCompanion().getName());
            companionInfo.put("phone", order.getCompanion().getPhone());
            detail.put("companion", companionInfo);
        }

        if (order.getService() != null) {
            Map<String, Object> serviceInfo = new HashMap<>();
            serviceInfo.put("id", order.getService().getId());
            serviceInfo.put("name", order.getService().getName());
            serviceInfo.put("price", order.getService().getPrice());
            if (order.getService().getServiceType() != null) {
                serviceInfo.put("serviceType", order.getService().getServiceType().getName());
            }
            detail.put("service", serviceInfo);
        }

        if (order.getOrderStatus() != null) {
            Map<String, Object> statusInfo = new HashMap<>();
            statusInfo.put("id", order.getOrderStatus().getId());
            statusInfo.put("name", order.getOrderStatus().getName());
            detail.put("orderStatus", statusInfo);
        }

        return detail;
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long orderId, Long orderStatusId) {
        logger.info("更新订单状态: {} -> {}", orderId, orderStatusId);

        Order order = orderRepository.findByIdWithDetails(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("订单不存在"));

        OrderStatus orderStatus = orderStatusRepository.findById(orderStatusId)
                .orElseThrow(() -> new ResourceNotFoundException("订单状态不存在"));

        String oldStatusName = order.getOrderStatus().getName();
        order.setOrderStatus(orderStatus);
        updateOrderTimeFields(order, orderStatus.getName());
        Order savedOrder = orderRepository.save(order);
        notifyOrderParticipants(savedOrder, orderStatus.getName());

        if ("已完成".equals(orderStatus.getName()) && !"已完成".equals(oldStatusName)) {
            if (savedOrder.getCompanion() != null) {
                pointsService.addPointsFromOrder(savedOrder);
            }
        }
    }

    private void updateOrderTimeFields(Order order, String statusName) {
        switch (statusName) {
            case "待服务":
                order.setPaymentTime(LocalDateTime.now());
                break;
            case "服务中":
                order.setActualServiceTime(LocalDateTime.now());
                break;
            case "已完成":
                order.setCompletionTime(LocalDateTime.now());
                break;
            case "已取消":
                order.setCancelTime(LocalDateTime.now());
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

    @Override
    public List<Map<String, Object>> getLoginLogs(String username, String startDate, String endDate) {
        logger.info("获取登录日志");

        List<LoginLog> logs;
        if (username != null && !username.isEmpty()) {
            logs = loginLogRepository.findByUsernameAndLoginTimeAfter(username,
                    startDate != null ? LocalDateTime.parse(startDate + " 00:00:00", DATE_FORMATTER) : LocalDateTime.now().minusMonths(1));
        } else {
            logs = loginLogRepository.findAllByOrderByLoginTimeDesc();
        }

        return logs.stream().map(log -> {
            Map<String, Object> logDetail = new HashMap<>();
            logDetail.put("id", log.getId());
            logDetail.put("username", log.getUsername());
            logDetail.put("ipAddress", log.getIpAddress());
            logDetail.put("userAgent", log.getUserAgent());
            logDetail.put("loginTime", log.getLoginTime() != null ? log.getLoginTime().format(DATE_FORMATTER) : null);
            logDetail.put("success", log.isSuccess());
            logDetail.put("errorMessage", log.getErrorMessage());
            if (log.getUser() != null) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", log.getUser().getId());
                userInfo.put("username", log.getUser().getUsername());
                userInfo.put("name", log.getUser().getName());
                logDetail.put("user", userInfo);
            }
            return logDetail;
        }).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getAllFeedbacks() {
        logger.info("获取所有反馈");
        List<Feedback> feedbacks = feedbackRepository.findAll();
        return feedbacks.stream().map(feedback -> {
            Map<String, Object> feedbackDetail = new HashMap<>();
            feedbackDetail.put("id", feedback.getId());
            feedbackDetail.put("type", feedback.getType());
            feedbackDetail.put("content", feedback.getContent());
            feedbackDetail.put("status", feedback.getStatus());
            feedbackDetail.put("reply", feedback.getReply());
            feedbackDetail.put("createdAt", feedback.getCreatedAt() != null ? feedback.getCreatedAt().format(DATE_FORMATTER) : null);
            feedbackDetail.put("updatedAt", feedback.getUpdatedAt() != null ? feedback.getUpdatedAt().format(DATE_FORMATTER) : null);

            if (feedback.getUser() != null) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", feedback.getUser().getId());
                userInfo.put("username", feedback.getUser().getUsername());
                userInfo.put("name", feedback.getUser().getName());
                userInfo.put("phone", feedback.getUser().getPhone());
                feedbackDetail.put("user", userInfo);
            }
            return feedbackDetail;
        }).collect(Collectors.toList());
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
        return evaluations.stream().map(evaluation -> {
            Map<String, Object> evaluationDetail = new HashMap<>();
            evaluationDetail.put("id", evaluation.getId());
            evaluationDetail.put("rating", evaluation.getRating());
            evaluationDetail.put("comment", evaluation.getComment());
            evaluationDetail.put("tags", evaluation.getTags());
            evaluationDetail.put("createdAt", evaluation.getCreatedAt() != null ? evaluation.getCreatedAt().format(DATE_FORMATTER) : null);

            if (evaluation.getUser() != null) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", evaluation.getUser().getId());
                userInfo.put("username", evaluation.getUser().getUsername());
                userInfo.put("name", evaluation.getUser().getName());
                evaluationDetail.put("user", userInfo);
            }

            if (evaluation.getOrder() != null) {
                Map<String, Object> orderInfo = new HashMap<>();
                orderInfo.put("id", evaluation.getOrder().getId());
                orderInfo.put("orderNo", evaluation.getOrder().getOrderNo());
                if (evaluation.getOrder().getService() != null) {
                    orderInfo.put("serviceName", evaluation.getOrder().getService().getName());
                }
                evaluationDetail.put("order", orderInfo);
            }

            return evaluationDetail;
        }).collect(Collectors.toList());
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
}
