package com.example.backend.service.impl;

import com.example.backend.entity.OrderStatus;
import com.example.backend.repository.OrderStatusRepository;
import com.example.backend.service.OrderStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderStatusServiceImpl implements OrderStatusService {

    private final OrderStatusRepository orderStatusRepository;

    @Autowired
    public OrderStatusServiceImpl(OrderStatusRepository orderStatusRepository) {
        this.orderStatusRepository = orderStatusRepository;
    }

    @Override
    public OrderStatus createOrderStatus(String name, String description) {
        if (orderStatusRepository.findByName(name).isPresent()) {
            throw new RuntimeException("订单状态已存在: " + name);
        }
        OrderStatus status = new OrderStatus();
        status.setName(name);
        status.setDescription(description);
        return orderStatusRepository.save(status);
    }

    @Override
    public void initializeOrderStatuses(List<OrderStatus> statuses) {
        for (OrderStatus status : statuses) {
            if (orderStatusRepository.findByName(status.getName()).isEmpty()) {
                orderStatusRepository.save(status);
            }
        }
    }

    @Override
    public long count() {
        return orderStatusRepository.count();
    }

    @Override
    public OrderStatus findByName(String name) {
        return orderStatusRepository.findByName(name).orElse(null);
    }

    @Override
    public List<OrderStatus> findAll() {
        return orderStatusRepository.findAll();
    }
}
