package com.example.backend.initializer;

import com.example.backend.entity.Hospital;
import com.example.backend.service.HospitalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(4)
@ConditionalOnProperty(name = "app.init.hospitals.enabled", havingValue = "true", matchIfMissing = true)
public class HospitalDataInitializer implements DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(HospitalDataInitializer.class);

    private final HospitalService hospitalService;

    @Autowired
    public HospitalDataInitializer(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    @Override
    public void initialize() {
        logger.info("开始初始化医院数据...");

        if (hospitalService.count() > 0) {
            logger.info("医院数据已存在，跳过初始化");
            return;
        }

        List<Hospital> hospitals = new ArrayList<>();

        Hospital h1 = new Hospital();
        h1.setName("第一人民医院");
        h1.setAddress("市中心区健康路100号");
        h1.setLevel("三级甲等");
        h1.setPhone("010-12345678");
        hospitals.add(h1);

        Hospital h2 = new Hospital();
        h2.setName("中医院");
        h2.setAddress("城东新区文化路88号");
        h2.setLevel("三级甲等");
        h2.setPhone("010-23456789");
        hospitals.add(h2);

        Hospital h3 = new Hospital();
        h3.setName("妇幼保健院");
        h3.setAddress("城南区幸福大道66号");
        h3.setLevel("三级乙等");
        h3.setPhone("010-34567890");
        hospitals.add(h3);

        Hospital h4 = new Hospital();
        h4.setName("康复医院");
        h4.setAddress("城西区建设街33号");
        h4.setLevel("二级甲等");
        h4.setPhone("010-45678901");
        hospitals.add(h4);

        Hospital h5 = new Hospital();
        h5.setName("协和医院");
        h5.setAddress("城北区科技路99号");
        h5.setLevel("三级甲等");
        h5.setPhone("010-56789012");
        hospitals.add(h5);

        hospitalService.initializeHospitals(hospitals);
        logger.info("医院数据初始化完成！");
    }

    @Override
    public String getInitializerName() {
        return "HospitalDataInitializer";
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
