package com.example.backend.util;

import com.example.backend.entity.OrderStatusEnum;

public class OrderStatusTransitionValidator {

    public static void validateTransition(OrderStatusEnum currentStatus, OrderStatusEnum targetStatus) {
        if (!isValidTransition(currentStatus, targetStatus)) {
            throw new IllegalStateException(
                String.format("非法的状态转换: 从 %s 到 %s",
                    currentStatus.getDisplayName(),
                    targetStatus.getDisplayName())
            );
        }
    }

    private static boolean isValidTransition(OrderStatusEnum currentStatus, OrderStatusEnum targetStatus) {
        switch (currentStatus) {
            case PENDING_CONFIRMATION:
                return targetStatus == OrderStatusEnum.PENDING_COMPANION || 
                       targetStatus == OrderStatusEnum.PENDING_SERVICE || 
                       targetStatus == OrderStatusEnum.CANCELLED;
            case PENDING_COMPANION:
                return targetStatus == OrderStatusEnum.PENDING_SERVICE || 
                       targetStatus == OrderStatusEnum.CANCELLED;
            case PENDING_SERVICE:
                return targetStatus == OrderStatusEnum.IN_SERVICE || 
                       targetStatus == OrderStatusEnum.CANCELLED;
            case IN_SERVICE:
                return targetStatus == OrderStatusEnum.COMPLETED || 
                       targetStatus == OrderStatusEnum.CANCELLED;
            case COMPLETED:
            case CANCELLED:
                return false;
            default:
                return false;
        }
    }
}