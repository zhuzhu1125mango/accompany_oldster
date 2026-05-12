package com.example.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 调试用测试接口，仅在 dev profile 下可用。
 * 【安全修复】已添加 @Profile("dev") 注解，生产环境此接口完全不可访问。
 * 此类不包含敏感业务逻辑，仅用于开发阶段数据库连通性验证。
 */
@RestController
@RequestMapping("/test")
@Profile("dev")
public class TestController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/db-connection")
    public String testDbConnection() {
        try {
            List<Map<String, Object>> result = jdbcTemplate.queryForList("SELECT 1 as test");
            if (result != null && !result.isEmpty()) {
                return "数据库连接成功！";
            } else {
                return "数据库连接失败：查询结果为空";
            }
        } catch (Exception e) {
            return "数据库连接失败：" + e.getMessage();
        }
    }
}
