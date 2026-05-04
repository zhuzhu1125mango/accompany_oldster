package com.example.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/test")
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
