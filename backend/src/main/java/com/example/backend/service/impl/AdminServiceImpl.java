package com.example.backend.service.impl;

import com.example.backend.entity.LoginLog;
import com.example.backend.entity.Order;
import com.example.backend.entity.OrderStatus;
import com.example.backend.entity.Role;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.User;
import com.example.backend.exception.BusinessException;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.LoginLogRepository;
import com.example.backend.repository.OrderRepository;
import com.example.backend.repository.OrderStatusRepository;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.AdminService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminServiceImpl.class);

    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;
    private final OrderRepository orderRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final LoginLogRepository loginLogRepository;
    private final RoleRepository roleRepository;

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
                            OrderRepository orderRepository, OrderStatusRepository orderStatusRepository,
                            LoginLogRepository loginLogRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.orderRepository = orderRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.loginLogRepository = loginLogRepository;
        this.roleRepository = roleRepository;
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
        return serviceRepository.findAll();
    }

    @Override
    public ServiceEntity updateService(Long serviceId, ServiceEntity serviceData) {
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
        
        return serviceRepository.save(service);
    }

    @Override
    public void deleteService(Long serviceId) {
        logger.info("删除服务: 服务ID {}", serviceId);
        
        ServiceEntity service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("服务不存在"));
        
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
    public List<Order> getAllOrders() {
        logger.info("获取所有订单");
        return orderRepository.findAll();
    }

    @Override
    public Order updateOrderStatus(Long orderId, Long orderStatusId) {
        logger.info("更新订单状态: 订单ID {}, 状态ID {}", orderId, orderStatusId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("订单不存在"));
        
        OrderStatus orderStatus = orderStatusRepository.findById(orderStatusId)
                .orElseThrow(() -> new ResourceNotFoundException("订单状态不存在"));
        
        Long currentStatusId = order.getOrderStatus().getId();
        if (!isValidStatusTransition(currentStatusId, orderStatusId)) {
            throw new BusinessException("无效的订单状态转换");
        }
        
        order.setOrderStatus(orderStatus);
        updateOrderTimeFields(order, orderStatus.getName());
        
        return orderRepository.save(order);
    }

    @Override
    public List<LoginLog> getAllLoginLogs() {
        logger.info("获取登录日志");
        return loginLogRepository.findAllByOrderByLoginTimeDesc();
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
}