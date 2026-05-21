package com.example.backend.entity;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@Entity
@Table(name = "health_records")
public class HealthRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "blood_type")
    private String bloodType;

    @Column(name = "allergies")
    private String allergies; // 过敏史

    @Column(name = "chronic_diseases")
    private String chronicDiseases; // 慢性疾病

    @Column(name = "medications")
    private String medications; // 用药记录

    @Column(name = "emergency_contact")
    private String emergencyContact; // 紧急联系人

    @Column(name = "emergency_phone")
    private String emergencyPhone; // 紧急联系电话

    @Column(name = "notes")
    private String notes; // 其他备注

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "healthRecord")
    private Set<HealthCheckRecord> healthCheckRecords;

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