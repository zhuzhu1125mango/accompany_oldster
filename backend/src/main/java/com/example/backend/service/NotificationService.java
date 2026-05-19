package com.example.backend.service;

import com.example.backend.entity.Notification;
import com.example.backend.entity.User;

import java.util.List;

public interface NotificationService {

    Notification createNotification(User user, String type, String title, String message, Long relatedId, String relatedType);

    List<Notification> getNotificationsByUser(User user);

    List<Notification> getUnreadNotificationsByUser(User user);

    Long getUnreadCountByUser(User user);

    boolean markAsRead(Long notificationId, Long userId);

    int markAllAsReadByUser(User user);

    boolean deleteNotification(Long notificationId, Long userId);

    void createOrderNotification(User user, String recipientRole, String orderStatus, Long orderId, String orderNo);

    void createServiceNotification(User user, String serviceName, String action);
}
