package com.example.backend.service.impl;

import com.example.backend.dto.OrderCreateDTO;
import com.example.backend.entity.Hospital;
import com.example.backend.entity.Order;
import com.example.backend.entity.OrderStatus;
import com.example.backend.entity.OrderStatusEnum;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.User;
import com.example.backend.exception.BusinessException;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.HospitalRepository;
import com.example.backend.repository.OrderRepository;
import com.example.backend.repository.OrderStatusRepository;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.EvaluationRepository;
import com.example.backend.service.NotificationService;
import com.example.backend.service.OrderService;
import com.example.backend.service.PointsService;
import com.example.backend.util.OrderStatusTransitionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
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
    private final HospitalRepository hospitalRepository;
    private final EvaluationRepository evaluationRepository;
    private final NotificationService notificationService;
    private final PointsService pointsService;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, OrderStatusRepository orderStatusRepository,
                          ServiceRepository serviceRepository, UserRepository userRepository,
                          HospitalRepository hospitalRepository, EvaluationRepository evaluationRepository,
                          NotificationService notificationService, PointsService pointsService) {
        this.orderRepository = orderRepository;
        this.orderStatusRepository = orderStatusRepository;
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.hospitalRepository = hospitalRepository;
        this.evaluationRepository = evaluationRepository;
        this.notificationService = notificationService;
        this.pointsService = pointsService;
    }

    @Override
    @Transactional
    public Order createOrder(OrderCreateDTO orderCreateDTO, Long userId) {
        logger.info("创建订单: 用户ID {}", userId);
        try {
            String orderNo = "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

            ServiceEntity service = serviceRepository.findById(orderCreateDTO.getServiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("服务", orderCreateDTO.getServiceId()));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("用户", userId));

            OrderStatus orderStatus = orderStatusRepository.findByName("待确认")
                    .orElseThrow(() -> new RuntimeException("订单状态不存在"));

            Hospital hospital = null;
            if (orderCreateDTO.getHospitalId() != null) {
                hospital = hospitalRepository.findById(orderCreateDTO.getHospitalId())
                        .orElseThrow(() -> new ResourceNotFoundException("医院", orderCreateDTO.getHospitalId()));
            }

            User companion = null;
            if (orderCreateDTO.getCompanionId() != null) {
                companion = userRepository.findById(orderCreateDTO.getCompanionId())
                        .orElseThrow(() -> new ResourceNotFoundException("陪诊员", orderCreateDTO.getCompanionId()));
            } else {
                companion = autoAssignCompanion();
            }

            Order order = new Order();
            order.setOrderNo(orderNo);
            order.setUser(user);
            order.setService(service);
            order.setCompanion(companion);
            order.setHospital(hospital);
            order.setOrderStatus(orderStatus);
            
            double amount = service.getPrice();
            if (orderCreateDTO.getQuantity() != null && orderCreateDTO.getQuantity() > 1) {
                amount = amount * orderCreateDTO.getQuantity();
            }
            order.setAmount(amount);
            
            if (orderCreateDTO.getPatientName() == null || orderCreateDTO.getPatientName().isEmpty()) {
                throw new BusinessException("就诊人姓名不能为空");
            }
            if (orderCreateDTO.getPatientPhone() == null || orderCreateDTO.getPatientPhone().isEmpty()) {
                throw new BusinessException("就诊人电话不能为空");
            }
            order.setPatientName(orderCreateDTO.getPatientName());
            order.setPatientPhone(orderCreateDTO.getPatientPhone());
            order.setPatientIdCard(orderCreateDTO.getPatientIdCard());
            
            if (orderCreateDTO.getAppointmentTime() != null) {
                order.setAppointmentTime(orderCreateDTO.getAppointmentTime());
            }
            
            if (orderCreateDTO.getNotes() != null) {
                order.setNotes(orderCreateDTO.getNotes());
            }

            Order savedOrder = orderRepository.save(order);

            notificationService.createOrderNotification(user, "待确认", orderNo);
            
            if (companion != null) {
                notificationService.createOrderNotification(companion, "待接单", orderNo);
            }

            return savedOrder;
        } catch (ResourceNotFoundException | BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("创建订单失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建订单失败: " + e.getMessage());
        }
    }

    private User autoAssignCompanion() {
        List<User> companions = userRepository.findAllCompanions();
        if (companions.isEmpty()) {
            return null;
        }

        return companions.stream()
                .sorted(Comparator
                        .comparing((User c) -> orderRepository.findByCompanionAndOrderStatus_NameNotIn(
                                c, List.of("已完成", "已取消")).size())
                        .thenComparing((User c) -> {
                            List<Object[]> evals = evaluationRepository.countByProviderId(c.getId());
                            if (evals == null || evals.isEmpty()) return 0d;
                            long total = evals.stream().mapToLong(e -> ((Number) e[1]).longValue()).sum();
                            if (total == 0) return 5d;
                            long weighted = evals.stream()
                                    .mapToLong(e -> ((Number) e[0]).longValue() * ((Number) e[1]).longValue())
                                    .sum();
                            return (double) weighted / total;
                        }).reversed())
                .findFirst()
                .orElse(companions.get(0));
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
    @Transactional
    public Order completeService(Long id) {
        logger.info("完成服务: {}", id);
        Order order = updateOrderStatus(id, OrderStatusEnum.COMPLETED, o -> {
            o.setCompletionTime(LocalDateTime.now());
        });

        if (order.getCompanion() != null) {
            pointsService.addPointsFromOrder(order);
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
        return orderRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("订单", id));
    }

    @Override
    public Order getOrderByOrderNo(String orderNo) {
        logger.info("根据订单编号获取订单: {}", orderNo);
        return orderRepository.findByOrderNoWithDetails(orderNo)
                .orElseThrow(() -> new ResourceNotFoundException("订单", orderNo));
    }

    @Override
    public List<Order> getUserOrders(Long userId) {
        logger.info("获取用户的订单列表: {}", userId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户", userId));
        return orderRepository.findByUserWithDetails(user);
    }

    @Override
    public List<Order> getCompanionOrders(Long companionId) {
        logger.info("获取陪诊员的订单列表: {}", companionId);
        User companion = userRepository.findById(companionId)
                .orElseThrow(() -> new ResourceNotFoundException("陪诊员", companionId));
        return orderRepository.findByCompanionWithDetails(companion);
    }

    @Override
    public List<Order> getAllOrders() {
        logger.info("获取所有订单");
        return orderRepository.findAllWithDetails();
    }

    @Override
    @Transactional
    public List<Order> createOrders(List<OrderCreateDTO> orderCreateDTOs, Long userId) {
        logger.info("批量创建订单: 用户ID {}, 订单数量 {}", userId, orderCreateDTOs.size());
        if (orderCreateDTOs.isEmpty()) {
            throw new BusinessException("订单列表不能为空");
        }
        if (orderCreateDTOs.size() > 100) {
            throw new BusinessException("单次批量创建订单数量不能超过100条");
        }
        
        try {
            List<Order> orders = orderCreateDTOs.stream()
                    .map(dto -> createOrder(dto, userId))
                    .toList();
            logger.info("批量创建订单成功，共创建 {} 条订单", orders.size());
            return orders;
        } catch (Exception e) {
            logger.error("批量创建订单失败: {}", e.getMessage(), e);
            throw new RuntimeException("批量创建订单失败: " + e.getMessage());
        }
    }

    private Order updateOrderStatus(Long orderId, OrderStatusEnum targetStatus, Consumer<Order> additionalActions) {
        logger.info("更新订单状态: 订单ID={}, 目标状态={}", orderId, targetStatus.getDisplayName());
        try {
            Order order = orderRepository.findByIdWithOptimisticLock(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("订单", orderId));

            // 从订单状态名称转换为枚举
            OrderStatusEnum currentStatus = convertToOrderStatusEnum(order.getOrderStatus().getName());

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
        } catch (OptimisticLockingFailureException e) {
            logger.error("订单状态更新冲突: 订单ID={}, 错误={}", orderId, e.getMessage());
            throw new RuntimeException("订单已被其他用户修改，请刷新后重试");
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            logger.error("更新订单状态失败: 订单ID={}, 错误={}", orderId, e.getMessage(), e);
            throw new RuntimeException("更新订单状态失败: " + e.getMessage());
        }
    }
    
    private OrderStatusEnum convertToOrderStatusEnum(String statusName) {
        switch (statusName) {
            case "待确认": return OrderStatusEnum.PENDING_CONFIRMATION;
            case "待服务": return OrderStatusEnum.PENDING_SERVICE;
            case "服务中": return OrderStatusEnum.IN_SERVICE;
            case "已完成": return OrderStatusEnum.COMPLETED;
            case "已取消": return OrderStatusEnum.CANCELLED;
            default: throw new IllegalArgumentException("未知的订单状态: " + statusName);
        }
    }
}