package com.example.backend.entity;

public enum OrderStatusEnum {
    PENDING_CONFIRMATION("待确认"),
    PENDING_COMPANION("待接单"),
    PENDING_SERVICE("待服务"),
    IN_SERVICE("服务中"),
    COMPLETED("已完成"),
    CANCELLED("已取消");

    private final String displayName;

    OrderStatusEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}