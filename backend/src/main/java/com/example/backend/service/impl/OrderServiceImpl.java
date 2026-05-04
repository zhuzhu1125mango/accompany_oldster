package com.example.backend.service.impl;

import com.example.backend.dto.OrderCreateDTO;
import com.example.backend.entity.Order;
import com.example.backend.entity.OrderStatus;
import com.example.backend.entity.OrderStatusEnum;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.User;
import com.example.backend.repository.OrderRepository;
import com.example.backend.repository.OrderStatusRepository;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.NotificationService;
import com.example.backend.service.OrderService;
import com.example.backend.util.OrderStatusTransitionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);

    private final OrderRepository orderRepository;
    private final OrderStatusRepository orderStatusRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, OrderStatusRepository orderStatusRepository,
                          ServiceRepository serviceRepository, UserRepository userRepository,
                          NotificationService notificationService) {
        this.orderRepository = orderRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Override
    public Order createOrder(OrderCreateDTO orderCreateDTO, Long userId) {
        logger.info("创建订单: 用户ID {}", userId);
        try {
            // 生成订单编号
            String orderNo = "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            // 获取服务信息
            ServiceEntity service = serviceRepository.findById(orderCreateDTO.getServiceId())
                    .orElseThrow(() -> new RuntimeException("服务不存在"));

            // 获取用户信息
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 获取订单状态
            OrderStatus orderStatus = orderStatusRepository.findByName("待确认")
                    .orElseThrow(() -> new RuntimeException("订单状态不存在"));

            // 创建订单
            Order order = new Order();
            order.setOrderNo(orderNo);
            order.setUser(user);
            order.setService(service);
            order.setCompanion(service.getCompanion()); // 从服务中获取陪诊员
            order.setOrderStatus(orderStatus);
            
            // 设置金额
            double amount = service.getPrice();
            if (orderCreateDTO.getQuantity() != null && orderCreateDTO.getQuantity() > 1) {
                amount = amount * orderCreateDTO.getQuantity();
            }
            order.setAmount(amount);
            
            // 设置预约时间
            if (orderCreateDTO.getServiceDate() != null) {
                order.setAppointmentTime(orderCreateDTO.getServiceDate());
            }
            
            // 设置备注
            if (orderCreateDTO.getRemark() != null) {
                order.setNotes(orderCreateDTO.getRemark());
            }

            Order savedOrder = orderRepository.save(order);

            notificationService.createOrderNotification(user, "待确认", orderNo);

            return savedOrder;
        } catch (Exception e) {
            logger.error("创建订单失败: {}", e.getMessage());
            throw new RuntimeException("创建订单失败: " + e.getMessage());
        }
    }

    @Override
    public Order confirmOrder(Long id) {
        return updateOrderStatus(id, OrderStatusEnum.PENDING_SERVICE, order -> {
            order.setPaymentTime(LocalDateTime.now());
        });
    }

    @Override
    public Order startService(Long id) {
        return updateOrderStatus(id, OrderStatusEnum.IN_SERVICE, order -> {
            order.setActualServiceTime(LocalDateTime.now());
        });
    }

    @Override
    public Order completeService(Long id) {
        logger.info("完成服务: {}", id);
        Order order = updateOrderStatus(id, OrderStatusEnum.COMPLETED, o -> {
            o.setCompletionTime(LocalDateTime.now());
        });

        User companion = order.getCompanion();
        if (companion != null) {
            int pointsToAdd = (int) (order.getAmount() * 10);
            if (companion.getPoints() == null) {
                companion.setPoints(0);
            }
            companion.setPoints(companion.getPoints() + pointsToAdd);
            userRepository.save(companion);
            logger.info("陪诊员 {} 积分增加 {}，当前积分: {}", companion.getId(), pointsToAdd, companion.getPoints());
        }

        return order;
    }

    @Override
    public Order cancelOrder(Long id, String cancelReason) {
        Order order = updateOrderStatus(id, OrderStatusEnum.CANCELLED, o -> {
            o.setCancelTime(LocalDateTime.now());
        });
        order.setCancelReason(cancelReason);
        return orderRepository.save(order);
    }

    @Override
    public Order getOrderById(Long id) {
        logger.info("根据ID获取订单: {}", id);
        return orderRepository.findById(id).orElseThrow(() -> new RuntimeException("订单不存在"));
    }

    @Override
    public Order getOrderByOrderNo(String orderNo) {
        logger.info("根据订单编号获取订单: {}", orderNo);
        return orderRepository.findByOrderNo(orderNo);
    }

    @Override
    public List<Order> getUserOrders(Long userId) {
        logger.info("获取用户的订单列表: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        return orderRepository.findByUser(user);
    }

    @Override
    public List<Order> getCompanionOrders(Long companionId) {
        logger.info("获取陪诊员的订单列表: {}", companionId);
        User companion = userRepository.findById(companionId).orElseThrow(() -> new RuntimeException("陪诊员不存在"));
        return orderRepository.findByCompanion(companion);
    }

    @Override
    public List<Order> getAllOrders() {
        logger.info("获取所有订单");
        return orderRepository.findAll();
    }

    private Order updateOrderStatus(Long orderId, OrderStatusEnum targetStatus, Consumer<Order> additionalActions) {
        logger.info("更新订单状态: 订单ID={}, 目标状态={}", orderId, targetStatus.getDisplayName());
        try {
            Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

            OrderStatusEnum currentStatus = OrderStatusEnum.valueOf(
                order.getOrderStatus().getName().toUpperCase().replace(" ", "_")
            );

            OrderStatusTransitionValidator.validateTransition(currentStatus, targetStatus);

            OrderStatus orderStatus = orderStatusRepository.findByEnum(targetStatus);
            order.setOrderStatus(orderStatus);

            if (additionalActions != null) {
                additionalActions.accept(order);
            }

            Order savedOrder = orderRepository.save(order);

            String statusName = orderStatus.getName();
            notificationService.createOrderNotification(order.getUser(), statusName, order.getOrderNo());

            if (order.getCompanion() != null && !targetStatus.equals(OrderStatusEnum.COMPLETED)) {
                notificationService.createOrderNotification(order.getCompanion(), statusName, order.getOrderNo());
            }

            return savedOrder;
        } catch (Exception e) {
            logger.error("更新订单状态失败: 订单ID={}, 错误={}", orderId, e.getMessage());
            throw new RuntimeException("更新订单状态失败: " + e.getMessage());
        }
    }
}