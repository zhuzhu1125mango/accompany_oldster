package com.example.backend.service;

import com.example.backend.dto.UserLoginDTO;
import com.example.backend.dto.UserRegisterDTO;
import com.example.backend.entity.LoginLog;
import com.example.backend.entity.Role;
import com.example.backend.entity.User;
import com.example.backend.exception.LoginException;
import com.example.backend.exception.UserRegistrationException;
import com.example.backend.repository.LoginLogRepository;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final LoginLogRepository loginLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // 登录尝试次数限制
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    // 锁定时间（分钟）
    private static final int LOCK_TIME_MINUTES = 30;

    @Autowired
    public AuthService(UserRepository userRepository, RoleRepository roleRepository, LoginLogRepository loginLogRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.loginLogRepository = loginLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public User register(UserRegisterDTO registerDTO) {
        logger.info("开始注册用户: {}", registerDTO.getUsername());
        try {
            // 检查用户名是否已存在
            if (userRepository.existsByUsername(registerDTO.getUsername())) {
                throw new UserRegistrationException("用户名已存在");
            }

            // 检查手机号是否已存在
            if (userRepository.existsByPhone(registerDTO.getPhone())) {
                throw new UserRegistrationException("手机号已存在");
            }

            // 检查邮箱是否已存在
            if (registerDTO.getEmail() != null && userRepository.existsByEmail(registerDTO.getEmail())) {
                throw new UserRegistrationException("邮箱已存在");
            }

            // 创建用户
            User user = new User();
            user.setUsername(registerDTO.getUsername());
            user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
            user.setName(registerDTO.getName());
            user.setPhone(registerDTO.getPhone());
            user.setEmail(registerDTO.getEmail());
            user.setAddress(registerDTO.getAddress());
            user.setAge(registerDTO.getAge());
            user.setGender(registerDTO.getGender());
            user.setIdCard(registerDTO.getIdCard());
            user.setStatus(1); // 1表示正常

            // 设置角色
            Set<Role> roles = new HashSet<>();
            String roleName = registerDTO.getRoleName() != null ? registerDTO.getRoleName() : "elderly_user";
            
            // 禁止注册系统管理员角色（仅能通过特定账户进入）
            if ("system_admin".equals(roleName)) {
                throw new UserRegistrationException("该角色不允许注册");
            }
            
            Role role = roleRepository.findByName(roleName);
            if (role == null) {
                throw new UserRegistrationException("角色不存在");
            }
            roles.add(role);
            user.setRoles(roles);

            User savedUser = userRepository.save(user);
            logger.info("用户注册成功: {}", registerDTO.getUsername());
            return savedUser;
        } catch (UserRegistrationException e) {
            logger.error("用户注册失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("用户注册失败: {}", e.getMessage());
            throw new UserRegistrationException("注册失败: " + e.getMessage());
        }
    }

    public String login(UserLoginDTO loginDTO, HttpServletRequest request) {
        String username = loginDTO.getUsername();
        String role = loginDTO.getRole();
        String ipAddress = getClientIp(request);
        String userAgent = request.getHeader("User-Agent");
        logger.info("用户登录: {}, 角色: {}", username, role);

        boolean success = false;
        String errorMessage = null;
        User user = null;

        try {
            // 检查用户是否被锁定
            checkUserLockStatus(username);

            // 查找用户（立即加载角色）
            user = userRepository.findByUsernameWithRoles(username)
                    .orElseThrow(() -> new LoginException("用户名或密码错误"));

            logger.info("用户查找成功，用户名: {}, 用户ID: {}", user.getUsername(), user.getId());
            logger.info("用户角色数量: {}, 角色列表: {}", user.getRoles().size(), user.getRoles().stream().map(Role::getName).toList());

            // 检查密码
            boolean passwordMatch = passwordEncoder.matches(loginDTO.getPassword(), user.getPassword());
            logger.info("密码验证结果: {}, 输入密码: {}, 存储的密码长度: {}", passwordMatch, loginDTO.getPassword(), user.getPassword() != null ? user.getPassword().length() : 0);
            
            if (!passwordMatch) {
                errorMessage = "用户名或密码错误";
                throw new LoginException(errorMessage);
            }

            // 检查用户状态
            if (user.getStatus() != 1) {
                errorMessage = "账号已被禁用";
                throw new LoginException(errorMessage);
            }

            // 检查角色是否匹配，并获取数据库中的实际角色名称
            String actualRole = null;
            for (Role userRole : user.getRoles()) {
                if (userRole.getName().equals(role)) {
                    actualRole = userRole.getName();
                    break;
                }
            }
            if (actualRole == null) {
                errorMessage = "角色选择错误";
                throw new LoginException(errorMessage);
            }

            success = true;

            // 生成JWT token（使用数据库中的实际角色名称）
            logger.info("准备生成JWT token，用户名: {}, 角色: {}", user.getUsername(), actualRole);
            String token;
            try {
                token = jwtUtil.generateToken(user.getUsername(), actualRole);
                logger.info("JWT token生成成功，长度: {}", token != null ? token.length() : 0);
            } catch (Exception jwtEx) {
                logger.error("JWT token生成失败: {}", jwtEx.getMessage(), jwtEx);
                throw new LoginException("登录失败: Token生成失败");
            }
            logger.info("用户登录成功: {}, 角色: {}", username, role);
            return token;
        } catch (LoginException e) {
            logger.error("用户登录失败: {}", e.getMessage());
            if (errorMessage == null) {
                errorMessage = e.getMessage();
            }
            throw e;
        } catch (Exception e) {
            logger.error("用户登录失败: {}", e.getMessage(), e);
            errorMessage = "登录失败: " + e.getMessage();
            throw new LoginException(errorMessage);
        } finally {
            // 记录登录日志
            recordLoginLog(username, ipAddress, userAgent, success, errorMessage);

            // 如果登录失败，检查是否需要锁定账户
            if (!success) {
                checkAndLockUser(username);
            }
        }
    }

    private void checkUserLockStatus(String username) {
        // 检查最近30分钟内的登录失败次数
        LocalDateTime startTime = LocalDateTime.now().minusMinutes(LOCK_TIME_MINUTES);
        long failedAttempts = loginLogRepository.countByUsernameAndSuccessFalseAndLoginTimeAfter(username, startTime);

        if (failedAttempts >= MAX_LOGIN_ATTEMPTS) {
            throw new LoginException("账号已被锁定，请30分钟后再试");
        }
    }

    private void checkAndLockUser(String username) {
        // 检查最近30分钟内的登录失败次数
        LocalDateTime startTime = LocalDateTime.now().minusMinutes(LOCK_TIME_MINUTES);
        long failedAttempts = loginLogRepository.countByUsernameAndSuccessFalseAndLoginTimeAfter(username, startTime);

        // 如果失败次数达到限制，锁定用户
        if (failedAttempts >= MAX_LOGIN_ATTEMPTS) {
            userRepository.findByUsername(username).ifPresent(user -> {
                user.setStatus(0);
                userRepository.save(user);
                logger.info("用户账号已被锁定: {}", username);
            });
        }
    }

    private void recordLoginLog(String username, String ipAddress, String userAgent, boolean success, String errorMessage) {
        LoginLog loginLog = new LoginLog();
        loginLog.setUsername(username);
        loginLog.setIpAddress(ipAddress);
        loginLog.setUserAgent(userAgent);
        loginLog.setSuccess(success);
        loginLog.setErrorMessage(errorMessage);
        loginLogRepository.save(loginLog);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
