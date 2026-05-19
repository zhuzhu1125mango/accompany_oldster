package com.example.backend.initializer;

import com.example.backend.entity.OrderStatus;
import com.example.backend.service.OrderStatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(2)
@ConditionalOnProperty(name = "app.init.order-statuses.enabled", havingValue = "true", matchIfMissing = true)
public class OrderStatusDataInitializer implements DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(OrderStatusDataInitializer.class);

    private final OrderStatusService orderStatusService;

    @Autowired
    public OrderStatusDataInitializer(OrderStatusService orderStatusService) {
        this.orderStatusService = orderStatusService;
    }

    @Override
    public void initialize() {
        logger.info("开始初始化订单状态数据...");

        if (orderStatusService.count() > 0) {
            logger.info("订单状态数据已存在，跳过初始化");
            return;
        }

        List<OrderStatus> statuses = new ArrayList<>();

        OrderStatus pending = new OrderStatus();
        pending.setName("待确认");
        pending.setDescription("订单已创建，等待确认");
        statuses.add(pending);

        OrderStatus confirmed = new OrderStatus();
        confirmed.setName("待服务");
        confirmed.setDescription("订单已确认，等待服务");
        statuses.add(confirmed);

        OrderStatus inService = new OrderStatus();
        inService.setName("服务中");
        inService.setDescription("陪诊服务进行中");
        statuses.add(inService);

        OrderStatus completed = new OrderStatus();
        completed.setName("已完成");
        completed.setDescription("陪诊服务已完成");
        statuses.add(completed);

        OrderStatus cancelled = new OrderStatus();
        cancelled.setName("已取消");
        cancelled.setDescription("订单已取消");
        statuses.add(cancelled);

        orderStatusService.initializeOrderStatuses(statuses);
        logger.info("订单状态数据初始化完成！");
    }

    @Override
    public String getInitializerName() {
        return "OrderStatusDataInitializer";
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
