package com.example.backend.initializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(Integer.MAX_VALUE)
public class InitializationCoordinator implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(InitializationCoordinator.class);

    private final List<DataInitializer> initializers;

    @Autowired
    public InitializationCoordinator(List<DataInitializer> initializers) {
        this.initializers = initializers;
    }

    @Override
    public void run(String... args) {
        logger.info("========================================");
        logger.info("开始执行数据初始化...");
        logger.info("共发现 {} 个初始化器", initializers.size());
        logger.info("========================================");

        int successCount = 0;
        int failureCount = 0;
        int skippedCount = 0;

        for (DataInitializer initializer : initializers) {
            try {
                if (!initializer.isEnabled()) {
                    logger.info("跳过初始化器: {} (已禁用)", initializer.getInitializerName());
                    skippedCount++;
                    continue;
                }

                logger.info("执行初始化器: {}", initializer.getInitializerName());
                initializer.initialize();
                logger.info("初始化器执行成功: {}", initializer.getInitializerName());
                successCount++;

            } catch (Exception e) {
                logger.error("初始化器执行失败: {}, 错误: {}",
                    initializer.getInitializerName(), e.getMessage(), e);
                failureCount++;
            }
        }

        logger.info("========================================");
        logger.info("数据初始化完成！成功: {}, 失败: {}, 跳过: {}",
            successCount, failureCount, skippedCount);
        logger.info("========================================");

        if (failureCount > 0) {
            logger.error("数据初始化过程中发生错误，请检查日志");
        }
    }
}
