package com.example.backend.service.impl;

import com.example.backend.entity.Notification;
import com.example.backend.entity.User;
import com.example.backend.repository.NotificationRepository;
import com.example.backend.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;

    @Autowired
    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public Notification createNotification(User user, String type, String title, String message, Long relatedId, String relatedType) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRelatedId(relatedId);
        notification.setRelatedType(relatedType);
        notification.setIsRead(false);
        return notificationRepository.save(notification);
    }

    @Override
    public List<Notification> getNotificationsByUser(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Override
    public List<Notification> getUnreadNotificationsByUser(User user) {
        return notificationRepository.findByUserAndIsReadOrderByCreatedAtDesc(user, false);
    }

    @Override
    public Long getUnreadCountByUser(User user) {
        return notificationRepository.countByUserAndIsRead(user, false);
    }

    @Override
    public boolean markAsRead(Long notificationId, Long userId) {
        try {
            int updated = notificationRepository.markAsReadByIdAndUserId(notificationId, userId);
            return updated > 0;
        } catch (Exception e) {
            logger.error("标记通知已读失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public int markAllAsReadByUser(User user) {
        return notificationRepository.markAllAsReadByUser(user);
    }

    @Override
    public boolean deleteNotification(Long notificationId, Long userId) {
        try {
            Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                    .orElse(null);
            if (notification == null) {
                return false;
            }
            notificationRepository.delete(notification);
            return true;
        } catch (Exception e) {
            logger.error("删除通知失败: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void createOrderNotification(User user, String recipientRole, String orderStatus, Long orderId, String orderNo) {
        String title = "";
        String message = "";

        if ("companion".equals(recipientRole)) {
            switch (orderStatus) {
                case "待接单":
                    title = "新订单待接单";
                    message = String.format("您有新的陪诊订单 %s 需要处理，请尽快确认", orderNo);
                    break;
                case "待服务":
                    title = "订单已确认";
                    message = String.format("您已确认订单 %s，请按时开始服务", orderNo);
                    break;
                case "服务中":
                    title = "服务进行中";
                    message = String.format("您负责的订单 %s 已开始服务，请留意服务进度", orderNo);
                    break;
                case "已完成":
                    title = "服务已完成";
                    message = String.format("您负责的订单 %s 已完成", orderNo);
                    break;
                case "已取消":
                    title = "订单已取消";
                    message = String.format("您负责的订单 %s 已取消", orderNo);
                    break;
                case "已拒绝":
                    title = "订单已拒绝";
                    message = String.format("您已拒绝订单 %s", orderNo);
                    break;
                default:
                    title = "订单状态更新";
                    message = String.format("您负责的订单 %s 状态已更新为: %s", orderNo, orderStatus);
            }
        } else if ("community_admin".equals(recipientRole) || "system_admin".equals(recipientRole)) {
            switch (orderStatus) {
                case "待确认":
                    title = "新订单创建";
                    message = String.format("系统中有新订单 %s 已创建，等待陪诊员确认", orderNo);
                    break;
                case "待服务":
                    title = "订单已确认";
                    message = String.format("订单 %s 已被陪诊员确认，等待服务开始", orderNo);
                    break;
                case "服务中":
                    title = "服务进行中";
                    message = String.format("订单 %s 的陪诊服务已开始", orderNo);
                    break;
                case "已完成":
                    title = "服务已完成";
                    message = String.format("订单 %s 的陪诊服务已完成", orderNo);
                    break;
                case "已取消":
                    title = "订单已取消";
                    message = String.format("订单 %s 已被取消", orderNo);
                    break;
                case "已拒绝":
                    title = "订单已拒绝";
                    message = String.format("订单 %s 已被陪诊员拒绝", orderNo);
                    break;
                default:
                    title = "订单状态更新";
                    message = String.format("订单 %s 状态已更新为: %s", orderNo, orderStatus);
            }
        } else {
            switch (orderStatus) {
                case "待确认":
                    title = "订单已提交";
                    message = String.format("您的订单 %s 已提交，等待陪诊员确认", orderNo);
                    break;
                case "待服务":
                    title = "订单已确认";
                    message = String.format("您的订单 %s 已确认，等待服务开始", orderNo);
                    break;
                case "服务中":
                    title = "服务已开始";
                    message = String.format("陪诊员已开始为您的订单 %s 提供服务", orderNo);
                    break;
                case "已完成":
                    title = "服务已完成";
                    message = String.format("您的订单 %s 已完成，感谢您的使用", orderNo);
                    break;
                case "已取消":
                    title = "订单已取消";
                    message = String.format("您的订单 %s 已取消", orderNo);
                    break;
                case "已拒绝":
                    title = "订单已拒绝";
                    message = String.format("陪诊员已拒绝您的订单 %s，系统将为您重新分配陪诊员", orderNo);
                    break;
                default:
                    title = "订单状态更新";
                    message = String.format("您的订单 %s 状态已更新为: %s", orderNo, orderStatus);
            }
        }

        createNotification(user, "order", title, message, orderId, "order");
    }

    @Override
    public void createServiceNotification(User user, String serviceName, String action) {
        String title = "服务通知";
        String message = String.format("您的服务 %s 已被 %s", serviceName, action);
        createNotification(user, "service", title, message, null, "service");
    }
}
