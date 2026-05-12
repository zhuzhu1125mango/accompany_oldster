package com.example.backend.controller;

import com.example.backend.dto.CancelOrderDTO;
import com.example.backend.dto.HospitalDTO;
import com.example.backend.dto.OrderCreateDTO;
import com.example.backend.dto.OrderDTO;
import com.example.backend.dto.ServiceDTO;
import com.example.backend.dto.UserBriefDTO;
import com.example.backend.entity.Order;
import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;
    private final UserRepository userRepository;

    @Autowired
    public OrderController(OrderService orderService, UserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    /**
     * 【安全修复】从 Spring Security 上下文中获取已认证用户名，再查库获取真实用户ID。
     * 不再信任前端传入的 X-User-Id Header，防止身份伪造。
     * 冲突位置：原 createOrder(@RequestHeader("X-User-Id") Long userId) 现改为从 SecurityContext 获取。
     */
    private Long getAuthenticatedUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new RuntimeException("用户未认证");
        }
        String username = auth.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return user.getId();
    }

    private User getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("用户未认证");
        }
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody OrderCreateDTO orderCreateDTO) {
        Long userId = getAuthenticatedUserId();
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
    public ResponseEntity<List<OrderDTO>> getOrders(Authentication authentication) {
        try {
            User currentUser = getAuthenticatedUser(authentication);
            List<Order> orders;

            String roleName = currentUser.getRoles().stream()
                    .findFirst()
                    .map(r -> r.getName())
                    .orElse("");

            if (roleName.equals("elderly_user")) {
                orders = orderService.getUserOrders(currentUser.getId());
            } else if (roleName.equals("companion")) {
                orders = orderService.getCompanionOrders(currentUser.getId());
            } else {
                orders = orderService.getAllOrders();
            }

            List<OrderDTO> responseDTOs = orders.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取订单列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/batch")
    public ResponseEntity<?> createOrders(@RequestBody List<OrderCreateDTO> orderCreateDTOs) {
        Long userId = getAuthenticatedUserId();
        logger.info("批量创建订单: 用户ID {}, 订单数量 {}", userId, orderCreateDTOs.size());
        try {
            List<Order> orders = orderService.createOrders(orderCreateDTOs, userId);
            List<OrderDTO> responseDTOs = orders.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(java.util.Map.of(
                "success", true,
                "message", "批量创建成功",
                "createdCount", responseDTOs.size(),
                "data", responseDTOs
            ));
        } catch (Exception e) {
            logger.error("批量创建订单失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(java.util.Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        BeanUtils.copyProperties(order, dto);

        // 设置用户ID和用户信息
        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
            UserBriefDTO userDTO = new UserBriefDTO();
            userDTO.setId(order.getUser().getId());
            userDTO.setUsername(order.getUser().getUsername());
            userDTO.setName(order.getUser().getName());
            userDTO.setPhone(order.getUser().getPhone());
            dto.setUser(userDTO);
        }

        // 设置服务ID和服务信息
        if (order.getService() != null) {
            dto.setServiceId(order.getService().getId());
            ServiceDTO serviceDTO = new ServiceDTO();
            BeanUtils.copyProperties(order.getService(), serviceDTO);
            dto.setService(serviceDTO);
        }

        // 设置陪诊员ID和陪诊员信息
        if (order.getCompanion() != null) {
            dto.setCompanionId(order.getCompanion().getId());
            UserBriefDTO companionDTO = new UserBriefDTO();
            companionDTO.setId(order.getCompanion().getId());
            companionDTO.setUsername(order.getCompanion().getUsername());
            companionDTO.setName(order.getCompanion().getName());
            companionDTO.setPhone(order.getCompanion().getPhone());
            dto.setCompanion(companionDTO);
        }

        // 设置医院ID和医院信息
        if (order.getHospital() != null) {
            dto.setHospitalId(order.getHospital().getId());
            HospitalDTO hospitalDTO = new HospitalDTO();
            BeanUtils.copyProperties(order.getHospital(), hospitalDTO);
            dto.setHospital(hospitalDTO);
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