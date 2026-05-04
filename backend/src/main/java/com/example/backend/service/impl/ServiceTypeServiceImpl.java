package com.example.backend.service.impl;

import com.example.backend.dto.ServiceTypeDTO;
import com.example.backend.entity.ServiceType;
import com.example.backend.repository.ServiceTypeRepository;
import com.example.backend.service.ServiceTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceTypeServiceImpl implements ServiceTypeService {

    private static final Logger logger = LoggerFactory.getLogger(ServiceTypeServiceImpl.class);

    private final ServiceTypeRepository serviceTypeRepository;

    @Autowired
    public ServiceTypeServiceImpl(ServiceTypeRepository serviceTypeRepository) {
        this.serviceTypeRepository = serviceTypeRepository;
    }

    @Override
    public ServiceType createServiceType(ServiceTypeDTO serviceTypeDTO) {
        logger.info("创建服务类型: {}", serviceTypeDTO.getName());
        try {
            ServiceType serviceType = new ServiceType();
            BeanUtils.copyProperties(serviceTypeDTO, serviceType);
            return serviceTypeRepository.save(serviceType);
        } catch (Exception e) {
            logger.error("创建服务类型失败: {}", e.getMessage());
            throw new RuntimeException("创建服务类型失败: " + e.getMessage());
        }
    }

    @Override
    public ServiceType updateServiceType(Long id, ServiceTypeDTO serviceTypeDTO) {
        logger.info("更新服务类型: {}", id);
        try {
            ServiceType serviceType = serviceTypeRepository.findById(id).orElseThrow(() -> new RuntimeException("服务类型不存在"));
            BeanUtils.copyProperties(serviceTypeDTO, serviceType);
            return serviceTypeRepository.save(serviceType);
        } catch (Exception e) {
            logger.error("更新服务类型失败: {}", e.getMessage());
            throw new RuntimeException("更新服务类型失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteServiceType(Long id) {
        logger.info("删除服务类型: {}", id);
        try {
            serviceTypeRepository.deleteById(id);
        } catch (Exception e) {
            logger.error("删除服务类型失败: {}", e.getMessage());
            throw new RuntimeException("删除服务类型失败: " + e.getMessage());
        }
    }

    @Override
    public ServiceType getServiceTypeById(Long id) {
        logger.info("根据ID获取服务类型: {}", id);
        return serviceTypeRepository.findById(id).orElseThrow(() -> new RuntimeException("服务类型不存在"));
    }

    @Override
    public List<ServiceType> getAllServiceTypes() {
        logger.info("获取所有服务类型");
        return serviceTypeRepository.findAll();
    }
}