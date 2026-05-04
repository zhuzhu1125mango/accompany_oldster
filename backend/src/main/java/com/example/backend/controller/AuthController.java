package com.example.backend.controller;

import com.example.backend.dto.UserLoginDTO;
import com.example.backend.dto.UserRegisterDTO;
import com.example.backend.entity.User;
import com.example.backend.exception.LoginException;
import com.example.backend.exception.UserRegistrationException;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthController(AuthService authService, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        logger.info("收到用户注册请求: {}", registerDTO.getUsername());
        try {
            authService.register(registerDTO);
            Map<String, String> response = new HashMap<>();
            response.put("message", "注册成功");
            logger.info("用户注册请求处理成功: {}", registerDTO.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (UserRegistrationException e) {
            logger.error("用户注册请求处理失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            logger.error("用户注册请求处理失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "注册失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody UserLoginDTO loginDTO, HttpServletRequest request) {
        logger.info("收到用户登录请求: {}, 角色: {}", loginDTO.getUsername(), loginDTO.getRole());
        try {
            String token = authService.login(loginDTO, request);
            User user = userRepository.findByUsernameWithRoles(loginDTO.getUsername())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("email", user.getEmail());
            userMap.put("phone", user.getPhone());
            String roleName = user.getRoles().stream().findFirst().map(r -> r.getName()).orElse("");
            userMap.put("role", roleName);
            userMap.put("points", user.getPoints());
            userMap.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().toString() : null);
            response.put("user", userMap);
            logger.info("用户登录请求处理成功: {}, 角色: {}", loginDTO.getUsername(), loginDTO.getRole());
            return ResponseEntity.ok(response);
        } catch (LoginException e) {
            logger.error("用户登录请求处理失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        } catch (Exception e) {
            logger.error("用户登录请求处理失败: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "登录失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> profileData) {
        logger.info("更新用户个人信息");
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            if (profileData.containsKey("username")) {
                user.setUsername(profileData.get("username"));
            }
            if (profileData.containsKey("email")) {
                user.setEmail(profileData.get("email"));
            }
            if (profileData.containsKey("phone")) {
                user.setPhone(profileData.get("phone"));
            }
            
            userRepository.save(user);

            String roleName = user.getRoles().stream().findFirst().map(r -> r.getName()).orElse("");
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());
            response.put("phone", user.getPhone());
            response.put("role", roleName);
            response.put("points", user.getPoints());
            response.put("createdAt", user.getCreatedAt());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("更新个人信息失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "更新个人信息失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PutMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> passwordData) {
        logger.info("修改密码");
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");
            
            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "原密码不正确");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "密码修改成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("修改密码失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "修改密码失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
