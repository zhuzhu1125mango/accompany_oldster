package com.example.backend.service.impl;

import com.example.backend.dto.OrderCreateDTO;
import com.example.backend.entity.Order;
import com.example.backend.entity.OrderStatus;
import com.example.backend.entity.OrderStatusEnum;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.User;
import com.example.backend.repository.EvaluationRepository;
import com.example.backend.repository.HospitalRepository;
import com.example.backend.repository.OrderRepository;
import com.example.backend.repository.OrderStatusRepository;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.NotificationService;
import com.example.backend.service.PointsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OrderServiceImplTest {

    private OrderServiceImpl orderService;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderStatusRepository orderStatusRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HospitalRepository hospitalRepository;

    @Mock
    private EvaluationRepository evaluationRepository;

    @Mock
    private NotificationService notificationService;

    @Mock
    private PointsService pointsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        orderService = new OrderServiceImpl(
                orderRepository,
                orderStatusRepository,
                serviceRepository,
                userRepository,
                hospitalRepository,
                evaluationRepository,
                notificationService,
                pointsService
        );
    }

    @Test
    void createOrderCreatesNotificationsForElderlyUserAndCompanion() {
        OrderCreateDTO dto = new OrderCreateDTO();
        dto.setServiceId(10L);
        dto.setCompanionId(20L);
        dto.setPatientName("张大爷");
        dto.setPatientPhone("13900139001");
        dto.setAppointmentTime(LocalDateTime.of(2026, 5, 12, 10, 0));

        ServiceEntity service = new ServiceEntity();
        service.setId(10L);
        service.setPrice(299.0);

        User elderlyUser = new User();
        elderlyUser.setId(1L);

        User companion = new User();
        companion.setId(20L);

        OrderStatus pendingStatus = new OrderStatus();
        pendingStatus.setName("待确认");

        when(serviceRepository.findById(10L)).thenReturn(Optional.of(service));
        when(userRepository.findById(1L)).thenReturn(Optional.of(elderlyUser));
        when(userRepository.findById(20L)).thenReturn(Optional.of(companion));
        when(orderStatusRepository.findByName("待确认")).thenReturn(Optional.of(pendingStatus));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(300L);
            return order;
        });

        Order savedOrder = orderService.createOrder(dto, 1L);

        assertNotNull(savedOrder);
        assertEquals(300L, savedOrder.getId());
        verify(notificationService).createOrderNotification(
                eq(elderlyUser),
                eq("elderly_user"),
                eq("待确认"),
                eq(300L),
                eq(savedOrder.getOrderNo())
        );
        verify(notificationService).createOrderNotification(
                eq(companion),
                eq("companion"),
                eq("待接单"),
                eq(300L),
                eq(savedOrder.getOrderNo())
        );
    }

    @Test
    void completeServiceAlsoNotifiesCompanion() {
        User elderlyUser = new User();
        elderlyUser.setId(1L);

        User companion = new User();
        companion.setId(20L);

        OrderStatus currentStatus = new OrderStatus();
        currentStatus.setName("服务中");

        OrderStatus completedStatus = new OrderStatus();
        completedStatus.setName("已完成");

        Order order = new Order();
        order.setId(300L);
        order.setOrderNo("ORD-300");
        order.setUser(elderlyUser);
        order.setCompanion(companion);
        order.setOrderStatus(currentStatus);

        when(orderRepository.findByIdWithOptimisticLock(300L)).thenReturn(Optional.of(order));
        when(orderStatusRepository.findByName(OrderStatusEnum.COMPLETED.getDisplayName()))
                .thenReturn(Optional.of(completedStatus));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order savedOrder = orderService.completeService(300L);

        assertNotNull(savedOrder.getCompletionTime());
        verify(notificationService).createOrderNotification(
                eq(elderlyUser),
                eq("elderly_user"),
                eq("已完成"),
                eq(300L),
                eq("ORD-300")
        );
        verify(notificationService).createOrderNotification(
                eq(companion),
                eq("companion"),
                eq("已完成"),
                eq(300L),
                eq("ORD-300")
        );
        verify(pointsService).addPointsFromOrder(savedOrder);
    }
}