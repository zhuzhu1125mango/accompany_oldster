package com.example.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderCreateDTO {
    @NotNull(message = "服务ID不能为空")
    private Long serviceId;
    
    private Integer quantity;
    
    private Double totalAmount;
    
    @NotNull(message = "预约时间不能为空")
    private LocalDateTime appointmentTime;
    
    private String notes;
    
    private Long companionId;
    
    private Long hospitalId;
    
    @NotBlank(message = "就诊人姓名不能为空")
    private String patientName;
    
    @NotBlank(message = "就诊人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String patientPhone;
    
    @Pattern(regexp = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dXx]$", message = "身份证号格式不正确")
    private String patientIdCard;
}