package com.example.backend.service;

import com.example.backend.dto.ServiceDTO;
import com.example.backend.entity.ServiceEntity;

import java.util.List;

public interface ServiceService {
    // 创建服务
    ServiceEntity createService(ServiceDTO serviceDTO);
    // 批量创建服务
    List<ServiceEntity> createServices(List<ServiceDTO> serviceDTOs);
    // 更新服务
    ServiceEntity updateService(Long id, ServiceDTO serviceDTO);
    // 删除服务
    void deleteService(Long id);
    // 根据ID查找服务
    ServiceEntity getServiceById(Long id);
    // 获取所有服务
    List<ServiceEntity> getAllServices();
    // 根据陪诊员查找服务
    List<ServiceEntity> getServicesByCompanionId(Long companionId);
    // 根据服务类型查找服务
    List<ServiceEntity> getServicesByServiceTypeId(Long serviceTypeId);
    // 获取可用服务
    List<ServiceEntity> getAvailableServices();
}