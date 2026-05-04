package com.example.backend.controller;

import com.example.backend.dto.ServiceTypeDTO;
import com.example.backend.entity.ServiceType;
import com.example.backend.service.ServiceTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/service-types")
public class ServiceTypeController {

    private static final Logger logger = LoggerFactory.getLogger(ServiceTypeController.class);

    private final ServiceTypeService serviceTypeService;

    @Autowired
    public ServiceTypeController(ServiceTypeService serviceTypeService) {
        this.serviceTypeService = serviceTypeService;
    }

    @PostMapping
    public ResponseEntity<ServiceTypeDTO> createServiceType(@RequestBody ServiceTypeDTO serviceTypeDTO) {
        logger.info("创建服务类型: {}", serviceTypeDTO.getName());
        try {
            ServiceType serviceType = serviceTypeService.createServiceType(serviceTypeDTO);
            ServiceTypeDTO responseDTO = new ServiceTypeDTO();
            BeanUtils.copyProperties(serviceType, responseDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
        } catch (Exception e) {
            logger.error("创建服务类型失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceTypeDTO> updateServiceType(@PathVariable Long id, @RequestBody ServiceTypeDTO serviceTypeDTO) {
        logger.info("更新服务类型: {}", id);
        try {
            ServiceType serviceType = serviceTypeService.updateServiceType(id, serviceTypeDTO);
            ServiceTypeDTO responseDTO = new ServiceTypeDTO();
            BeanUtils.copyProperties(serviceType, responseDTO);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("更新服务类型失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteServiceType(@PathVariable Long id) {
        logger.info("删除服务类型: {}", id);
        try {
            serviceTypeService.deleteServiceType(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("删除服务类型失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceTypeDTO> getServiceTypeById(@PathVariable Long id) {
        logger.info("根据ID获取服务类型: {}", id);
        try {
            ServiceType serviceType = serviceTypeService.getServiceTypeById(id);
            ServiceTypeDTO responseDTO = new ServiceTypeDTO();
            BeanUtils.copyProperties(serviceType, responseDTO);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("获取服务类型失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<ServiceTypeDTO>> getAllServiceTypes() {
        logger.info("获取所有服务类型");
        try {
            List<ServiceType> serviceTypes = serviceTypeService.getAllServiceTypes();
            List<ServiceTypeDTO> responseDTOs = serviceTypes.stream()
                    .map(serviceType -> {
                        ServiceTypeDTO dto = new ServiceTypeDTO();
                        BeanUtils.copyProperties(serviceType, dto);
                        return dto;
                    })
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取服务类型列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}