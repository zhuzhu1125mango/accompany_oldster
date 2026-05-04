package com.example.backend.repository;

import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {
    // 根据陪诊员查找服务
    List<ServiceEntity> findByCompanion(User companion);
    // 根据服务状态查找服务
    List<ServiceEntity> findByStatus(Integer status);
    // 根据服务类型查找服务
    List<ServiceEntity> findByServiceType_Id(Long serviceTypeId);
}