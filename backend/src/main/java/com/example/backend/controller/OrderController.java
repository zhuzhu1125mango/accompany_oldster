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
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;
    private final UserRepository userRepository;

    @Autowired
    public OrderController(OrderService orderService, UserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody OrderCreateDTO orderCreateDTO) {
        Long userId = getAuthenticatedUserId(userRepository);
        logger.info("创建订单: 用户ID {}", userId);
        Order order = orderService.createOrder(orderCreateDTO, userId);
        OrderDTO responseDTO = convertToDTO(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<OrderDTO> confirmOrder(@PathVariable Long id, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("确认订单/接单: 订单ID={}, 当前用户ID={}", id, currentUser.getId());
        Order order = orderService.getOrderById(id);
        
        Long companionId = null;
        if (isCompanion(currentUser)) {
            companionId = currentUser.getId();
        } else if (!isAdmin(currentUser) && !order.getUser().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Order updatedOrder = orderService.confirmOrder(id, companionId);
        OrderDTO responseDTO = convertToDTO(updatedOrder);
        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<OrderDTO> rejectOrder(@PathVariable Long id, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("拒单: 订单ID={}, 陪诊员ID={}", id, currentUser.getId());
        
        if (!isCompanion(currentUser)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Order order = orderService.getOrderById(id);
        if (order.getCompanion() == null || !order.getCompanion().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        
        Order updatedOrder = orderService.rejectOrder(id);
        OrderDTO responseDTO = convertToDTO(updatedOrder);
        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<OrderDTO> startService(@PathVariable Long id, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("开始服务: {}, 当前用户: {}", id, currentUser.getId());
        Order order = orderService.getOrderById(id);
        if (!isAdmin(currentUser) && !isCompanion(currentUser)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (!isAdmin(currentUser) && order.getCompanion() != null && !order.getCompanion().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Order updatedOrder = orderService.startService(id);
        OrderDTO responseDTO = convertToDTO(updatedOrder);
        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<OrderDTO> completeService(@PathVariable Long id, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("完成服务: {}, 当前用户: {}", id, currentUser.getId());
        Order order = orderService.getOrderById(id);
        if (!isAdmin(currentUser) && !isCompanion(currentUser)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (!isAdmin(currentUser) && order.getCompanion() != null && !order.getCompanion().getId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Order updatedOrder = orderService.completeService(id);
        OrderDTO responseDTO = convertToDTO(updatedOrder);
        return ResponseEntity.ok(responseDTO);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable Long id, @RequestBody CancelOrderDTO cancelDTO, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("取消订单: {}, 当前用户: {}", id, currentUser.getId());
        Order order = orderService.getOrderById(id);
        boolean hasPermission = isAdmin(currentUser) 
                || order.getUser().getId().equals(currentUser.getId())
                || (isCompanion(currentUser) && order.getCompanion() != null && order.getCompanion().getId().equals(currentUser.getId()));
        if (!hasPermission) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Order updatedOrder = orderService.cancelOrder(id, cancelDTO.getCancelReason());
        OrderDTO responseDTO = convertToDTO(updatedOrder);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("根据ID获取订单: {}, 当前用户: {}", id, currentUser.getId());
        Order order = orderService.getOrderById(id);
        boolean hasPermission = isAdmin(currentUser) 
                || order.getUser().getId().equals(currentUser.getId())
                || (isCompanion(currentUser) && order.getCompanion() != null && order.getCompanion().getId().equals(currentUser.getId()));
        if (!hasPermission) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        OrderDTO responseDTO = convertToDTO(order);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/order-no/{orderNo}")
    public ResponseEntity<OrderDTO> getOrderByOrderNo(@PathVariable String orderNo, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("根据订单编号获取订单: {}, 当前用户: {}", orderNo, currentUser.getId());
        Order order = orderService.getOrderByOrderNo(orderNo);
        boolean hasPermission = isAdmin(currentUser) 
                || order.getUser().getId().equals(currentUser.getId())
                || (isCompanion(currentUser) && order.getCompanion() != null && order.getCompanion().getId().equals(currentUser.getId()));
        if (!hasPermission) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        OrderDTO responseDTO = convertToDTO(order);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderDTO>> getUserOrders(@PathVariable Long userId, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("获取用户的订单列表: {}, 当前用户: {}", userId, currentUser.getId());
        if (!isAdmin(currentUser) && !currentUser.getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        List<Order> orders = orderService.getUserOrders(userId);
        List<OrderDTO> responseDTOs = orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/companion/{companionId}")
    public ResponseEntity<List<OrderDTO>> getCompanionOrders(@PathVariable Long companionId, Authentication auth) {
        User currentUser = getCurrentUser(auth, userRepository);
        logger.info("获取陪诊员的订单列表: {}, 当前用户: {}", companionId, currentUser.getId());
        if (!isAdmin(currentUser) && !isCompanion(currentUser) && !currentUser.getId().equals(companionId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        if (isCompanion(currentUser) && !currentUser.getId().equals(companionId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        List<Order> orders = orderService.getCompanionOrders(companionId);
        List<OrderDTO> responseDTOs = orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping
    public ResponseEntity<List<OrderDTO>> getOrders(
            @RequestParam(required = false) Long status,
            Authentication authentication) {
        User currentUser = getCurrentUser(authentication, userRepository);
        List<Order> orders;

        String roleName = currentUser.getRoles().stream()
                .findFirst()
                .map(r -> r.getName())
                .orElse("");

        if (roleName.equals("elderly_user")) {
            if (status != null) {
                orders = orderService.getUserOrdersByStatus(currentUser.getId(), status);
            } else {
                orders = orderService.getUserOrders(currentUser.getId());
            }
        } else if (roleName.equals("companion")) {
            if (status != null) {
                orders = orderService.getCompanionOrdersByStatus(currentUser.getId(), status);
            } else {
                orders = orderService.getCompanionOrders(currentUser.getId());
            }
        } else {
            orders = orderService.getAllOrders();
        }

        List<OrderDTO> responseDTOs = orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responseDTOs);
    }

    @PostMapping("/batch")
    public ResponseEntity<?> createOrders(@RequestBody List<OrderCreateDTO> orderCreateDTOs) {
        Long userId = getAuthenticatedUserId(userRepository);
        logger.info("批量创建订单: 用户ID {}, 订单数量 {}", userId, orderCreateDTOs.size());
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
    }

    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        BeanUtils.copyProperties(order, dto);

        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
            UserBriefDTO userDTO = new UserBriefDTO();
            userDTO.setId(order.getUser().getId());
            userDTO.setUsername(order.getUser().getUsername());
            userDTO.setName(order.getUser().getName());
            userDTO.setPhone(order.getUser().getPhone());
            dto.setUser(userDTO);
        }

        if (order.getService() != null) {
            dto.setServiceId(order.getService().getId());
            ServiceDTO serviceDTO = new ServiceDTO();
            BeanUtils.copyProperties(order.getService(), serviceDTO);
            dto.setService(serviceDTO);
        }

        if (order.getCompanion() != null) {
            dto.setCompanionId(order.getCompanion().getId());
            UserBriefDTO companionDTO = new UserBriefDTO();
            companionDTO.setId(order.getCompanion().getId());
            companionDTO.setUsername(order.getCompanion().getUsername());
            companionDTO.setName(order.getCompanion().getName());
            companionDTO.setPhone(order.getCompanion().getPhone());
            dto.setCompanion(companionDTO);
        }

        if (order.getHospital() != null) {
            dto.setHospitalId(order.getHospital().getId());
            HospitalDTO hospitalDTO = new HospitalDTO();
            BeanUtils.copyProperties(order.getHospital(), hospitalDTO);
            dto.setHospital(hospitalDTO);
        }

        if (order.getOrderStatus() != null) {
            dto.setOrderStatusId(order.getOrderStatus().getId());
            dto.setStatus(order.getOrderStatus().getId().intValue());
            dto.setOrderStatusName(order.getOrderStatus().getName());
        }

        dto.setTotalAmount(order.getAmount());

        return dto;
    }
}