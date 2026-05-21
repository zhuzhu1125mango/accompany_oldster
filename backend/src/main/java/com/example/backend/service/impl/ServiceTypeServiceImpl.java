package com.example.backend.service.impl;

import com.example.backend.dto.ServiceTypeDTO;
import com.example.backend.entity.ServiceType;
import com.example.backend.repository.ServiceTypeRepository;
import com.example.backend.service.ServiceTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ServiceTypeServiceImpl implements ServiceTypeService {

    private final ServiceTypeRepository serviceTypeRepository;

    @Autowired
    public ServiceTypeServiceImpl(ServiceTypeRepository serviceTypeRepository) {
        this.serviceTypeRepository = serviceTypeRepository;
    }

    @Override
    public ServiceType createServiceType(ServiceTypeDTO serviceTypeDTO) {
        if (serviceTypeRepository.findByName(serviceTypeDTO.getName()).isPresent()) {
            throw new RuntimeException("服务类型已存在: " + serviceTypeDTO.getName());
        }
        ServiceType serviceType = new ServiceType();
        serviceType.setName(serviceTypeDTO.getName());
        serviceType.setDescription(serviceTypeDTO.getDescription());
        return serviceTypeRepository.save(serviceType);
    }

    @Override
    public void initializeServiceTypes(List<ServiceType> serviceTypes) {
        for (ServiceType serviceType : serviceTypes) {
            if (serviceTypeRepository.findByName(serviceType.getName()).isEmpty()) {
                serviceTypeRepository.save(serviceType);
            }
        }
    }

    @Override
    public long count() {
        return serviceTypeRepository.count();
    }

    @Override
    public Optional<ServiceType> findByName(String name) {
        return serviceTypeRepository.findByName(name);
    }

    @Override
    public List<ServiceType> findAll() {
        return serviceTypeRepository.findAll();
    }
    
    @Override
    public ServiceType getServiceTypeById(Long id) {
        return serviceTypeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("服务类型不存在: " + id));
    }
    
    @Override
    public ServiceType updateServiceType(Long id, ServiceTypeDTO serviceTypeDTO) {
        ServiceType serviceType = getServiceTypeById(id);
        if (serviceTypeDTO.getName() != null) {
            serviceType.setName(serviceTypeDTO.getName());
        }
        if (serviceTypeDTO.getDescription() != null) {
            serviceType.setDescription(serviceTypeDTO.getDescription());
        }
        return serviceTypeRepository.save(serviceType);
    }
    
    @Override
    public void deleteServiceType(Long id) {
        ServiceType serviceType = getServiceTypeById(id);
        serviceTypeRepository.delete(serviceType);
    }
    
    @Override
    public List<ServiceType> getAllServiceTypes() {
        return serviceTypeRepository.findAll();
    }
}
