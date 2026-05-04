package com.example.backend.controller;

import com.example.backend.dto.CancelOrderDTO;
import com.example.backend.dto.OrderCreateDTO;
import com.example.backend.dto.OrderDTO;
import com.example.backend.entity.Order;
import com.example.backend.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(@RequestBody OrderCreateDTO orderCreateDTO, @RequestHeader("X-User-Id") Long userId) {
        logger.info("创建订单: 用户ID {}", userId);
        try {
            Order order = orderService.createOrder(orderCreateDTO, userId);
            OrderDTO responseDTO = convertToDTO(order);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
        } catch (Exception e) {
            logger.error("创建订单失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<OrderDTO> confirmOrder(@PathVariable Long id) {
        logger.info("确认订单: {}", id);
        try {
            Order order = orderService.confirmOrder(id);
            OrderDTO responseDTO = convertToDTO(order);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("确认订单失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<OrderDTO> startService(@PathVariable Long id) {
        logger.info("开始服务: {}", id);
        try {
            Order order = orderService.startService(id);
            OrderDTO responseDTO = convertToDTO(order);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("开始服务失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<OrderDTO> completeService(@PathVariable Long id) {
        logger.info("完成服务: {}", id);
        try {
            Order order = orderService.completeService(id);
            OrderDTO responseDTO = convertToDTO(order);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("完成服务失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable Long id, @RequestBody CancelOrderDTO cancelDTO) {
        logger.info("取消订单: {}", id);
        try {
            Order order = orderService.cancelOrder(id, cancelDTO.getCancelReason());
            OrderDTO responseDTO = convertToDTO(order);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("取消订单失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        logger.info("根据ID获取订单: {}", id);
        try {
            Order order = orderService.getOrderById(id);
            OrderDTO responseDTO = convertToDTO(order);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("获取订单失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/order-no/{orderNo}")
    public ResponseEntity<OrderDTO> getOrderByOrderNo(@PathVariable String orderNo) {
        logger.info("根据订单编号获取订单: {}", orderNo);
        try {
            Order order = orderService.getOrderByOrderNo(orderNo);
            if (order == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            OrderDTO responseDTO = convertToDTO(order);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("获取订单失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderDTO>> getUserOrders(@PathVariable Long userId) {
        logger.info("获取用户的订单列表: {}", userId);
        try {
            List<Order> orders = orderService.getUserOrders(userId);
            List<OrderDTO> responseDTOs = orders.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取订单列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/companion/{companionId}")
    public ResponseEntity<List<OrderDTO>> getCompanionOrders(@PathVariable Long companionId) {
        logger.info("获取陪诊员的订单列表: {}", companionId);
        try {
            List<Order> orders = orderService.getCompanionOrders(companionId);
            List<OrderDTO> responseDTOs = orders.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取订单列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        logger.info("获取所有订单");
        try {
            List<Order> orders = orderService.getAllOrders();
            List<OrderDTO> responseDTOs = orders.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取订单列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        BeanUtils.copyProperties(order, dto);

        // 设置用户ID
        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
        }

        // 设置服务ID
        if (order.getService() != null) {
            dto.setServiceId(order.getService().getId());
        }

        // 设置陪诊员ID
        if (order.getCompanion() != null) {
            dto.setCompanionId(order.getCompanion().getId());
        }

        // 设置订单状态ID和名称
        if (order.getOrderStatus() != null) {
            dto.setOrderStatusId(order.getOrderStatus().getId());
            dto.setStatus(order.getOrderStatus().getId().intValue());
            dto.setOrderStatusName(order.getOrderStatus().getName());
        }

        // 设置totalAmount（与amount一致，用于前端兼容）
        dto.setTotalAmount(order.getAmount());

        return dto;
    }
}