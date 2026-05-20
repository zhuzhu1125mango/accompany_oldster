package com.example.backend.controller;

import com.example.backend.dto.UserLoginDTO;
import com.example.backend.dto.UserRegisterDTO;
import com.example.backend.entity.User;
import com.example.backend.exception.LoginException;
import com.example.backend.exception.UserRegistrationException;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.AuthService;
import com.example.backend.service.TokenBlacklistService;
import com.example.backend.util.JwtUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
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

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenBlacklistService tokenBlacklistService;
    private final JwtUtil jwtUtil;

    @Autowired
    public AuthController(AuthService authService, UserRepository userRepository,
                          PasswordEncoder passwordEncoder, TokenBlacklistService tokenBlacklistService,
                          JwtUtil jwtUtil) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenBlacklistService = tokenBlacklistService;
        this.jwtUtil = jwtUtil;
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
    public ResponseEntity<?> login(@Valid @RequestBody UserLoginDTO loginDTO,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        logger.info("收到用户登录请求: {}, 角色: {}", loginDTO.getUsername(), loginDTO.getRole());
        try {
            String token = authService.login(loginDTO, request);
            User user = userRepository.findByUsernameWithRoles(loginDTO.getUsername())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            Cookie jwtCookie = new Cookie("JWT-TOKEN", token);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false);
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge((int) Duration.ofHours(1).getSeconds());
            applySameSite(jwtCookie, "Lax");
            response.addCookie(jwtCookie);

            Map<String, Object> responseBody = new HashMap<>();
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("name", user.getName());
            userMap.put("email", user.getEmail());
            userMap.put("phone", user.getPhone());
            String roleName = user.getRoles().stream().findFirst().map(r -> r.getName()).orElse("");
            userMap.put("role", roleName);
            userMap.put("points", user.getPoints());
            userMap.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().toString() : null);
            responseBody.put("user", userMap);
            logger.info("用户登录请求处理成功: {}, 角色: {}", loginDTO.getUsername(), loginDTO.getRole());
            return ResponseEntity.ok(responseBody);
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

    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getProfile() {
        logger.info("获取用户个人信息");
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userRepository.findByUsernameWithRoles(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            String roleName = user.getRoles().stream().findFirst().map(r -> r.getName()).orElse("");
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("username", user.getUsername());
            response.put("name", user.getName());
            response.put("email", user.getEmail());
            response.put("phone", user.getPhone());
            response.put("address", user.getAddress());
            response.put("age", user.getAge());
            response.put("gender", user.getGender());
            response.put("role", roleName);
            response.put("points", user.getPoints());
            response.put("createdAt", user.getCreatedAt());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取个人信息失败: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "获取个人信息失败: " + e.getMessage()));
        }
    }

    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> profileData) {
        logger.info("更新用户个人信息");
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userRepository.findByUsernameWithRoles(username)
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
            User user = userRepository.findByUsernameWithRoles(username)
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

    @GetMapping("/companions")
    public ResponseEntity<?> getCompanions() {
        logger.info("获取陪诊员列表");
        try {
            List<User> companions = userRepository.findAllCompanions();
            List<Map<String, Object>> companionList = companions.stream()
                    .map(user -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", user.getId());
                        map.put("username", user.getUsername());
                        map.put("name", user.getName());
                        map.put("phone", user.getPhone());
                        map.put("email", user.getEmail());
                        return map;
                    })
                    .collect(Collectors.toList());
            return ResponseEntity.ok(companionList);
        } catch (Exception e) {
            logger.error("获取陪诊员列表失败: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "获取陪诊员列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/logout")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> logout(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                    HttpServletRequest request,
                                    HttpServletResponse response) {
        logger.info("用户登出");
        try {
            String token = null;

            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                token = authorizationHeader.replace("Bearer ", "");
            }

            if (token == null) {
                Cookie[] cookies = request.getCookies();
                if (cookies != null) {
                    for (Cookie cookie : cookies) {
                        if ("JWT-TOKEN".equals(cookie.getName())) {
                            token = cookie.getValue();
                            break;
                        }
                    }
                }
            }

            if (token != null && !token.isEmpty()) {
                try {
                    Instant expiresAt = jwtUtil.extractClaims(token).getExpiration().toInstant();
                    tokenBlacklistService.blacklistToken(token, expiresAt);
                } catch (Exception ex) {
                    logger.warn("登出时处理 token 失败: {}", ex.getMessage());
                }
            }

            Cookie jwtCookie = new Cookie("JWT-TOKEN", "");
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false);
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge(0);
            applySameSite(jwtCookie, "Lax");
            response.addCookie(jwtCookie);

            SecurityContextHolder.clearContext();
            return ResponseEntity.ok(Map.of("message", "登出成功"));
        } catch (Exception e) {
            logger.error("登出失败: {}", e.getMessage());
            return ResponseEntity.ok(Map.of("message", "登出成功"));
        }
    }

    private String mapRoleNameToChinese(String roleName) {
        return switch (roleName) {
            case "system_admin" -> "系统管理员";
            case "community_admin" -> "社区管理员";
            case "elderly_user" -> "老人用户";
            case "companion" -> "陪诊员";
            default -> roleName;
        };
    }

    private void applySameSite(Cookie cookie, String sameSite) {
        try {
            java.lang.reflect.Method setSameSiteMethod = Cookie.class.getMethod("setSameSite", String.class);
            setSameSiteMethod.invoke(cookie, sameSite);
        } catch (Exception e) {
            logger.debug("Cookie.setSameSite not supported, skipping");
        }
    }
}
