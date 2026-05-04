package com.example.backend.repository;

import com.example.backend.entity.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceTypeRepository extends JpaRepository<ServiceType, Long> {
    // 根据服务类型名称查找
    ServiceType findByName(String name);
}