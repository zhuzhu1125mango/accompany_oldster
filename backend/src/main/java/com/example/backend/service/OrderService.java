package com.example.backend.service;

import com.example.backend.dto.OrderCreateDTO;
import com.example.backend.entity.Order;

import java.util.List;

public interface OrderService {
    // 创建订单
    Order createOrder(OrderCreateDTO orderCreateDTO, Long userId);
    // 批量创建订单
    List<Order> createOrders(List<OrderCreateDTO> orderCreateDTOs, Long userId);
    // 确认订单（代替支付）
    Order confirmOrder(Long id);
    // 开始服务
    Order startService(Long id);
    // 完成服务
    Order completeService(Long id);
    // 取消订单
    Order cancelOrder(Long id, String cancelReason);
    // 根据ID查找订单
    Order getOrderById(Long id);
    // 根据订单编号查找订单
    Order getOrderByOrderNo(String orderNo);
    // 获取用户的订单列表
    List<Order> getUserOrders(Long userId);
    // 获取陪诊员的订单列表
    List<Order> getCompanionOrders(Long companionId);
    // 获取所有订单
    List<Order> getAllOrders();
}