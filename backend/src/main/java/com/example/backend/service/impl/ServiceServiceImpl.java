package com.example.backend.service.impl;

import com.example.backend.dto.ServiceDTO;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.ServiceType;
import com.example.backend.entity.User;
import com.example.backend.repository.ServiceRepository;
import com.example.backend.repository.ServiceTypeRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.ServiceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceServiceImpl implements ServiceService {

    private static final Logger logger = LoggerFactory.getLogger(ServiceServiceImpl.class);

    private final ServiceRepository serviceRepository;
    private final ServiceTypeRepository serviceTypeRepository;
    private final UserRepository userRepository;

    @Autowired
    public ServiceServiceImpl(ServiceRepository serviceRepository, ServiceTypeRepository serviceTypeRepository, UserRepository userRepository) {
        this.serviceRepository = serviceRepository;
        this.serviceTypeRepository = serviceTypeRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ServiceEntity createService(ServiceDTO serviceDTO) {
        logger.info("创建服务: {}", serviceDTO.getName());
        try {
            ServiceEntity service = new ServiceEntity();
            BeanUtils.copyProperties(serviceDTO, service);

            // 关联服务类型
            if (serviceDTO.getServiceTypeId() != null) {
                ServiceType serviceType = serviceTypeRepository.findById(serviceDTO.getServiceTypeId())
                        .orElseThrow(() -> new RuntimeException("服务类型不存在"));
                service.setServiceType(serviceType);
            }

            // 关联陪诊员
            if (serviceDTO.getCompanionId() != null) {
                User companion = userRepository.findById(serviceDTO.getCompanionId())
                        .orElseThrow(() -> new RuntimeException("陪诊员不存在"));
                service.setCompanion(companion);
            }

            return serviceRepository.save(service);
        } catch (Exception e) {
            logger.error("创建服务失败: {}", e.getMessage());
            throw new RuntimeException("创建服务失败: " + e.getMessage());
        }
    }

    @Override
    public ServiceEntity updateService(Long id, ServiceDTO serviceDTO) {
        logger.info("更新服务: {}", id);
        try {
            ServiceEntity service = serviceRepository.findById(id).orElseThrow(() -> new RuntimeException("服务不存在"));
            BeanUtils.copyProperties(serviceDTO, service);

            // 关联服务类型
            if (serviceDTO.getServiceTypeId() != null) {
                ServiceType serviceType = serviceTypeRepository.findById(serviceDTO.getServiceTypeId())
                        .orElseThrow(() -> new RuntimeException("服务类型不存在"));
                service.setServiceType(serviceType);
            }

            // 关联陪诊员
            if (serviceDTO.getCompanionId() != null) {
                User companion = userRepository.findById(serviceDTO.getCompanionId())
                        .orElseThrow(() -> new RuntimeException("陪诊员不存在"));
                service.setCompanion(companion);
            }

            return serviceRepository.save(service);
        } catch (Exception e) {
            logger.error("更新服务失败: {}", e.getMessage());
            throw new RuntimeException("更新服务失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteService(Long id) {
        logger.info("删除服务: {}", id);
        try {
            serviceRepository.deleteById(id);
        } catch (Exception e) {
            logger.error("删除服务失败: {}", e.getMessage());
            throw new RuntimeException("删除服务失败: " + e.getMessage());
        }
    }

    @Override
    public ServiceEntity getServiceById(Long id) {
        logger.info("根据ID获取服务: {}", id);
        return serviceRepository.findByIdWithDetails(id).orElseThrow(() -> new RuntimeException("服务不存在"));
    }

    @Override
    public List<ServiceEntity> getAllServices() {
        logger.info("获取所有服务");
        return serviceRepository.findAllWithDetails();
    }

    @Override
    public List<ServiceEntity> getServicesByCompanionId(Long companionId) {
        logger.info("根据陪诊员ID获取服务: {}", companionId);
        return serviceRepository.findByCompanionIdWithDetails(companionId);
    }

    @Override
    public List<ServiceEntity> getServicesByServiceTypeId(Long serviceTypeId) {
        logger.info("根据服务类型ID获取服务: {}", serviceTypeId);
        return serviceRepository.findByServiceTypeIdWithDetails(serviceTypeId);
    }

    @Override
    public List<ServiceEntity> getAvailableServices() {
        logger.info("获取可用服务");
        return serviceRepository.findAllWithDetails().stream()
                .filter(s -> s.getStatus() != null && s.getStatus() == 1)
                .toList();
    }

    @Override
    public List<ServiceEntity> createServices(List<ServiceDTO> serviceDTOs) {
        logger.info("批量创建服务: 服务数量 {}", serviceDTOs.size());
        if (serviceDTOs.isEmpty()) {
            throw new RuntimeException("服务列表不能为空");
        }
        if (serviceDTOs.size() > 100) {
            throw new RuntimeException("单次批量创建服务数量不能超过100条");
        }
        
        try {
            List<ServiceEntity> services = serviceDTOs.stream()
                    .map(this::createService)
                    .toList();
            logger.info("批量创建服务成功，共创建 {} 条服务", services.size());
            return services;
        } catch (Exception e) {
            logger.error("批量创建服务失败: {}", e.getMessage());
            throw new RuntimeException("批量创建服务失败: " + e.getMessage());
        }
    }
}