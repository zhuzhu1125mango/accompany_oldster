package com.example.backend.initializer;

import com.example.backend.entity.ServiceEntity;
import com.example.backend.entity.ServiceType;
import com.example.backend.entity.User;
import com.example.backend.service.ServiceEntityService;
import com.example.backend.service.ServiceTypeService;
import com.example.backend.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(6)
@ConditionalOnProperty(name = "app.init.services.enabled", havingValue = "true", matchIfMissing = true)
public class ServiceDataInitializer implements DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(ServiceDataInitializer.class);

    private final ServiceEntityService serviceEntityService;
    private final UserService userService;
    private final ServiceTypeService serviceTypeService;

    @Autowired
    public ServiceDataInitializer(ServiceEntityService serviceEntityService,
                                  UserService userService,
                                  ServiceTypeService serviceTypeService) {
        this.serviceEntityService = serviceEntityService;
        this.userService = userService;
        this.serviceTypeService = serviceTypeService;
    }

    @Override
    public void initialize() {
        logger.info("开始初始化服务数据...");

        if (serviceEntityService.count() > 0) {
            logger.info("服务数据已存在，跳过初始化");
            return;
        }

        User companion = userService.findByUsername("companion1");
        if (companion == null) {
            logger.warn("找不到陪诊员用户，无法初始化服务！");
            return;
        }

        ServiceType regularType = serviceTypeService.findByName("常规陪诊").orElse(null);
        ServiceType specialistType = serviceTypeService.findByName("专科陪诊").orElse(null);
        ServiceType emergencyType = serviceTypeService.findByName("急诊陪诊").orElse(null);
        ServiceType longTermType = serviceTypeService.findByName("长期护理").orElse(null);

        List<ServiceEntity> services = new ArrayList<>();

        ServiceEntity s1 = new ServiceEntity();
        s1.setServiceType(regularType);
        s1.setCompanion(companion);
        s1.setName("全程陪诊服务");
        s1.setDescription("提供医院就诊全程陪同服务，包括挂号、候诊、就诊、检查、取药等环节，专业陪诊员全程陪同，解决老人就医难题。");
        s1.setPrice(299.00);
        s1.setDuration(240);
        s1.setStatus(1);
        services.add(s1);

        ServiceEntity s2 = new ServiceEntity();
        s2.setServiceType(regularType);
        s2.setCompanion(companion);
        s2.setName("半日陪诊服务");
        s2.setDescription("半天时间的陪诊服务，适合简单门诊就医，包括挂号、就诊、取药等基础环节。");
        s2.setPrice(169.00);
        s2.setDuration(240);
        s2.setStatus(1);
        services.add(s2);

        ServiceEntity s3 = new ServiceEntity();
        s3.setServiceType(specialistType);
        s3.setCompanion(companion);
        s3.setName("专科陪诊-心内科");
        s3.setDescription("针对心血管疾病的专业陪诊服务，配备有相关科室经验的陪诊人员。");
        s3.setPrice(399.00);
        s3.setDuration(180);
        s3.setStatus(1);
        services.add(s3);

        ServiceEntity s4 = new ServiceEntity();
        s4.setServiceType(specialistType);
        s4.setCompanion(companion);
        s4.setName("专科陪诊-神经内科");
        s4.setDescription("针对神经系统疾病的专业陪诊服务。");
        s4.setPrice(399.00);
        s4.setDuration(180);
        s4.setStatus(1);
        services.add(s4);

        ServiceEntity s5 = new ServiceEntity();
        s5.setServiceType(emergencyType);
        s5.setCompanion(companion);
        s5.setName("急诊陪诊服务");
        s5.setDescription("24小时急诊陪诊服务，紧急情况下的快速响应陪诊。");
        s5.setPrice(599.00);
        s5.setDuration(120);
        s5.setStatus(1);
        services.add(s5);

        ServiceEntity s6 = new ServiceEntity();
        s6.setServiceType(longTermType);
        s6.setCompanion(companion);
        s6.setName("一周护理计划");
        s6.setDescription("连续7天的陪诊护理服务，适合术后恢复或长期治疗。");
        s6.setPrice(1999.00);
        s6.setDuration(10080);
        s6.setStatus(1);
        services.add(s6);

        serviceEntityService.initializeServices(services);
        logger.info("服务数据初始化完成！");
    }

    @Override
    public String getInitializerName() {
        return "ServiceDataInitializer";
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
