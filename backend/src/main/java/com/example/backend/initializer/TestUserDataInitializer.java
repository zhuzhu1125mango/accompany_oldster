package com.example.backend.initializer;

import com.example.backend.entity.User;
import com.example.backend.entity.Role;
import com.example.backend.service.RoleService;
import com.example.backend.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Order(5)
@ConditionalOnProperty(name = "app.init.test-users.enabled", havingValue = "true", matchIfMissing = true)
public class TestUserDataInitializer implements DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(TestUserDataInitializer.class);

    private final UserService userService;
    private final RoleService roleService;

    @Value("${app.init.test-users.clear-existing:false}")
    private boolean clearExisting;

    @Autowired
    public TestUserDataInitializer(UserService userService, RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @Override
    public void initialize() {
        logger.info("开始初始化测试用户数据...");

        if (clearExisting) {
            logger.info("配置要求清除现有用户，正在删除所有用户...");
        } else if (userService.count() > 0) {
            logger.info("用户数据已存在，跳过初始化");
            return;
        }

        if (roleService.count() == 0) {
            logger.warn("角色数据未初始化，跳过用户初始化");
            return;
        }

        Role systemAdminRole = roleService.findByName("system_admin");
        Role elderlyRole = roleService.findByName("elderly_user");
        Role companionRole = roleService.findByName("companion");
        Role communityRole = roleService.findByName("community_admin");

        List<User> users = new ArrayList<>();

        User admin = createUser("admin", "password123", "系统管理员", "13800138000",
                "sysadmin@example.com", "系统管理中心", 40, "男", systemAdminRole);
        users.add(admin);

        User elderly = createUser("elderly1", "password123", "张大爷", "13900139001",
                "elderly001@example.com", "幸福小区3号楼201室", 72, "男", elderlyRole);
        users.add(elderly);

        User companion = createUser("companion1", "password123", "李护士", "13900139002",
                "companion001@example.com", "护理中心", 35, "女", companionRole);
        users.add(companion);

        User community = createUser("community1", "password123", "王主任", "13900139003",
                "community001@example.com", "社区服务中心", 45, "男", communityRole);
        users.add(community);

        userService.initializeUsers(users);
        logger.info("测试用户数据初始化完成！");
    }

    private User createUser(String username, String password, String name, String phone,
                            String email, String address, Integer age, String gender, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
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

        return user;
    }

    @Override
    public String getInitializerName() {
        return "TestUserDataInitializer";
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
