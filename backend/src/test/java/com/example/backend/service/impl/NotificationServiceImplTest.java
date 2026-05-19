package com.example.backend.service.impl;

import com.example.backend.entity.Notification;
import com.example.backend.entity.User;
import com.example.backend.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationServiceImplTest {

    private NotificationServiceImpl notificationService;

    @Mock
    private NotificationRepository notificationRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        notificationService = new NotificationServiceImpl(notificationRepository);
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createOrderNotificationForElderlyUserUsesOrderSpecificContent() {
        User user = new User();
        user.setId(1L);

        notificationService.createOrderNotification(user, "elderly_user", "待服务", 101L, "ORD-101");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());

        Notification notification = captor.getValue();
        assertEquals("order", notification.getType());
        assertEquals("订单已确认", notification.getTitle());
        assertEquals("您的订单 ORD-101 已确认，等待服务开始", notification.getMessage());
        assertEquals(101L, notification.getRelatedId());
        assertEquals("order", notification.getRelatedType());
    }

    @Test
    void createOrderNotificationForCompanionUsesRoleSpecificContent() {
        User user = new User();
        user.setId(2L);

        notificationService.createOrderNotification(user, "companion", "服务中", 202L, "ORD-202");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());

        Notification notification = captor.getValue();
        assertEquals("服务进行中", notification.getTitle());
        assertEquals("您负责的订单 ORD-202 已开始服务，请留意服务进度", notification.getMessage());
        assertEquals(202L, notification.getRelatedId());
    }
}
