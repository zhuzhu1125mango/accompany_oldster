package com.example.backend.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_no", nullable = false, unique = true)
    private String orderNo; // 订单编号

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // 下单用户（老人）

    @ManyToOne
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceEntity service;

    @ManyToOne
    @JoinColumn(name = "companion_id", nullable = true)
    private User companion; // 陪诊员

    @ManyToOne
    @JoinColumn(name = "hospital_id", nullable = true)
    private Hospital hospital; // 就诊医院

    @ManyToOne
    @JoinColumn(name = "order_status_id", nullable = false)
    private OrderStatus orderStatus;

    @Column(name = "amount", nullable = false)
    private Double amount; // 订单金额

    @Column(name = "patient_name", nullable = false)
    private String patientName; // 就诊人姓名

    @Column(name = "patient_phone", nullable = false)
    private String patientPhone; // 就诊人电话

    @Column(name = "patient_id_card")
    private String patientIdCard; // 就诊人身份证号

    @Column(name = "appointment_time", nullable = false)
    private LocalDateTime appointmentTime; // 预约时间

    @Column(name = "actual_service_time")
    private LocalDateTime actualServiceTime; // 实际服务时间

    @Column(name = "payment_time")
    private LocalDateTime paymentTime; // 支付时间

    @Column(name = "completion_time")
    private LocalDateTime completionTime; // 完成时间

    @Column(name = "cancel_time")
    private LocalDateTime cancelTime; // 取消时间

    @Column(name = "cancel_reason")
    private String cancelReason; // 取消原因

    @Column(name = "notes")
    private String notes; // 备注

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

     @Version
    @Column(name = "version")
    private Long version;

    @OneToOne(mappedBy = "order")
    private Evaluation evaluation;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}