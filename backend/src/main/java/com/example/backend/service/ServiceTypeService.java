package com.example.backend.service;

import com.example.backend.dto.ServiceTypeDTO;
import com.example.backend.entity.ServiceType;

import java.util.List;
import java.util.Optional;

public interface ServiceTypeService {
    ServiceType createServiceType(ServiceTypeDTO serviceTypeDTO);
    
    void initializeServiceTypes(List<ServiceType> serviceTypes);
    
    long count();
    
    Optional<ServiceType> findByName(String name);
    
    List<ServiceType> findAll();
    
    ServiceType getServiceTypeById(Long id);
    
    ServiceType updateServiceType(Long id, ServiceTypeDTO serviceTypeDTO);
    
    void deleteServiceType(Long id);
    
    List<ServiceType> getAllServiceTypes();
}
