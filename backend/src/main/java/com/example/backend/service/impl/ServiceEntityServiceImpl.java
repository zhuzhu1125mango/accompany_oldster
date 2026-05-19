package com.example.backend.service.impl;

import com.example.backend.entity.ServiceEntity;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.service.ServiceEntityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ServiceEntityServiceImpl implements ServiceEntityService {

    private final ServiceRepository serviceRepository;

    @Autowired
    public ServiceEntityServiceImpl(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    @Override
    public ServiceEntity createService(ServiceEntity service) {
        return serviceRepository.save(service);
    }

    @Override
    public void initializeServices(List<ServiceEntity> services) {
        List<ServiceEntity> existingServices = serviceRepository.findAll();
        if (existingServices.isEmpty()) {
            for (ServiceEntity service : services) {
                serviceRepository.save(service);
            }
        }
    }

    @Override
    public long count() {
        return serviceRepository.count();
    }

    @Override
    public List<ServiceEntity> findAll() {
        return serviceRepository.findAll();
    }
}
