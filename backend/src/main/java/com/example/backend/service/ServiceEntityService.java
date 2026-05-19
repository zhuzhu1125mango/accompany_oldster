package com.example.backend.service;

import com.example.backend.entity.ServiceEntity;

import java.util.List;

public interface ServiceEntityService {
    ServiceEntity createService(ServiceEntity service);
    
    void initializeServices(List<ServiceEntity> services);
    
    long count();
    
    List<ServiceEntity> findAll();
}
