package com.example.backend.service;

import com.example.backend.dto.UserLoginDTO;
import com.example.backend.dto.UserRegisterDTO;
import com.example.backend.entity.LoginLog;
import com.example.backend.entity.Role;
import com.example.backend.entity.User;
import com.example.backend.repository.LoginLogRepository;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private AuthService authService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private LoginLogRepository loginLogRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(userRepository, roleRepository, loginLogRepository, passwordEncoder, jwtUtil);
    }

    @Test
    void testRegisterSuccess() {
        // 准备测试数据
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setUsername("testuser");
        registerDTO.setPassword("password123");
        registerDTO.setName("测试用户");
        registerDTO.setPhone("13800138000");
        registerDTO.setRoleName("elderly_user");

        Role role = new Role();
        role.setId(1L);
        role.setName("elderly_user");

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("encodedPassword");

        // 模拟方法调用
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByPhone("13800138000")).thenReturn(false);
        when(roleRepository.findByName("elderly_user")).thenReturn(role);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // 执行测试
        User result = authService.register(registerDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void testRegisterUsernameExists() {
        // 准备测试数据
        UserRegisterDTO registerDTO = new UserRegisterDTO();
        registerDTO.setUsername("testuser");
        registerDTO.setPassword("password123");
        registerDTO.setName("测试用户");
        registerDTO.setPhone("13800138000");

        // 模拟方法调用
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // 执行测试并验证异常
        assertThrows(RuntimeException.class, () -> authService.register(registerDTO));
    }

    @Test
    void testLoginSuccess() {
        // 准备测试数据
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("password123");
        loginDTO.setRole("elderly_user");

        Role role = new Role();
        role.setId(1L);
        role.setName("elderly_user");

        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("encodedPassword");
        user.setStatus(1);
        user.setRoles(roles);

        LoginLog savedLog = new LoginLog();

        // 模拟方法调用
        when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("testuser", "elderly_user")).thenReturn("test-token");
        when(request.getHeader("User-Agent")).thenReturn("Mozilla/5.0");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(loginLogRepository.countByUsernameAndSuccessFalseAndLoginTimeAfter(anyString(), any())).thenReturn(0L);
        when(loginLogRepository.save(any(LoginLog.class))).thenReturn(savedLog);

        // 执行测试
        String token = authService.login(loginDTO, request);

        // 验证结果
        assertNotNull(token);
        assertEquals("test-token", token);
        verify(loginLogRepository, times(1)).save(any(LoginLog.class));
    }

    @Test
    void testLoginInvalidPassword() {
        // 准备测试数据
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("wrongpassword");
        loginDTO.setRole("elderly_user");

        Role role = new Role();
        role.setId(1L);
        role.setName("elderly_user");

        Set<Role> roles = new HashSet<>();
        roles.add(role);

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("encodedPassword");
        user.setStatus(1);
        user.setRoles(roles);

        LoginLog savedLog = new LoginLog();

        // 模拟方法调用
        when(userRepository.findByUsernameWithRoles("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", "encodedPassword")).thenReturn(false);
        when(request.getHeader("User-Agent")).thenReturn("Mozilla/5.0");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(loginLogRepository.countByUsernameAndSuccessFalseAndLoginTimeAfter(anyString(), any())).thenReturn(0L);
        when(loginLogRepository.save(any(LoginLog.class))).thenReturn(savedLog);

        // 执行测试并验证异常
        assertThrows(RuntimeException.class, () -> authService.login(loginDTO, request));
        verify(loginLogRepository, times(1)).save(any(LoginLog.class));
    }

    @Test
    void testLoginUserNotFound() {
        // 准备测试数据
        UserLoginDTO loginDTO = new UserLoginDTO();
        loginDTO.setUsername("nonexistentuser");
        loginDTO.setPassword("password123");
        loginDTO.setRole("elderly_user");

        LoginLog savedLog = new LoginLog();

        // 模拟方法调用
        when(userRepository.findByUsernameWithRoles("nonexistentuser")).thenReturn(Optional.empty());
        when(request.getHeader("User-Agent")).thenReturn("Mozilla/5.0");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(loginLogRepository.countByUsernameAndSuccessFalseAndLoginTimeAfter(anyString(), any())).thenReturn(0L);
        when(loginLogRepository.save(any(LoginLog.class))).thenReturn(savedLog);

        // 执行测试并验证异常
        assertThrows(RuntimeException.class, () -> authService.login(loginDTO, request));
        verify(loginLogRepository, times(1)).save(any(LoginLog.class));
    }
}
