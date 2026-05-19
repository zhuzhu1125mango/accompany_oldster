package com.example.backend.dto;

import com.example.backend.entity.*;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class AdminDTOConverter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public UserAdminDTO convertToUserAdminDTO(User user) {
        UserAdminDTO dto = new UserAdminDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setName(user.getName());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        dto.setAddress(user.getAddress());
        dto.setAge(user.getAge());
        dto.setGender(user.getGender());
        dto.setAvatar(user.getAvatar());
        dto.setStatus(user.getStatus());
        dto.setPoints(user.getPoints());
        dto.setCreatedAt(user.getCreatedAt());
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            dto.setRoleName(user.getRoles().iterator().next().getName());
        }
        return dto;
    }

    public List<UserAdminDTO> convertToUserAdminDTOList(List<User> users) {
        return users.stream()
                .map(this::convertToUserAdminDTO)
                .collect(Collectors.toList());
    }

    public Map<String, Object> convertUserToDetail(User user) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", user.getId());
        detail.put("username", user.getUsername());
        detail.put("name", user.getName());
        detail.put("phone", user.getPhone());
        detail.put("email", user.getEmail());
        detail.put("address", user.getAddress());
        detail.put("age", user.getAge());
        detail.put("gender", user.getGender());
        detail.put("status", user.getStatus());
        detail.put("points", user.getPoints());
        detail.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().format(DATE_FORMATTER) : null);

        List<Map<String, Object>> roles = List.of();
        if (user.getRoles() != null) {
            roles = user.getRoles().stream()
                    .map(role -> {
                        Map<String, Object> roleInfo = new HashMap<>();
                        roleInfo.put("id", role.getId());
                        roleInfo.put("name", role.getName());
                        roleInfo.put("description", role.getDescription());
                        return roleInfo;
                    })
                    .collect(Collectors.toList());
        }
        detail.put("roles", roles);

        return detail;
    }

    public List<Map<String, Object>> convertUserToDetailList(List<User> users) {
        return users.stream()
                .map(this::convertUserToDetail)
                .collect(Collectors.toList());
    }

    public Map<String, Object> convertServiceToMap(ServiceEntity service) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", service.getId());
        map.put("name", service.getName());
        map.put("description", service.getDescription());
        map.put("price", service.getPrice());
        map.put("duration", service.getDuration());
        map.put("status", service.getStatus());
        map.put("createdAt", service.getCreatedAt());
        map.put("updatedAt", service.getUpdatedAt());

        if (service.getServiceType() != null) {
            Map<String, Object> typeMap = new HashMap<>();
            typeMap.put("id", service.getServiceType().getId());
            typeMap.put("name", service.getServiceType().getName());
            typeMap.put("description", service.getServiceType().getDescription());
            map.put("serviceType", typeMap);
            map.put("serviceTypeId", service.getServiceType().getId());
        }

        if (service.getCompanion() != null) {
            Map<String, Object> companionMap = new HashMap<>();
            companionMap.put("id", service.getCompanion().getId());
            companionMap.put("username", service.getCompanion().getUsername());
            companionMap.put("name", service.getCompanion().getName());
            companionMap.put("phone", service.getCompanion().getPhone());
            map.put("companion", companionMap);
            map.put("companionId", service.getCompanion().getId());
        }

        return map;
    }

    public List<Map<String, Object>> convertServiceToMapList(List<ServiceEntity> services) {
        return services.stream()
                .map(this::convertServiceToMap)
                .collect(Collectors.toList());
    }

    public OrderAdminDTO convertToOrderAdminDTO(Order order) {
        OrderAdminDTO dto = new OrderAdminDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setAmount(order.getAmount());
        dto.setPatientName(order.getPatientName());
        dto.setPatientPhone(order.getPatientPhone());
        dto.setAppointmentTime(order.getAppointmentTime());
        dto.setActualServiceTime(order.getActualServiceTime());
        dto.setCompletionTime(order.getCompletionTime());
        dto.setCancelTime(order.getCancelTime());
        dto.setCancelReason(order.getCancelReason());
        dto.setNotes(order.getNotes());
        dto.setCreatedAt(order.getCreatedAt());
        if (order.getUser() != null) {
            dto.setUserId(order.getUser().getId());
            dto.setUserName(order.getUser().getName());
        }
        if (order.getService() != null) {
            dto.setServiceId(order.getService().getId());
            dto.setServiceName(order.getService().getName());
        }
        if (order.getCompanion() != null) {
            dto.setCompanionId(order.getCompanion().getId());
            dto.setCompanionName(order.getCompanion().getName());
        }
        if (order.getHospital() != null) {
            dto.setHospitalId(order.getHospital().getId());
            dto.setHospitalName(order.getHospital().getName());
        }
        if (order.getOrderStatus() != null) {
            dto.setOrderStatusId(order.getOrderStatus().getId());
            dto.setOrderStatusName(order.getOrderStatus().getName());
        }
        return dto;
    }

    public List<OrderAdminDTO> convertToOrderAdminDTOList(List<Order> orders) {
        return orders.stream()
                .map(this::convertToOrderAdminDTO)
                .collect(Collectors.toList());
    }

    public Map<String, Object> convertOrderToDetail(Order order) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", order.getId());
        detail.put("orderNo", order.getOrderNo());
        detail.put("amount", order.getAmount());
        detail.put("appointmentTime", order.getAppointmentTime() != null ? order.getAppointmentTime().format(DATE_FORMATTER) : null);
        detail.put("actualServiceTime", order.getActualServiceTime() != null ? order.getActualServiceTime().format(DATE_FORMATTER) : null);
        detail.put("paymentTime", order.getPaymentTime() != null ? order.getPaymentTime().format(DATE_FORMATTER) : null);
        detail.put("completionTime", order.getCompletionTime() != null ? order.getCompletionTime().format(DATE_FORMATTER) : null);
        detail.put("cancelTime", order.getCancelTime() != null ? order.getCancelTime().format(DATE_FORMATTER) : null);
        detail.put("cancelReason", order.getCancelReason());
        detail.put("notes", order.getNotes());
        detail.put("createdAt", order.getCreatedAt() != null ? order.getCreatedAt().format(DATE_FORMATTER) : null);

        if (order.getUser() != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", order.getUser().getId());
            userInfo.put("username", order.getUser().getUsername());
            userInfo.put("name", order.getUser().getName());
            userInfo.put("phone", order.getUser().getPhone());
            detail.put("user", userInfo);
        }

        if (order.getCompanion() != null) {
            Map<String, Object> companionInfo = new HashMap<>();
            companionInfo.put("id", order.getCompanion().getId());
            companionInfo.put("username", order.getCompanion().getUsername());
            companionInfo.put("name", order.getCompanion().getName());
            companionInfo.put("phone", order.getCompanion().getPhone());
            detail.put("companion", companionInfo);
        }

        if (order.getService() != null) {
            Map<String, Object> serviceInfo = new HashMap<>();
            serviceInfo.put("id", order.getService().getId());
            serviceInfo.put("name", order.getService().getName());
            serviceInfo.put("price", order.getService().getPrice());
            if (order.getService().getServiceType() != null) {
                serviceInfo.put("serviceType", order.getService().getServiceType().getName());
            }
            detail.put("service", serviceInfo);
        }

        if (order.getOrderStatus() != null) {
            Map<String, Object> statusInfo = new HashMap<>();
            statusInfo.put("id", order.getOrderStatus().getId());
            statusInfo.put("name", order.getOrderStatus().getName());
            detail.put("orderStatus", statusInfo);
        }

        return detail;
    }

    public List<Map<String, Object>> convertOrderToDetailList(List<Order> orders) {
        return orders.stream()
                .map(this::convertOrderToDetail)
                .collect(Collectors.toList());
    }

    public Map<String, Object> convertLoginLogToMap(LoginLog log) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", log.getId());
        map.put("username", log.getUsername());
        map.put("ipAddress", log.getIpAddress());
        map.put("userAgent", log.getUserAgent());
        map.put("loginTime", log.getLoginTime() != null ? log.getLoginTime().format(DATE_FORMATTER) : null);
        map.put("success", log.isSuccess());
        map.put("errorMessage", log.getErrorMessage());

        if (log.getUser() != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", log.getUser().getId());
            userInfo.put("username", log.getUser().getUsername());
            userInfo.put("name", log.getUser().getName());
            map.put("user", userInfo);
        }

        return map;
    }

    public List<Map<String, Object>> convertLoginLogToMapList(List<LoginLog> logs) {
        return logs.stream()
                .map(this::convertLoginLogToMap)
                .collect(Collectors.toList());
    }

    public Map<String, Object> convertFeedbackToDetail(Feedback feedback) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", feedback.getId());
        detail.put("type", feedback.getType());
        detail.put("content", feedback.getContent());
        detail.put("status", feedback.getStatus());
        detail.put("reply", feedback.getReply());
        detail.put("createdAt", feedback.getCreatedAt() != null ? feedback.getCreatedAt().format(DATE_FORMATTER) : null);
        detail.put("updatedAt", feedback.getUpdatedAt() != null ? feedback.getUpdatedAt().format(DATE_FORMATTER) : null);

        if (feedback.getUser() != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", feedback.getUser().getId());
            userInfo.put("username", feedback.getUser().getUsername());
            userInfo.put("name", feedback.getUser().getName());
            userInfo.put("phone", feedback.getUser().getPhone());
            detail.put("user", userInfo);
        }

        return detail;
    }

    public List<Map<String, Object>> convertFeedbackToDetailList(List<Feedback> feedbacks) {
        return feedbacks.stream()
                .map(this::convertFeedbackToDetail)
                .collect(Collectors.toList());
    }

    public Map<String, Object> convertEvaluationToDetail(Evaluation evaluation) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", evaluation.getId());
        detail.put("rating", evaluation.getRating());
        detail.put("comment", evaluation.getComment());
        detail.put("tags", evaluation.getTags());
        detail.put("createdAt", evaluation.getCreatedAt() != null ? evaluation.getCreatedAt().format(DATE_FORMATTER) : null);

        if (evaluation.getUser() != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", evaluation.getUser().getId());
            userInfo.put("username", evaluation.getUser().getUsername());
            userInfo.put("name", evaluation.getUser().getName());
            detail.put("user", userInfo);
        }

        if (evaluation.getOrder() != null) {
            Map<String, Object> orderInfo = new HashMap<>();
            orderInfo.put("id", evaluation.getOrder().getId());
            orderInfo.put("orderNo", evaluation.getOrder().getOrderNo());
            if (evaluation.getOrder().getService() != null) {
                orderInfo.put("serviceName", evaluation.getOrder().getService().getName());
            }
            detail.put("order", orderInfo);
        }

        return detail;
    }

    public List<Map<String, Object>> convertEvaluationToDetailList(List<Evaluation> evaluations) {
        return evaluations.stream()
                .map(this::convertEvaluationToDetail)
                .collect(Collectors.toList());
    }
}
