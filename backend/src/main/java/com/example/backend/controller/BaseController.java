package com.example.backend.controller;

import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public abstract class BaseController {

    protected User getCurrentUser(Authentication auth, UserRepository userRepository) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new RuntimeException("用户未认证");
        }
        String username = auth.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    protected User getCurrentUser(UserRepository userRepository) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return getCurrentUser(auth, userRepository);
    }

    protected Long getAuthenticatedUserId(UserRepository userRepository) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new RuntimeException("用户未认证");
        }
        String username = auth.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return user.getId();
    }

    protected boolean isAdmin(User user) {
        return user.getRoles().stream()
                .anyMatch(role -> "community_admin".equals(role.getName()) || "system_admin".equals(role.getName()));
    }

    protected boolean isCompanion(User user) {
        return user.getRoles().stream()
                .anyMatch(role -> "companion".equals(role.getName()));
    }
}