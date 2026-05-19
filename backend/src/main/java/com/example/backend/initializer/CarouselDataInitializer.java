package com.example.backend.initializer;

import com.example.backend.entity.Carousel;
import com.example.backend.service.CarouselService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(7)
@ConditionalOnProperty(name = "app.init.carousels.enabled", havingValue = "true", matchIfMissing = true)
public class CarouselDataInitializer implements DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(CarouselDataInitializer.class);

    private final CarouselService carouselService;

    @Autowired
    public CarouselDataInitializer(CarouselService carouselService) {
        this.carouselService = carouselService;
    }

    @Override
    public void initialize() {
        logger.info("开始初始化轮播图数据...");

        if (carouselService.count() > 0) {
            logger.info("轮播图数据已存在，跳过初始化");
            return;
        }

        List<Carousel> carousels = new ArrayList<>();

        Carousel c1 = new Carousel();
        c1.setImageUrl("/carousels/carousel1.jpg");
        c1.setTitle("专业陪诊服务");
        c1.setDescription("为老年人提供专业、贴心的陪诊服务，让就医更加安心、便捷");
        c1.setLinkUrl("/services");
        c1.setSortOrder(1);
        c1.setEnabled(true);
        carousels.add(c1);

        Carousel c2 = new Carousel();
        c2.setImageUrl("/carousels/carousel2.jpg");
        c2.setTitle("关爱老人健康");
        c2.setDescription("关注老年人健康，让生活更美好");
        c2.setLinkUrl("/services");
        c2.setSortOrder(2);
        c2.setEnabled(true);
        carousels.add(c2);

        Carousel c3 = new Carousel();
        c3.setImageUrl("/carousels/carousel3.jpg");
        c3.setTitle("优质医疗资源");
        c3.setDescription("连接优质医疗资源，守护老人健康");
        c3.setLinkUrl("/hospitals");
        c3.setSortOrder(3);
        c3.setEnabled(true);
        carousels.add(c3);

        Carousel c4 = new Carousel();
        c4.setImageUrl("/carousels/carousel4.jpg");
        c4.setTitle("全程贴心陪伴");
        c4.setDescription("从挂号到取药，全程专业陪伴");
        c4.setLinkUrl("/services");
        c4.setSortOrder(4);
        c4.setEnabled(true);
        carousels.add(c4);

        carouselService.initializeCarousels(carousels);
        logger.info("轮播图数据初始化完成！");
    }

    @Override
    public String getInitializerName() {
        return "CarouselDataInitializer";
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
