package com.example.backend.service;

import com.example.backend.entity.OrderStatus;

import java.util.List;

public interface OrderStatusService {
    OrderStatus createOrderStatus(String name, String description);
    
    void initializeOrderStatuses(List<OrderStatus> statuses);
    
    long count();
    
    OrderStatus findByName(String name);
    
    List<OrderStatus> findAll();
}
