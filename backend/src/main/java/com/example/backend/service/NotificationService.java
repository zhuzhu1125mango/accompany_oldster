package com.example.backend.service;

import com.example.backend.entity.Notification;
import com.example.backend.entity.User;

import java.util.List;

public interface NotificationService {

    Notification createNotification(User user, String type, String title, String message, Long relatedId, String relatedType);

    List<Notification> getNotificationsByUser(User user);

    List<Notification> getUnreadNotificationsByUser(User user);

    Long getUnreadCountByUser(User user);

    boolean markAsRead(Long notificationId);

    int markAllAsReadByUser(User user);

    boolean deleteNotification(Long notificationId);

    void createOrderNotification(User user, String orderStatus, String orderNo);

    void createServiceNotification(User user, String serviceName, String action);
}