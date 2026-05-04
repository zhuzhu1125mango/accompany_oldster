package com.example.backend.service;

import com.example.backend.dto.ServiceTypeDTO;
import com.example.backend.entity.ServiceType;

import java.util.List;

public interface ServiceTypeService {
    // 创建服务类型
    ServiceType createServiceType(ServiceTypeDTO serviceTypeDTO);
    // 更新服务类型
    ServiceType updateServiceType(Long id, ServiceTypeDTO serviceTypeDTO);
    // 删除服务类型
    void deleteServiceType(Long id);
    // 根据ID查找服务类型
    ServiceType getServiceTypeById(Long id);
    // 获取所有服务类型
    List<ServiceType> getAllServiceTypes();
}