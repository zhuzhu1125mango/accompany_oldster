package com.example.backend.controller;

import com.example.backend.dto.ServiceDTO;
import com.example.backend.dto.ServiceTypeDTO;
import com.example.backend.dto.UserBriefDTO;
import com.example.backend.entity.ServiceEntity;
import com.example.backend.service.ServiceService;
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
@RequestMapping("/api/services")
public class ServiceController {

    private static final Logger logger = LoggerFactory.getLogger(ServiceController.class);

    private final ServiceService serviceService;

    @Autowired
    public ServiceController(ServiceService serviceService) {
        this.serviceService = serviceService;
    }

    @PostMapping
    public ResponseEntity<ServiceDTO> createService(@RequestBody ServiceDTO serviceDTO) {
        logger.info("创建服务: {}", serviceDTO.getName());
        try {
            ServiceEntity service = serviceService.createService(serviceDTO);
            ServiceDTO responseDTO = convertToDTO(service);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
        } catch (Exception e) {
            logger.error("创建服务失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceDTO> updateService(@PathVariable Long id, @RequestBody ServiceDTO serviceDTO) {
        logger.info("更新服务: {}", id);
        try {
            ServiceEntity service = serviceService.updateService(id, serviceDTO);
            ServiceDTO responseDTO = convertToDTO(service);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("更新服务失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteService(@PathVariable Long id) {
        logger.info("删除服务: {}", id);
        try {
            serviceService.deleteService(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("删除服务失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceDTO> getServiceById(@PathVariable Long id) {
        logger.info("根据ID获取服务: {}", id);
        try {
            ServiceEntity service = serviceService.getServiceById(id);
            ServiceDTO responseDTO = convertToDTO(service);
            return ResponseEntity.ok(responseDTO);
        } catch (Exception e) {
            logger.error("获取服务失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<ServiceDTO>> getAllServices() {
        logger.info("获取所有服务");
        try {
            List<ServiceEntity> services = serviceService.getAllServices();
            List<ServiceDTO> responseDTOs = services.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取服务列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/companion/{companionId}")
    public ResponseEntity<List<ServiceDTO>> getServicesByCompanionId(@PathVariable Long companionId) {
        logger.info("根据陪诊员ID获取服务: {}", companionId);
        try {
            List<ServiceEntity> services = serviceService.getServicesByCompanionId(companionId);
            List<ServiceDTO> responseDTOs = services.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取服务列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/service-type/{serviceTypeId}")
    public ResponseEntity<List<ServiceDTO>> getServicesByServiceTypeId(@PathVariable Long serviceTypeId) {
        logger.info("根据服务类型ID获取服务: {}", serviceTypeId);
        try {
            List<ServiceEntity> services = serviceService.getServicesByServiceTypeId(serviceTypeId);
            List<ServiceDTO> responseDTOs = services.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取服务列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/available")
    public ResponseEntity<List<ServiceDTO>> getAvailableServices() {
        logger.info("获取可用服务");
        try {
            List<ServiceEntity> services = serviceService.getAvailableServices();
            List<ServiceDTO> responseDTOs = services.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(responseDTOs);
        } catch (Exception e) {
            logger.error("获取可用服务列表失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/batch")
    public ResponseEntity<?> createServices(@RequestBody List<ServiceDTO> serviceDTOs) {
        logger.info("批量创建服务: 服务数量 {}", serviceDTOs.size());
        try {
            List<ServiceEntity> services = serviceService.createServices(serviceDTOs);
            List<ServiceDTO> responseDTOs = services.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(java.util.Map.of(
                "success", true,
                "message", "批量创建成功",
                "createdCount", responseDTOs.size(),
                "data", responseDTOs
            ));
        } catch (Exception e) {
            logger.error("批量创建服务失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(java.util.Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    private ServiceDTO convertToDTO(ServiceEntity service) {
        ServiceDTO dto = new ServiceDTO();
        BeanUtils.copyProperties(service, dto);

        // 设置服务类型ID和对象
        if (service.getServiceType() != null) {
            dto.setServiceTypeId(service.getServiceType().getId());
            ServiceTypeDTO serviceTypeDTO = new ServiceTypeDTO();
            BeanUtils.copyProperties(service.getServiceType(), serviceTypeDTO);
            dto.setServiceType(serviceTypeDTO);
        }

        // 设置陪诊员ID和对象
        if (service.getCompanion() != null) {
            dto.setCompanionId(service.getCompanion().getId());
            UserBriefDTO companionDTO = new UserBriefDTO();
            BeanUtils.copyProperties(service.getCompanion(), companionDTO);
            dto.setCompanion(companionDTO);
        }

        return dto;
    }
}