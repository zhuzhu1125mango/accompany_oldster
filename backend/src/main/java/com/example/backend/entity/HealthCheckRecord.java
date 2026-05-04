package com.example.backend.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "health_check_records")
public class HealthCheckRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "health_record_id", nullable = false)
    private HealthRecord healthRecord;

    @Column(name = "check_date", nullable = false)
    private LocalDateTime checkDate;

    @Column(name = "check_type", nullable = false)
    private String checkType; // 检查类型

    @Column(name = "result")
    private String result; // 检查结果

    @Column(name = "doctor_advice")
    private String doctorAdvice; // 医生建议

    @Column(name = "attachment_url")
    private String attachmentUrl; // 检查报告附件URL

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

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