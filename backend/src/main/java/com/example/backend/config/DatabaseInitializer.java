package com.example.backend.config;

import com.example.backend.entity.Role;
import com.example.backend.entity.User;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.init.test-users-enabled:false}")
    private boolean testUsersEnabled;

    @Autowired
    public DatabaseInitializer(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("开始初始化数据库...");

        // 初始化角色
        initRoles();

        // 仅在配置启用且数据库为空时初始化测试用户
        if (testUsersEnabled && userRepository.count() == 0) {
            initTestUsers();
        } else if (!testUsersEnabled) {
            logger.info("测试用户初始化已禁用（配置: app.init.test-users-enabled=false）");
        } else {
            logger.info("用户表非空，跳过测试用户初始化");
        }

        logger.info("数据库初始化完成！");
    }

    private void initRoles() {
        // 检查角色是否已存在
        if (roleRepository.count() == 0) {
            logger.info("正在初始化角色数据...");

            Role elderlyUser = new Role();
            elderlyUser.setName("elderly_user");
            elderlyUser.setDescription("老年用户角色");
            roleRepository.save(elderlyUser);

            Role companion = new Role();
            companion.setName("companion");
            companion.setDescription("提供陪诊服务的人员");
            roleRepository.save(companion);

            Role communityAdmin = new Role();
            communityAdmin.setName("community_admin");
            communityAdmin.setDescription("社区管理角色");
            roleRepository.save(communityAdmin);

            Role systemAdmin = new Role();
            systemAdmin.setName("system_admin");
            systemAdmin.setDescription("系统最高权限管理员，不可注册");
            roleRepository.save(systemAdmin);

            logger.info("角色数据初始化完成！");
        } else {
            logger.info("角色数据已存在，跳过初始化。");
        }
    }

    private void initTestUsers() {
        logger.info("正在初始化测试用户数据...");

        // 删除所有现有用户（确保角色关联正确）
        userRepository.deleteAll();

        // 获取角色
        Role systemAdminRole = roleRepository.findByName("system_admin");
        Role elderlyRole = roleRepository.findByName("elderly_user");
        Role companionRole = roleRepository.findByName("companion");
        Role communityRole = roleRepository.findByName("community_admin");

        // 创建系统管理员
        createTestUser("admin", "password123", "系统管理员", "13800138000",
                "sysadmin@example.com", "系统管理中心", 40, "男", systemAdminRole);

        // 创建老人用户
        createTestUser("elderly1", "password123", "张大爷", "13900139001",
                "elderly001@example.com", "幸福小区3号楼201室", 72, "男", elderlyRole);

        // 创建陪诊员
        createTestUser("companion1", "password123", "李护士", "13900139002",
                "companion001@example.com", "护理中心", 35, "女", companionRole);

        // 创建社区管理员
        createTestUser("community1", "password123", "王主任", "13900139003",
                "community001@example.com", "社区服务中心", 45, "男", communityRole);

        logger.info("测试用户数据初始化完成！");
    }

    private void createTestUser(String username, String password, String name, String phone,
                                  String email, String address, Integer age, String gender, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setName(name);
        user.setPhone(phone);
        user.setEmail(email);
        user.setAddress(address);
        user.setAge(age);
        user.setGender(gender);
        user.setStatus(1);

        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        userRepository.save(user);
    }
}
