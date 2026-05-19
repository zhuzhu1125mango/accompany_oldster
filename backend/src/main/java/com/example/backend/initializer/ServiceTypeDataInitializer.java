package com.example.backend.initializer;

import com.example.backend.entity.ServiceType;
import com.example.backend.service.ServiceTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(3)
@ConditionalOnProperty(name = "app.init.service-types.enabled", havingValue = "true", matchIfMissing = true)
public class ServiceTypeDataInitializer implements DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(ServiceTypeDataInitializer.class);

    private final ServiceTypeService serviceTypeService;

    @Autowired
    public ServiceTypeDataInitializer(ServiceTypeService serviceTypeService) {
        this.serviceTypeService = serviceTypeService;
    }

    @Override
    public void initialize() {
        logger.info("开始初始化服务类型数据...");

        if (serviceTypeService.count() > 0) {
            logger.info("服务类型数据已存在，跳过初始化");
            return;
        }

        List<ServiceType> serviceTypes = new ArrayList<>();

        ServiceType regular = new ServiceType();
        regular.setName("常规陪诊");
        regular.setDescription("普通医院陪诊服务");
        serviceTypes.add(regular);

        ServiceType specialist = new ServiceType();
        specialist.setName("专科陪诊");
        specialist.setDescription("特定专科陪诊服务");
        serviceTypes.add(specialist);

        ServiceType emergency = new ServiceType();
        emergency.setName("急诊陪诊");
        emergency.setDescription("紧急情况下的陪诊服务");
        serviceTypes.add(emergency);

        ServiceType longTerm = new ServiceType();
        longTerm.setName("长期护理");
        longTerm.setDescription("长期健康护理服务");
        serviceTypes.add(longTerm);

        serviceTypeService.initializeServiceTypes(serviceTypes);
        logger.info("服务类型数据初始化完成！");
    }

    @Override
    public String getInitializerName() {
        return "ServiceTypeDataInitializer";
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
