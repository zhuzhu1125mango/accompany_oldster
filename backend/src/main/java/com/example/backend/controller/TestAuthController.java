package com.example.backend.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestAuthController {

    @GetMapping("/public")
    public String publicEndpoint() {
        return "这是一个公共接口，不需要认证";
    }

    @GetMapping("/protected")
    public String protectedEndpoint() {
        return "这是一个受保护的接口，需要认证";
    }

    @PreAuthorize("hasAuthority('elderly_user')")
    @GetMapping("/elderly")
    public String elderlyEndpoint() {
        return "这是老人用户专用接口";
    }

    @PreAuthorize("hasAuthority('companion')")
    @GetMapping("/companion")
    public String companionEndpoint() {
        return "这是陪诊员专用接口";
    }

    @PreAuthorize("hasAuthority('community_admin')")
    @GetMapping("/admin")
    public String adminEndpoint() {
        return "这是社区管理员专用接口";
    }
}
