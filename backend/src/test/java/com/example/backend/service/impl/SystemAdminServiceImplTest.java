package com.example.backend.service.impl;

import com.example.backend.entity.Order;
import com.example.backend.entity.OrderStatus;
import com.example.backend.entity.User;
import com.example.backend.repository.EvaluationRepository;
import com.example.backend.repository.FeedbackRepository;
import com.example.backend.repository.LoginLogRepository;
import com.example.backend.repository.OrderRepository;
import com.example.backend.repository.OrderStatusRepository;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.repository.ServiceTypeRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.NotificationService;
import com.example.backend.service.PointsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SystemAdminServiceImplTest {

    private SystemAdminServiceImpl systemAdminService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private ServiceTypeRepository serviceTypeRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderStatusRepository orderStatusRepository;

    @Mock
    private LoginLogRepository loginLogRepository;

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private EvaluationRepository evaluationRepository;

    @Mock
    private PointsService pointsService;

    @Mock
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        systemAdminService = new SystemAdminServiceImpl(
                userRepository,
                roleRepository,
                serviceTypeRepository,
                serviceRepository,
                orderRepository,
                orderStatusRepository,
                loginLogRepository,
                feedbackRepository,
                evaluationRepository,
                pointsService,
                notificationService
        );
    }

    @Test
    void updateOrderStatusCreatesNotificationsForOrderParticipants() {
        User elderlyUser = new User();
        elderlyUser.setId(1L);

        User companion = new User();
        companion.setId(2L);

        OrderStatus currentStatus = new OrderStatus();
        currentStatus.setName("服务中");

        OrderStatus completedStatus = new OrderStatus();
        completedStatus.setId(4L);
        completedStatus.setName("已完成");

        Order order = new Order();
        order.setId(500L);
        order.setOrderNo("ORD-500");
        order.setUser(elderlyUser);
        order.setCompanion(companion);
        order.setOrderStatus(currentStatus);

        when(orderRepository.findByIdWithDetails(500L)).thenReturn(Optional.of(order));
        when(orderStatusRepository.findById(4L)).thenReturn(Optional.of(completedStatus));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        systemAdminService.updateOrderStatus(500L, 4L);

        verify(notificationService).createOrderNotification(
                eq(elderlyUser),
                eq("elderly_user"),
                eq("已完成"),
                eq(500L),
                eq("ORD-500")
        );
        verify(notificationService).createOrderNotification(
                eq(companion),
                eq("companion"),
                eq("已完成"),
                eq(500L),
                eq("ORD-500")
        );
        verify(pointsService).addPointsFromOrder(order);
    }
}
